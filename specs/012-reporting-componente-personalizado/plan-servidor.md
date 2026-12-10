# Plan 012 — Componente personalizado en informes

## Archivos y responsabilidades

- `common/data/src/main/java/tech/nodeforia/server/common/data/reporting/ReportBlock.java` — tipo de bloque `CUSTOM_COMPONENT`. Cubre: RF-1.
- `common/data/src/main/java/tech/nodeforia/server/common/data/reporting/ReportCustomComponentDefinition.java` — frontera estricta de entrada: campos permitidos, límites, alias, referencias. Cubre: RF-1, RF-3.
- `common/data/src/main/java/tech/nodeforia/server/common/data/reporting/ReportDefinitionValidator.java` — integración de la validación por regiones. Cubre: RF-1.
- `application/src/main/java/tech/nodeforia/server/service/reporting/data/CustomComponentSnapshot.java` y `DefaultReportDataProvider.java` — resolución de series/latest y snapshot congelado. Cubre: RF-2, RF-5.
- `application/src/main/java/tech/nodeforia/server/service/reporting/pdf/CustomComponentHtmlRenderer.java` — payload Base64 (id + configuración + snapshot + variables) para el worker. Cubre: RF-2, RF-3.
- `application/src/main/java/tech/nodeforia/server/service/reporting/pdf/PdfWorkerClient.java` y `PdfReportRenderer.java` — invocación del worker y diagnóstico `CUSTOM_COMPONENT_RENDER_FAILED`. Cubre: RF-2, RF-4.
- `msa/report-renderer/` (`custom.cjs`, `custom.test.cjs`) — ejecución aislada de JS, saneo HTML/CSS, conversión Markdown→HTML. Cubre: RF-2, RF-4, RF-5.
- `ui-ngx/src/app/modules/home/pages/reporting/editor/pdf-code-editor.component.ts` y `pdf-rich-html.ts` — editor Ace con selector Markdown/HTML, formateo Prettier y conversión enriquecida. Cubre: RF-1.
- `application/src/main/java/tech/nodeforia/server/service/reporting/preview/*` — preview congelado coherente con la salida. Cubre: RF-5.

## Funciones puras

- `ReportCustomComponentDefinition.validateConfiguration(config, definition)` → violaciones de contrato sin efectos laterales.
- `tableProxy(block)` → proxy `TABLE` para alimentar el motor de tablas común.

## Algoritmo (pseudocódigo)

1. Validar definición: región, formato, conteo, campos, referencias a dataSources.
2. Resolver datos autorizados (series/latest/constantes/fórmulas) y congelar snapshot.
3. Empaquetar configuración + snapshot + variables en Base64 (`data-nf-custom`).
4. El worker desempaqueta, sanea HTML/CSS, ejecuta JS aislado, renderiza y devuelve HTML vectorial.
5. Ante fallo: diagnóstico por bloque y continuar el documento.

## Interfaz

Bloque «Componente personalizado» en el editor PDF con pestañas de datos (timeseries, last values, constantes, fórmulas), editores de código con sintaxis/formateo y preview DATA/HTML; ayuda de `data`/`ctx` integrada.

## Decisiones técnicas

- **Worker aislado, nunca `eval` en servidor**: el código de usuario solo corre en Chromium aislado. *Alternativa descartada:* Nashorn/GraalVM en proceso, por riesgo de escape y acoplamiento.
- **Payload Base64 fuera del markup**: evita inyección de HTML en el documento de impresión. *Alternativa descartada:* serializar en atributos/JSON inline.
- **HTML vectorial**: texto seleccionable en el PDF. *Alternativa descartada:* rasterizar a imagen, que pierde selección y búsqueda.

## Estrategia de tests

- JUnit: `ReportDefinitionTest`, `CustomComponentSnapshotTest`, `CustomComponentHtmlRendererTest`, `PdfWorkerClientTest`, `TablePreviewRendererTest`, `DefaultReportPreviewServiceTest`. Cubre: RF-1..RF-5.
- Node (`custom.test.cjs`) en `msa/report-renderer`: 40/40 con Chromium real, incluido el fix de HTML multilínea. Cubre: RF-4, RF-5.
- Karma: `pdf-rich-html.spec.ts`, `pdf-code-format.spec.ts`.

## Cobertura de RF

| Parte del plan | RF que cubre |
|---|---|
| Contrato y validador (`common/data`) | RF-1, RF-3 |
| Snapshot y proveedor de datos | RF-2, RF-5 |
| Renderer payload + `PdfWorkerClient` | RF-2, RF-3, RF-4 |
| Worker `msa/report-renderer` | RF-2, RF-4, RF-5 |
| Editor UI (`pdf-code-editor`, `pdf-rich-html`) | RF-1 |
