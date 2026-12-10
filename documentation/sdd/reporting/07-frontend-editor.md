# 07 — Editor frontend

Estado: diseño propuesto; no implementado. Inspección de código y capturas: 2026-09-10.

## Evidencias y diferencias con la revisión

Se inspeccionaron visualmente `evidencias/Reportes/PantallaConfiguracionReportes.jpg` y `PatallaGeneralReportes.jpg`.

| Evidencia de captura | Hallazgo en código actual | Respuesta de diseño |
| --- | --- | --- |
| Cabecera azul no corresponde al color principal | `reporting.component.html` ya usa `mat-toolbar color="primary"`; `branding.service.ts` establece `--nf-brand-primary-color`, mientras `styles.scss` aplica el override de cabecera a `.nf-dashboard-toolbar` | EXTEND integración de Reporting con tokens de branding y contraste; verificar estilo computado antes de atribuir el problema a un literal |
| Columnas `common.created-time` y `common.name` visibles | Ambas claves existen actualmente en `locale.constant-es_ES.json` y `locale.constant-en_US.json`; la captura no prueba que falten hoy | Auditar carga efectiva de locale/build, locales soportados y regresión de traducción; no duplicar claves ya presentes |
| Formato HTML rodeado y anotado `csv/pdf` | `report-template-dialog.component.ts` ofrece CSV/HTML; PDF solo se añade al editar legacy; listado deshabilita generar PDF | Nuevas plantillas PDF/CSV; legacy con aviso de migración explícito |
| Constructor rodeado: «Solo debería salir en formato pdf» | Builder común basado en `sections`, pestañas Constructor/Aliases/JSON | Dos experiencias: documento PDF y constructor de datos CSV |
| CSV: seleccionar dispositivos, agregado y periodos; Timestamp/device name/key/value | Selección actual mediante aliases y campos de IDs; tablas estáticas por texto separado por comas | Selector autorizado de entidades y keys; CSV LONG como MVP |
| Falta calendario inicio/fin y presets, anotación incluye `1m` | Gráfico usa ventana e intervalo en milisegundos | Periodo visual común con calendario y zona horaria; añadir 1 minuto a los presets solicitados si política de resolución lo permite |
| PDF: seleccionar tamaño de hoja y orientación | Sin modelo de página en la interfaz actual | Inspector de página con tamaño, orientación, márgenes, cabecera/pie |

Las capturas muestran además títulos internos `heading`, `timeSeriesChart`, tipos REPORT y ejemplos en inglés. El código confirma defaults `Summary`, `Generated at ...`, `Metric,Value`, `Telemetry history`; deben traducirse los defaults nuevos sin reescribir contenido existente del usuario. Los colores de estados y error en `reporting.component.scss` son literales: migrarlos a tokens semánticos con contraste claro/oscuro.

## Reutilización y límites

| Componente existente | Acción | Uso |
| --- | --- | --- |
| `pages/reporting/reporting.component.*`, `core/http/reporting.service.ts` | EXTEND | Listado, búsqueda, paginación, acciones y adaptador API |
| `report-template-dialog.component.*` | REPLACE por composición | Conservar rutas y flujo crear/editar, sustituir formulario monolítico |
| `shared/models/reporting.models.ts` | EXTEND | Tipos discriminados para `schemaVersion: 2`, sin `any` en nuevo contrato |
| `shared/components/entity/entity-autocomplete.component.*`, `entity-keys-list.component.*` | REUSE/EXTEND | Entidades autorizadas y keys; invalidar keys al cambiar entidad |
| `shared/components/time/timewindow*`, `shared/models/time/time.models.ts` | REUSE con adaptador | Calendario, zona horaria, agregación e intervalos; no introducir segundo algoritmo temporal |
| TinyMCE en notificaciones y móvil; `shared/shared.module.ts` | REUSE con adaptador | Edición enriquecida; recursos ya servidos desde `/assets/tinymce` |
| Estado editor y registro de bloques | NEW COMPONENT | Comandos, selección, undo/redo, validación por bloque y serialización |

La configuración legacy ya tiene `version: 2` y `sections`; el formato nuevo se identifica por `schemaVersion: 2` y estructura nueva, nunca comparando solo el número 2. Estado de selección, zoom, historial, progreso y resultados de preview no forman parte de ReportDefinition.

## UX y contratos propuestos

