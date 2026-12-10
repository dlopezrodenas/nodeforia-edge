# Plan 009 — Editor PDF de informes

## Archivos y responsabilidades
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/` — Componente principal del editor (drag&drop CDK, inspector, undo/redo).
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/pdf-editor-canvas/` — Lienzo con secciones y columnas.
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/pdf-editor-block/` — Componentes de bloque (texto, imagen, tabla, gráfica, divisor).
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/pdf-editor-properties/` — Inspector de propiedades con formularios reactivos.
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/pdf-editor-undo/` — Servicio de pila de comandos.
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/dialogs/image-gallery-dialog/` — Diálogo de galería de imágenes (`ImageGalleryDialog`).
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/services/report-image-resolver/` — Resuelve URLs de imagen a data URL (validación PNG/JPEG).
- `ui-ngx/src/app/shared/components/tinymce/` — Wrapper de TinyMCE con configuración de fuentes, colores, enlaces.
- `application/src/main/java/tech/nodeforia/server/service/reporting/PdfReportRenderer.java` — Renderizado PDF en worker Chromium.
- `application/src/main/java/tech/nodeforia/server/service/reporting/ReportImageResolver.java` — Resolución de imágenes del tenant.

## Funciones puras
- `createBlock(type, section, column)` → bloque con ID único y propiedades por defecto.
- `resolveImageUrl(imageId, tenantId)` → data URL validada o error.
- `calculateColumnWidths(columns, totalWidth)` → anchos en porcentaje.
- `validateBlockContent(block)` → lista de errores de validación.

## Algoritmo (pseudocódigo)
1. Inicializar lienzo con secciones cabecera/documento/pie.
2. Al arrastrar bloque: crear instancia, asignar a sección/columna, añadir a pila undo.
3. Al editar propiedad: actualizar modelo, emitir cambio a previsualización, añadir a pila undo.
4. Al abrir imagen: mostrar galería, validar tipo, resolver a data URL, insertar en bloque.
5. Al generar PDF: serializar modelo JSON, enviar a `PdfReportRenderer` con worker Chromium.

## Interfaz
- Editor a pantalla completa con barra de herramientas superior (guardar, deshacer, rehacer, vista previa).
- Panel izquierdo: paleta de bloques arrastrables.
- Panel derecho: inspector de propiedades del bloque seleccionado.
- Lienzo central: secciones con columnas redimensionables.

## Decisiones técnicas
- **CDK Drag&Drop**: nativo de Angular, sin dependencias externas. *Alternativa descartada:* SortableJS (menos integración con formularios reactivos).
- **TinyMCE**: estándar en ThingsBoard, extensible con plugins personalizados. *Alternativa descartada:* Quill (menos soporte de tablas y estilos inline complejos).
- **Worker Chromium**: requisito de arquitectura para aislar el renderizado pesado. *Alternativa descartada:* Flying Saucer/iText (menor fidelidad CSS).

## Estrategia de tests
- `yarn test` en `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/`. Cubre: RF-1, RF-2, RF-3, RF-8.
- `mvn test -pl application` en `PdfReportRendererTest` y `ReportImageResolverTest`. Cubre: RF-6, RF-9.

## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| `pdf-editor-canvas`, `pdf-editor-block` | RF-1, RF-7 |
| `pdf-editor-properties`, TinyMCE | RF-2, RF-3, RF-4, RF-5 |
| `image-gallery-dialog`, `ReportImageResolver` | RF-6 |
| `pdf-editor-undo` | RF-8 |
| `PdfReportRenderer` | RF-9 |
