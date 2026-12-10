# Plan 011 — Gráficas y etiquetas en informes PDF

## Archivos y responsabilidades
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/pdf-editor-block/chart-block/` — Componente de bloque CHART.
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/pdf-editor-block/value-block/` — Componente de bloque VALUE (etiqueta).
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/pdf-editor-properties/chart-properties/` — Inspector de gráficas (series, ejes, colores).
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/pdf-editor-properties/value-properties/` — Inspector de etiquetas (fuente, formato, ausencia).
- `application/src/main/java/tech/nodeforia/server/service/reporting/chart/ChartRenderer.java` — Renderizado SVG de ECharts en worker.
- `application/src/main/java/tech/nodeforia/server/service/reporting/chart/ChartDataProvider.java` — Consulta y downsampling de series.
- `application/src/main/java/tech/nodeforia/server/service/reporting/ValueResolver.java` — Resolución de valores LAST/LATEST y formato.

## Funciones puras
- `buildChartConfig(series, axes, type, colors)` → JSON de configuración ECharts.
- `downsampleSeries(points, maxPoints)` → serie reducida con agregación AVG.
- `formatValue(value, format, absenceText)` → texto formateado o texto de ausencia.
- `validateAxes(axes)` → lista de errores (mínimo >= máximo, ejes duplicados).

## Algoritmo (pseudocódigo)
1. Al añadir CHART: crear bloque con configuración por defecto (1 serie, 1 eje Y, líneas).
2. Al añadir serie: seleccionar entidad + telemetría, asignar color y eje Y.
3. Al configurar ejes: validar límites, permitir automático o manual.
4. Al generar PDF: `ChartDataProvider` consulta series, aplica downsampling, `ChartRenderer` genera SVG con ECharts en worker Chromium.
5. Al añadir VALUE: seleccionar fuente (LAST/LATEST/atributo), formato y texto de ausencia.
6. Al generar PDF: `ValueResolver` consulta el valor, aplica formato y devuelve texto.

## Interfaz
- Inspector de CHART: lista de series con selector de entidad/telemetría, color picker, tipo de gráfica, pestaña de ejes Y.
- Inspector de VALUE: selector de fuente, formato numérico (decimales, unidades), texto para ausencia.
- Vista previa de gráfica en el lienzo (placeholder con esquema de colores).

## Decisiones técnicas
- **ECharts SSR**: genera SVG en el worker, máxima fidelidad en PDF. *Alternativa descartada:* Chart.js (renderizado canvas, menor calidad en impresión).
- **Downsampling AVG**: preserva la forma de la curva mejor que muestreo aleatorio. *Alternativa descartada:* LTTB (más complejo, beneficio marginal a 2000 puntos).
- **LAST vs LATEST**: LAST es el último valor conocido de la entidad, LATEST es el último en la ventana temporal del informe. *Alternativa descartada:* solo LATEST (puede dejar etiquetas vacías si la ventana es estrecha).

## Estrategia de tests
- `yarn test` en `chart-block`, `value-block`, `chart-properties`, `value-properties`. Cubre: RF-1, RF-2, RF-3, RF-5.
- `mvn test -pl application` en `ChartRendererTest`, `ChartDataProviderTest`, `ValueResolverTest`. Cubre: RF-4, RF-6, RF-7.

## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| `chart-block`, `chart-properties` | RF-1, RF-2, RF-3, RF-4 |
| `value-block`, `value-properties` | RF-5, RF-6 |
| `ChartRenderer`, `ChartDataProvider` | RF-4, RF-7 |
| `ValueResolver` | RF-5, RF-6 |
| Estilos y papelera comunes | RF-8 |
