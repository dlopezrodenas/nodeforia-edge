# Estrategia de pruebas

Este SDD es documental: las pruebas de implementación siguientes están planificadas, no ejecutadas. Reutilizar tests existentes de ReportingController, ReportRenderer, ReportDataResolver, SchedulerEventReportConfig y ReportingBlackBoxTest. No reemplazarlos por suites que solo reflejen el código nuevo.

## Matriz de aceptación

| Dominio / owner | Pruebas mínimas | Gate |
| --- | --- | --- |
| Roles / SECURITY | positivos TENANT_ADMIN/TENANT_CONFIGURATOR/CUSTOMER_ADMIN; tenant A/B, customer A/B, runAs, escritura customer configurator, lista/conteo, IDs JSON profundos | todas las operaciones y referencias verificadas backend |
| Modelo / BACKEND | schemaVersion desconocido, legacy version:2, tamaños/profundidad, revisión concurrente, export/import/duplicate | rechazo descriptivo sin pérdida ni cambio de owner |
| Datos / DATA | varias entidades/keys, key inexistente, entidad borrada, atributos ausentes, timezone/DST/mes calendario, ALL_DATA, AVG/NONE/FIRST/LAST, frontera páginas | equivalencia con timeseries y sin truncar agregaciones |
| CSV / CSV | Unicode, comillas, CRLF, ceros/null, nombres repetidos, injection con whitespace, 1M puntos, sink lento | parser independiente correcto y RSS acotado |
| PDF / PDF | cada tamaño, A4 portrait/landscape, multipágina, fila gigante, fuentes/acento, header/footer, image bomb, SVG/Canvas | sin recortes inesperados, aislamiento y tiempos medidos |
| Fórmulas / DATA | sintaxis, whitelist, ciclos, referencia borrada, null, división cero, no finitos, profundidad/fuzz | sin ejecución general; diagnostics estables |
| Preview / PREVIEW | sin guardar, cambios rápidos datasource/periodo, respuestas invertidas, cancelar/salir, TTL/cache/revocación | mismo plan/render final; no respuesta obsoleta ni fuga |
| Widgets / WIDGET | sin datos/error, script no permitido, fuentes/animaciones, dashboard lento/lazy/ajeno | readiness explícita o fallo informado |
| Jobs / JOBS | simultáneos, límites global/tenant, renderer caído, restart backend, retry/lease, crash entre store/DB, cancelar al publicar | salida única completa o ausente, cleanup durable |
| Rule Chain / RULE | actor inválido, doble entrega, override bloque, core remoto, scheduler legacy | un servicio común, aceptación durable y resultado correlacionado |
| Migración / BACKEND | dry-run, fixture legacy, sección desconocida, replay, checksum output, restore backup | ningún original eliminado silenciosamente |
| UI / FRONTEND+I18N | crear/editar/guardar/duplicar, undo/redo, selectores scope, preview páginas, theme runtime, idiomas distribuidos | ningún texto clave crudo, tres roles completan flujos |

Fixtures sintéticos y deterministas con dos tenants, dos customers por tenant, tres roles creadores y un rol sin capacidad, entidades compartidas/privadas, dashboards mixtos, atributos de tres scopes y series con huecos. No usar credenciales ni datos productivos. Incluir revocación después de enqueue y después de generar, antes de descargar.

## Suites reproducibles previstas

Antes de suites pesadas leer `TEST_FAST.md`; ajustar memoria/paralelismo al entorno, sin asumir Docker disponible.

- backend-api y dao de `scripts/nodeforia/harness/harness-matrix.yml` para permisos, controllers y persistencia; ejecutar tests focalizados nuevos primero.
- rule-engine para nodo/contrato; regresión scheduler y transporte de comando en despliegue separado.
- frontend-build para editor; tests unitarios existentes del frontend y e2e ReportingBlackBoxTest/Playwright según fixture disponible.
- black-box en los hitos MVP/Advanced con Docker; medir carga por matriz de 15 en entorno declarado.
- docs-and-license y comprobación de enlaces/grafo para esta entrega.

Ejemplos de focalización que deberán ajustarse a clases añadidas: `mvn -pl application -am -Dtest=ReportRendererTest,ReportDataResolverTest -Dsurefire.failIfNoSpecifiedTests=false test`; permisos requieren entorno de ReportingControllerTest. No declarar cobertura pasando solo renderers unitarios.

## Evidencia exigida

Por tarea: commit/diff revisable, comando exacto, entorno/versiones, resultado y limitaciones. PDF: artefactos y comparativa de páginas; performance: CSV de medidas con RSS árbol de procesos y percentiles; seguridad: matriz de respuestas sin datos ajenos. Fixtures con definición/datos/renderer congelados verifican paridad preview/final mediante contenido y comparación visual tolerada, no checksum PDF por metadatos variables.

Release gate MVP=REPORT-021; Advanced=REPORT-022. Un test bloqueado se documenta y no cuenta como aprobado. Builds no sustituyen aceptación funcional ni pruebas de seguridad. Los 40 criterios de S41 se trazan en 02 y quedan completos al cerrar Advanced.
