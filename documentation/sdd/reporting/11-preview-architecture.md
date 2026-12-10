# Preview compartido

Estado implementado (2026-09-16): REPORT-PREVIEW-004 conecta DOCUMENT/FINAL PDF al worker común de REPORT-009 con snapshot resuelto una vez. El preview HTML local del editor no proporciona la garantía del documento final. La propuesta introduce el mismo compiler/provider/renderer para preview y generación; solo cambian presupuesto, almacenamiento y lifecycle.

```mermaid
flowchart TD
  Definition[ReportDefinition guardado o temporal] --> Compiler[ReportCompiler]
  Compiler --> Authorization[Autorización y límites]
  Authorization --> Preview[PreviewService / contexto temporal]
  Preview --> Data[DataResolver + snapshot]
  Data --> Renderer[Renderer común PDF o CSV]
  Renderer --> Artifact[Artefacto privado con TTL]
  Artifact --> Viewer[Visor PDF / tabla CSV]
```

## Niveles

1. Local: texto/estilo/imagen en canvas, sin afirmar paginación final; sanitización y validación del modelo.
2. DATA: bloques/variables/tablas/fórmulas con presupuesto reducido y diagnostics. Las fórmulas usan el mismo AST que render final.
3. DOCUMENT: PDF real del documento con datos limitados, paginación real y fuentes del renderer.
4. FINAL: acción explícita PREVISUALIZAR REPORTE; mismo pipeline y políticas de generación, con límites temporales indicados. Si excede capacidad interactiva, ofrece generación async; nunca muestra truncamiento como documento íntegro.

CSV usa el mismo dialecto, cabeceras, orden, escape y reglas de null del archivo final. El visor puede paginar filas del artefacto temporal; no inventa su propio serializador. PDF se visualiza como PDF nativo/blob privado con navegación por página, total y zoom; no aproxima el resultado convirtiendo HTML en pantalla.

## Contrato y consistencia

Rutas y DTOs canónicos en 06. POST /api/reporting/preview admite definition sin templateId, clientRevision, level, blockIds y overrides. Devuelve 202 y previewId; GET estado/content y DELETE cancelan/consultan con ACL del actor. POST /preview/validate valida AST/modelo con diagnostics sin generar artefacto.

Persistir `definitionHash`, `dataSnapshotId`, periodo resuelto y versiones de renderer/fuentes. La generación que reutilice snapshot válido y opciones equivalentes tendrá mismos datos y geometría; `reportCreatedTime` se congela con el snapshot. Una ejecución posterior con telemetría nueva no promete identidad de bytes. Hash de contenido PDF puede variar por metadata; comparar contenido/páginas y métricas visuales, no solo bytes.

## Cancelación, cache y permisos

Cada cambio de datasource/key/periodo/bloque incrementa clientRevision; debounce inicial propuesto 300 ms; abort de solicitud anterior y DELETE del preview, descarte de respuestas antiguas aunque abort llegue tarde. Al abandonar editor cerrar subscriptions y cancelar preview. Token cooperativo atraviesa consultas y renderer; worker termina contexto aislado al cancelar. Publicación comprueba cancelación después de render y antes de commit para evitar carreras.

Cache corto propuesto 60 s, clave tenant/customer/actor + versión de permisos + definitionHash + periodo resuelto + renderer/locale/theme. Si no hay versión fiable de permisos, reautorizar cada reutilización y no cachear autorización. Revocación, logout/cambio de tenant, edición de recurso o caducidad invalidan acceso. Artefactos TTL propuesto 10 min; solo el actor autorizado puede abrirlos. No almacenar contenido sensible en cache compartida pública ni logs.

Preview y final pasan por idéntica autorización de entidades/dashboard/recursos, incluso si llegan IDs manipulados o definición sin guardar. El usuario no decide tenant/customer. Rechazar excesos antes de consultar y devolver warnings por datos ausentes; no informar detalles de entidades ajenas.

Pruebas: respuesta fuera de orden, cancelación antes/durante/después del render, expiración, revocación con cache caliente, editor sin guardar, mismos datos→misma tabla/PDF, CSV truncado visible y preview paralelo entre customers. Ownership y tareas REPORT-PREVIEW-001..014 en 19.

## Contrato inicial implementado REPORT-PREVIEW-004

PDF DOCUMENT y FINAL se encolan en el servicio privado existente, pasan por ReportCompiler y PreviewReportDataResolver una vez y publican application/pdf con dataSnapshotId, periodo, definitionHash, longitud y TTL de 10 minutos. No se guarda plantilla ni GeneratedReport. Ambos niveles tienen presupuesto de ejecución total de 120 segundos desde submit, incluida cola, consulta y renderer; la consulta conserva máximo de 30 segundos/10.000 puntos. Output máximo 10 MiB: un exceso falla sin publicar parcial ni truncar PDF. blockIds no reduce un DOCUMENT/FINAL: se valida y renderiza el documento completo con todos sus bloques.

PdfPreviewRenderer reutiliza PdfReportRenderer, comprueba coherencia plan/snapshot y congela reportCreatedTime con compiledAt. Las variables escalares provienen del snapshot; valores de sistema se derivan del plan y actor y no pueden ser sobrescritos por datos. La paridad prueba igual HTML y dos páginas en ambos renders; no exige bytes PDF idénticos por metadatos. El job final existente todavía no reutiliza automáticamente el snapshot temporal: esa integración y los nodos de datos avanzados mantienen sus tareas posteriores.

