# Modelo de dominio

Propuesta contractual. `ReportTemplate` contiene identidad, ownership y revisión; `ReportDefinition` contiene contenido portable; `ReportExecution` contiene estado y snapshot; `ReportOutput` referencia un artefacto. Ningún estado de job, secreto o dataset completo se serializa en la definición.

```mermaid
classDiagram
  ReportTemplate "1" --> "1..*" ReportDefinition : revisiones
  ReportDefinition "1" *-- "0..*" ReportBlock
  ReportDefinition "1" *-- "0..*" DataSource
  ReportBlock --> VariableReference
  VariableReference --> DataSource
  ReportExecution --> ReportDefinition : snapshot
  ReportExecution --> ReportOutput
  PreviewContext --> ReportExecution : temporal
```

## Forma canónica

```json
{
  "schemaVersion": 2,
  "format": "PDF",
  "settings": {
    "locale": "es-ES",
    "timezone": "Europe/Madrid",
    "page": {"size": "A4", "orientation": "PORTRAIT", "unit": "MM", "margins": {"top": 15, "right": 15, "bottom": 15, "left": 15}, "headerSpace": 10, "footerSpace": 10}
  },
  "period": {"type": "RELATIVE", "value": 7, "unit": "DAYS", "timezone": "Europe/Madrid"},
  "dataSources": [{"id": "boiler", "entity": {"entityType": "DEVICE", "id": "00000000-0000-4000-8000-000000000001"}, "keys": [{"id": "temperature", "type": "TIME_SERIES", "key": "temperature", "valueType": "NUMBER"}], "aggregation": "AVG", "interval": {"mode": "AUTO"}}],
  "variables": [{"id": "avgTemperature", "sourceId": "boiler", "keyId": "temperature", "operation": "AVG", "periodMode": "REPORT"}],
  "blocks": [{"id": "title", "type": "HEADING", "text": "Consumo semanal", "level": "TITLE", "style": {"align": "CENTER", "fontSizePt": 24}}, {"id": "break", "type": "PAGE_BREAK"}],
  "header": [],
  "footer": [{"id": "page", "type": "RICH_TEXT", "content": [{"type": "systemVariable", "name": "pageNumber"}, {"type": "text", "text": " / "}, {"type": "systemVariable", "name": "totalPages"}]}]
}
```

El UUID es un ejemplo, no entidad del entorno. Persistencia usa `configuration` como envoltorio; el nuevo discriminante obligatorio `schemaVersion` más el shape evita confundir legacy `version: 2` con este modelo. Schema desconocido falla con error compatible, nunca se interpreta como legacy por defecto. JSON Schema y DTOs con fixtures compartidos son entregable REPORT-002, no existen todavía.

## Tipos y validación

- TimePeriod: RELATIVE(value entero positivo, unit MINUTES/HOURS/DAYS/WEEKS/MONTHS/YEARS, timezone), ABSOLUTE(startTs inclusivo, endTs exclusivo, timezone), ALL_DATA(timezone). Resolver a instantes UTC una vez por ejecución. ALL_DATA conserva límites/retención; no significa memoria infinita.
- DataSource: id estable, selector ENTITY o alias autorizado normalizado, keys tipadas ENTITY_FIELD/TIME_SERIES/CLIENT_ATTRIBUTE/SHARED_ATTRIBUTE/SERVER_ATTRIBUTE, aggregation, intervalo AUTO/FIXED, periodMode REPORT/OWN y period opcional. En CSV, OWN prevalece sobre periodo del reporte y su override general. En bloques PDF, precedencia: override de bloque → periodo OWN/NATIVE de bloque → periodo OWN de datasource → periodo de reporte efectivo. Fuentes con periodos incompatibles en una tabla requieren alineación explícita o rechazo. La expansión de alias se limita y revalida; un filtro nunca concede acceso.
- VariableReference: sourceId, keyId, operation LATEST/FIRST/LAST/AVG/MIN/MAX/AT_TIMESTAMP, timestamp y tolerancia cuando aplica, periodMode REPORT/OWN. Los atributos actuales no tienen historia implícita. Resolución de claves inexistentes devuelve diagnóstico/null según obligatoriedad, no valor inventado.
- SystemVariable: reportCreatedTime, userEmail, reportName, pageNumber, totalPages. Selector inserta nodos tipados; `${...}` legacy se convierte por parser, sin evaluar strings arbitrarios.
- Block: id, type, style, periodMode REPORT/OWN/NATIVE, period opcional. OWN representa USE_TABLE_PERIOD/USE_WIDGET_PERIOD/USE_DASHBOARD_PERIOD; NATIVE solo widget/dashboard con periodo nativo resoluble. Overrides por blockId prevalecen sobre propio/nativo y periodo del informe; rechazar IDs desconocidos.
- Estilo: familia de fuente permitida, tamaño pt, bold/italic/underline, color validado, alineación LEFT/CENTER/RIGHT/JUSTIFY, espaciado y márgenes. No aceptar CSS/URLs arbitrarios. Tema de documento resuelto al compilar para reproducibilidad.

Página admite A4/A3/A5/Letter/Legal y PORTRAIT/LANDSCAPE, conversión MM→pt interna. Rechazar márgenes/header/footer que dejen área útil no positiva. Custom reservado y rechazado hasta soportarlo.

## Bloques

HEADING (TITLE/H1/H2/H3); RICH_TEXT (AST párrafos, marcas, listas, colores, tamaños, variables y saltos); TABLE; WIDGET (descriptor/revisión permitidos); IMAGE (resourceId, dimensiones, aspectRatio, alineación/posición dentro del flujo); DASHBOARD_SNAPSHOT (dashboardId, state/revisión, viewport); PAGE_BREAK. Header/footer son listas restringidas de bloques sin recursión ni snapshots. Duplicar regenera IDs y remapea referencias; undo/redo conserva identidad hasta guardar nueva revisión.

TABLE: columns[{id,alias,source:TIMESTAMP|KEY|ATTRIBUTE|CONSTANT|FORMULA,reference?,expression?,format,style,width}], periodMode, alignment BUCKET/EXACT, rowStyle y headerStyle. Alias por defecto `deviceName-key`, editable, pero fórmulas referencian ID estable de columna. Timestamp primera columna por defecto. BUCKET usa rejilla del periodo/intervalo; EXACT hace unión externa de timestamps con null explícito. Sin interpolación silenciosa; ancho/alto y partición sujetos a presupuesto.

## Expresiones y nulabilidad

DSL aritmético parseado en AST: números, referencias de columna/variable, +,-,*,/, paréntesis y whitelist abs/min/max/round/coalesce. Sin asignaciones, loops, reflexión, IO ni acceso a objetos Java. Tipado previo, grafo topológico de columnas, ciclos rechazados, límites de longitud/nodos/profundidad/operaciones por fila. División por cero → null + diagnóstico localizado; configurable fallo estricto para plantillas que lo requieran. Valores no numéricos no se convierten implícitamente. `null` se propaga salvo coalesce; redondeo en presentación, cálculo con política decimal documentada. Comparación de motor existente y alternativas en 10.

Conditional formatting reserva reglas tipadas con predicado limitado, prioridad y estilo; no insertar JavaScript/CSS libre. Registrar límites y errores en plan y preview para que preview y output coincidan.
