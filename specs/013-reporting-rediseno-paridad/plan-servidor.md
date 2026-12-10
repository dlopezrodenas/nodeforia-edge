# Plan 013 — Rediseño Reporting y paridad con referencia

## Archivos y responsabilidades

- `ui-ngx/src/app/shared/models/reporting.models.ts` — contrato `ReportDefinitionV2.period` y modos REPORT/OWN/NATIVE. Cubre: RF-1.
- `ui-ngx/src/app/modules/home/pages/reporting/report-template-dialog.component.*` — alta sin HTML; formato PDF/CSV. Cubre: RF-3.
- `ui-ngx/src/app/modules/home/pages/reporting/editor/pdf-report-editor.component.*` y store — ventana general visible, edición directa de título/texto, sin buscador ni propiedades genéricas. Cubre: RF-1.
- `ui-ngx/src/app/modules/home/pages/reporting/reporting.component.*` — papelera visible y flujo de borrado. Cubre: RF-6.
- `application/src/main/java/tech/nodeforia/server/controller/ReportingController.java` y `service/reporting/` — API de borrado, cleanup/storage, rechazo HTML y limpieza de históricos. Cubre: RF-3, RF-6.
- `common/data/src/main/java/tech/nodeforia/server/common/data/scheduler/SchedulerEventReportConfig.java` y `ui-ngx/.../scheduler/scheduler-event-dialog.component.*` — PDF seleccionable y ventana en `/schedulerEvents`. Cubre: RF-2.
- `rule-engine/rule-engine-components/.../action/TbGenerateReportNode*` — reparación del editor/directiva y plantilla/período fijos o del mensaje. Cubre: RF-2.
- `application/.../reporting/csv/*` + configurador compartido de tabla (`pdf-table.model.ts`, `TableEngine`, `TableDataProvider`) — paridad CSV. Cubre: RF-4.
- `application/src/main/java/tech/nodeforia/server/service/reporting/capture/DashboardCaptureHtmlRenderer.java` y `ReportDashboardCaptureResolver.java` — tiras PNG acotadas, readiness y diagnóstico. Cubre: RF-5.
- `documentation/sdd/reporting/21-reference-parity-plan.md` — matriz PAR-00 y plan de paridad 35 PDF + 4 CSV + C36/CSV05. Cubre: RF-7.

## Funciones puras

- Resolución de período efectivo `(plantilla, overrideEjecucion, hoy)` → `{start, end, timezone, origen}`, determinista y persistida por trabajo.

## Algoritmo (pseudocódigo)

1. Resolver una vez la ventana efectiva al iniciar el trabajo; heredar/sustituir por bloque según modo.
2. Generar con los mismos datos congelados para preview y salida (PDF worker aislado; CSV streaming).
3. Captura: autorizar acceso temporal, esperar señal de datos listos o timeout con diagnóstico, renderizar tiras PNG.
4. Borrado idempotente registro+archivo; limpieza HTML tras respaldo con recuentos verificables.

## Interfaz

Pestaña «Ventana temporal del informe» en plantilla; diálogo de planificador con PDF y período; editor simplificado con edición directa; bloque de captura con preview y diagnósticos; papelera homogénea en listado de generados.

## Decisiones técnicas

- **Retirada total de HTML como salida**: se conserva solo el HTML interno del renderer PDF y el del componente personalizado. *Alternativa descartada:* mantener HTML «de solo lectura», por deuda y confusión de formatos.
- **Un solo motor de tabla/fórmulas** para PDF/CSV/C36: el servidor es autoridad de cálculo. *Alternativa descartada:* evaluador JS paralelo en el frontend.
- **Readiness por señal de datos, no retardo fijo**: «sin datos» tras respuesta completa es válido; carga pendiente no. *Alternativa descartada:* `sleep` fijo, no reproducible.
- **Olas multiagente** (editor, automatización, captura + integrador) con ownership de rutas. *Alternativa descartada:* big-bang en una sola rama.

## Estrategia de tests

- Unitarios de resolución temporal (DST Madrid, calendario, relativos, inválidos), overrides, migración, borrado/storage y nodo (Success/Failure). Cubre: RF-1, RF-2, RF-3, RF-6.
- Integración: generación manual/scheduler/regla con igual período efectivo; CSV parseado y PDF inspeccionado. Cubre: RF-1, RF-2, RF-4.
- Captura real con retrasos controlados, cero muestras, errores y timeout. Cubre: RF-5.
- Karma del editor (96 pruebas ya en verde en integración) y regresión de widgets. Cubre: RF-1, RF-5.

## Cobertura de RF

| Parte del plan | RF que cubre |
|---|---|
| Contrato de períodos + editor/planificador/nodo | RF-1, RF-2 |
| Controller/servicio + cleanup HTML | RF-3, RF-6 |
| Configurador CSV compartido | RF-4 |
| `DashboardCaptureHtmlRenderer` + resolver | RF-5 |
| Matriz PAR y plan de referencia | RF-7 |