DELETE y expiración cancelan el token e interrumpen el hilo en ejecución para que PdfWorkerClient cierre su launcher/contexto. La publicación se sincroniza con cancelación, comprueba token y TTL; GET estado/content reautoriza y exige mismo tenant/customer/actor. PDF admite el core estático HEADING/RICH_TEXT restringido/PAGE_BREAK de REPORT-009; bloques restantes fallan explícitamente. El visor frontend y bloques avanzados pertenecen a tareas siguientes. PDF requiere configurar NF_REPORT_PDF_COMMAND; sin launcher el preview falla y no permanece QUEUED indefinidamente.

Actualización REPORT-012: el core PDF incorpora TABLE con timestamps EXACT/BUCKET, snapshots/alias/formatos y estilos restringidos. DATA devuelve bloques de tablas resueltas y metadata; DOCUMENT/FINAL aplican el mismo snapshot a PdfReportRenderer. Contrato, precisión y presupuestos en [SDD10](10-data-query-and-aggregation.md). La integración comparó texto/páginas de PDFs reales de120filas con datos resueltos una sola vez.

## Columnas calculadas REPORT-013 (2026-09-16)

La preview existente compila/valida fórmulas TABLE con el DSL backend y rechaza sintaxis, referencias, tipos y ciclos antes de consultas. DATA devuelve las filas calculadas y `resolvedTable.formulaDiagnostics` (conteos por columna/código), versión del motor y operaciones utilizadas. DOCUMENT/FINAL usa esas filas del snapshot congelado y el mismo renderer de jobs PDF; no evalúa fórmulas en JavaScript ni durante impresión. Presupuesto de operaciones/deadline/cancelación compartido, políticas NULL/STRICT y gramática definidos en SDD10. No se añade un endpoint separado ni UI de fórmulas en esta tarea.

## Preview de tabla REPORT-PREVIEW-006 (2026-09-17)

DATA mantiene `tables` como mapa por blockId de bloques TABLE congelados y añade `presentationHtml` a cada tabla seleccionada. Columnas, aliases, estilos, filas escalares con null explícito, precisión y metadata permanecen intactos; el fragmento es exactamente el generado por TableHtmlRenderer para la tabla final, con el mismo formato/unidades/zebra/bordes y escape de contenido. No se consulta, agrega ni recalcula durante esta adaptación. El fragmento ayuda a representar el bloque; no certifica paginación local. DOCUMENT/FINAL sigue produciendo PDF real con el mismo snapshot y renderer.

El adaptador comprueba IDs/tipos/contrato del snapshot contra la definición, permitiendo únicamente los aliases default resueltos y campos internos del proveedor. Comprueba filas, columnas, metadatos de alineación/conteo y ausencia de valores no escalares. Se rechazan tablas extra/ausentes y cambios de configuración/estilos; no se publica contenido parcial si hay incoherencia, cancelación o exceso de bytes. DATA con blockIds filtra tablas de presentación; no reduce las consultas del proveedor existente ni elimina las variables escalares del documento. DOCUMENT/FINAL continúa ignorando la selección parcial para renderizar todo el documento.

Se mantiene artefacto application/json privado con mismo snapshotId/revisión/ACL/TTL. El HTML se genera con comprobación cooperativa por fila y se aplica presupuesto UTF-8 agregado antes de devolver el mapa; el payload completo DATA vuelve a comprobar su límite. No se incorpora visor/editor ni HTML suministrado por el usuario.

## Validación y muestras de fórmulas REPORT-PREVIEW-008 (2026-09-17)

`POST /api/reporting/preview/validate` conserva el validador/AST común y devuelve sintaxis con code `FORMULA_SYNTAX`, messageKey estable y args `{position,positionBase:0}`; position usa índice UTF-16 de la expresión (igual a String Java/JavaScript). Ciclos/referencias/tipos conservan códigos FORMULA_CYCLE/FORMULA_UNKNOWN_COLUMN/FORMULA_UNKNOWN_VARIABLE/FORMULA_NON_NUMERIC_REFERENCE y path por blockId/columnId, sin inventar posición de operador para dependencias. Los errores no repiten expresión ni valores resueltos. Las claves de mensajes son parte del contrato backend; UI/i18n integral permanece en sus tareas.

DATA añade `formulas` como mapa blockId→lista de columnas calculadas `{columnId,valueType:"NUMBER",engineVersion,references,samples,sampleCount,totalRowCount,truncatedSamples,diagnostics}`. references viene del mismo AST cacheado de ArithmeticExpression (kind COLUMN/VARIABLE e ID estable). samples contiene como máximo20 primeras filas `{rowIndex,value}` con números/nulls crudos del snapshot. El adaptador no vuelve a evaluar ni consultar; los decimales de presentación no alteran las muestras. `truncatedSamples` indica que la lista de ejemplos está limitada, sin truncar filas de tables ni el documento PDF. Selección blockIds filtra tablas/fórmulas, manteniendo las reglas de REPORT-PREVIEW-006.

`formulaDiagnostics` del payload y `diagnostics` de la vista de estado DATA exponen conteos por columna/código DIVISION_BY_ZERO/NUMERIC_OVERFLOW/TYPE_MISMATCH. Args solo blockId/columnId/count; no valores ni expresiones. NULL puede completar con diagnóstico y resultados null; null propagado sin error conserva una muestra null y no inventa diagnóstico. STRICT falla en el proveedor y no publica muestras parciales. Se valida whitelist de códigos/columnas/conteos, suma por columna≤filas y valores de fórmula numéricos finitos o null; BigDecimal conserva magnitudes grandes dentro del contrato del motor. Cancelación atraviesa cada columna/fila y el payload mantiene presupuesto completo DATA y ACL/TTL.

DOCUMENT/FINAL sigue consumiendo las filas congeladas a través del renderer PDF; no incorpora muestras en el PDF ni recalcula expresiones. Los diagnósticos de ejecución estructurados añadidos en esta tarea corresponden a DATA. No se añade un endpoint aislado que acepte valores arbitrarios, UI de fórmula ni eval en frontend.