Pantalla de edición: cabecera con nombre, Guardar, Duplicar, Previsualizar y Generar según capacidades; panel izquierdo con bloques/datasources, centro con documento y páginas, inspector derecho del elemento seleccionado. En ancho reducido, paneles como drawers con foco restaurado al cerrar. Diseño/Preview son modos diferentes del mismo borrador. JSON queda como herramienta avanzada validada, no como flujo principal.

Registro serializado de bloques conforme a 04: `HEADING`, `RICH_TEXT`, `TABLE`, `WIDGET`, `IMAGE`, `DASHBOARD_SNAPSHOT`, `PAGE_BREAK`; cabecera/pie como regiones de documento que reutilizan bloques permitidos. Cada bloque tiene ID estable, propiedades tipadas y validador. Mover por drag/drop o teclado, duplicar con nuevo ID, eliminar con undo, copiar/pegar únicamente contenido saneado. Un command store mantiene undo/redo de documento y agrupa escritura continua; coordinar el undo interno de TinyMCE para evitar dos historiales contradictorios. Guardado con revisión optimista y error de conflicto que conserva borrador local.

PDF: A4/A3/A5/Letter/Legal, vertical/horizontal, milímetros como unidad canónica; tamaños custom quedan preparados pero futuros. Márgenes, distancia de cabecera/pie y saltos explícitos con validación de área útil positiva. Heading permite Title/H1/H2/H3, fuente de catálogo, tamaño, negrita, cursiva, subrayado, color, alineación, espaciado/márgenes. Rich text añade párrafos, listas y saltos. Imagen referencia recurso autorizado, carga con límites, resize/aspect ratio y alineación; no base64 pesado en JSON. Cabecera/pie admiten nombre/fecha de informe y página/total, resueltos en contexto de render.

CSV: ocultar canvas/inspector PDF; lista de datasources con entidad, keys de telemetry/attributes, periodo heredado o propio, agregación, intervalo y límites informados. MVP LONG `timestamp,deviceName,key,value`; WIDE futuro. Para assets, documentar compatibilidad del encabezado histórico `deviceName` con nombre de entidad. No convertir vista paginada en fichero completo desde navegador. Mostrar muestra, truncamiento, periodo efectivo y avisos de política del servidor.

Periodo: ALL_DATA, RELATIVE y ABSOLUTE con inicio/fin y timezone. Presets: todos, 1 año, 6/3/1 meses, 2/1 semanas, 5/3/1 días, 12/6/1 horas, 30/5/1 minutos y personalizado. Meses/años usan calendario, no multiplicaciones de días. ALL_DATA informa límites/retención y no promete histórico inexistente. Mostrar periodo efectivo por tabla/widget/dashboard; UX «Usar periodo del informe» o «Usar periodo propio». FIRST/LAST requieren resolver backend: el enum frontend actual solo define MIN/MAX/AVG/SUM/COUNT/NONE; no anunciarlos operativos por añadir una opción al selector.

Variable picker: sistema o entidad → entidad autorizada → telemetry/attribute → key → selector de valor (latest/first/last/avg/min/max/instante) y scope del atributo cuando aplica. Insertar token visual atómico referido por `variableId`; la VariableReference canónica mantiene datasource/key/operación, sin ejecutar `${...}` como código. Referencias inválidas o eliminadas se muestran como diagnóstico sin borrarlas silenciosamente. Resolver/validar en backend con los mismos permisos que Generate.

Tabla: columnas timestamp, telemetría, atributo, constante o fórmula; alias inicial `deviceName-key` editable; referencia estable por columnId para evitar romper expresiones al renombrar. Inspector de fuentes, ancho, alineación, formato numérico/decimales/unidades, bordes, zebra y colores de fila/columna/celda. Validación de fórmula devuelve diagnóstico de parser, tipos, nulos y división por cero; nunca eval. Conditional formatting preparado mediante reglas tipadas, posterior al MVP.

## Elección de texto enriquecido

| Alternativa | Integración y calidad | Coste/riesgos | Decisión |
| --- | --- | --- | --- |
| TinyMCE existente | Angular ya integrado, toolbar de notificación incluye fuentes, tamaño, bloques, alineación, listas y colores | Adaptar variables y saneamiento; revisar seguridad/licencia de versión y plugins antes de actualizar; no asumir licencia de versiones nuevas | PRIMARY: reutilizar adaptador con prueba de round-trip |
| TipTap | API independiente de framework, ProseMirror y extensiones, core MIT; apropiado para tokens estructurados | Wrapper Angular, toolbar y migración propios; extensiones Pro tienen condiciones distintas | SECONDARY si la prueba de TinyMCE falla |
| ProseMirror directo | Schema de documento explícito y control fino de nodos | Más implementación de UX/transacciones que TipTap | No elegir para MVP |
| Lexical | Framework de editor extensible | Nueva integración Angular y conversión de contenido por verificar | No elegir para MVP |
| Slate | Modelo extensible; integración documentada sobre React | Añadir infraestructura React al frontend Angular | Rechazado para este alcance |

Evidencia local: `ui-ngx/package.json` fija TinyMCE `~6.8.6` y `@tinymce/tinymce-angular ^8.0.1`; `notification-template-configuration.component.ts` y `mobile/common/editor-panel.component.ts` muestran uso real. No se ha ejecutado PoC ni medido bundle/CPU/RAM; no se afirman benchmarks. Todos operan en navegador; Docker del backend no necesita el editor, solo contenido compilado. Para todos: saneamiento servidor, allowlist de nodos/estilos, fuentes locales, prohibición de scripts/URLs remotas y auditoría de plugins. Mantener un solo editor montado para bloque seleccionado limita memoria.

Fuentes oficiales consultadas 2026-09-10: [TinyMCE Angular](https://www.tiny.cloud/docs/tinymce/6/angular-ref/), [TipTap y licencias core/Pro](https://tiptap.dev/docs/editor/getting-started/overview), [schema ProseMirror](https://prosemirror.net/docs/guide/), [Lexical](https://lexical.dev/), [Slate](https://docs.slatejs.org/). La revisión exacta de soporte y licencia de cada artefacto/plugin forma parte del gate de dependencias; no habilita actualizar TinyMCE implícitamente.

Formato persistido propuesto de richText: árbol restringido de párrafos/headings/listas/textos/marks/variableRef independiente del editor; adaptador TinyMCE ↔ árbol con round-trip probado. HTML del editor es entrada no confiable, nunca contrato ejecutable. Un compilador del pipeline genera HTML saneado del árbol para PDF. Si una propiedad no puede representarse, el editor la rechaza con explicación antes de guardar.

## Preview y seguridad de interacción

Nivel 1 local para estilo sin consulta, rotulado como diseño; niveles 2–4 llaman pipeline común descrito en `11-preview-architecture.md`, incluido borrador sin guardar. Preview PDF usa output real del renderer y visor paginado, no captura del canvas editor. Mostrar páginas/zoom, duración/estado, truncamiento y error por bloque. CSV preview representa las filas devueltas por ese mismo resolver.

Debounce de cambios consultables; nueva revisión cancela solicitud anterior y job cuando exista, y descarta respuestas de revisión antigua aunque la cancelación de red llegue tarde. Cancelar al cambiar entidad/key/periodo/bloque o salir; destruir editor y subscriptions. Cache separada por principal/scope/revisión/contexto temporal; navegador no mezcla tenants al cambiar sesión. Deshabilitar acciones no autorizadas es UX, no control de acceso. Routing/menu requieren TENANT_ADMIN, TENANT_CONFIGURATOR y CUSTOMER_ADMIN según capacidad backend; actuales rutas solo incluyen SYS_ADMIN/TENANT_ADMIN.

## Validación de implementación futura

Abrir `/reporting` con cada rol creador; datos mínimos: dos devices autorizados con temperature/pressure, uno de otro customer, atributo serialNumber, una imagen y dashboard. Crear CSV con dos keys, periodo absoluto y relativo, previsualizar y descargar; verificar ausencia de editor PDF. Crear PDF A4 vertical y horizontal, rich text con variable, imagen, tabla multipágina y salto; revisar páginas del preview y salida final sobre datos congelados. Cambiar branding principal y temas, ES/EN, y comprobar textos de toolbar/columnas/defaults, contraste y navegación por teclado.

Casos borde: borrador sin guardar, cambio rápido de dispositivo/periodo, respuesta tardía, entidad eliminada, key inexistente, fórmula inválida/división por cero, imagen excesiva, periodo DST, cero filas, pérdida de permisos, error de guardado/conflicto y salida con cambios. Fallo visible: muestra de entidad previa tras cambio, ID ajeno en selector, clave i18n literal, contenido borrado al cambiar formato o diferencia de valores entre preview final y output equivalente. Tests de contrato/round-trip, E2E de roles, cancelación y regresión visual preceden aceptación; este SDD no afirma haberlos ejecutado.
