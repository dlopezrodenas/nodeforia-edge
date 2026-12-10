# Plan 010 — Tablas de datos en informes

## Archivos y responsabilidades
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/dialogs/table-config-dialog/` — Modal de configuración de tabla con pestañas.
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/services/table-preview/` — Servicio de previsualización de datos.
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-pdf-editor/models/table-definition.model.ts` — `ReportTableDefinition` con columnas y estilos.
- `common/data/src/main/java/tech/nodeforia/server/common/data/reporting/ReportTableDefinition.java` — Entidad de definición de tabla.
- `application/src/main/java/tech/nodeforia/server/service/reporting/table/TableEngine.java` — Motor de generación de tablas.
- `application/src/main/java/tech/nodeforia/server/service/reporting/table/TableDataProvider.java` — Proveedor de datos por entidad.
- `application/src/main/java/tech/nodeforia/server/service/reporting/table/TableFormulaPlan.java` — Plan de ejecución de fórmulas.
- `application/src/main/java/tech/nodeforia/server/service/reporting/table/ArithmeticExpression.java` — Evaluador DSL seguro.

## Funciones puras
- `parseFormula(dsl, availableColumns)` → AST validado o error de sintaxis.
- `evaluateFormula(ast, rowData)` → valor numérico o "N/A".
- `buildTableRows(entities, columns, timeWindow)` → matriz de datos.
- `detectCycles(formulas)` → lista de ciclos detectados (vacía si no hay).

## Algoritmo (pseudocódigo)
1. Al abrir modal TABLE: cargar `ReportTableDefinition` o crear nueva.
2. Al añadir columna: validar nombre único, tipo y expresión si es fórmula.
3. Al congelar tiempo: fijar `startTs`/`endTs` en la definición.
4. Al previsualizar: `TableDataProvider` consulta entidades, `TableFormulaPlan` ordena y evalúa fórmulas, devolver matriz.
5. Al generar PDF: `TableEngine` renderiza HTML con estilos y datos calculados.

## Interfaz
- Modal con pestañas: Columnas (lista editable), Estilos (colores, bordes, fuentes), Datos (entidades, ventana temporal).
- Previsualización en la parte inferior del modal con paginación.
- Botones Aplicar/Cancelar: Aplicar guarda la definición en el bloque, Cancelar descarta cambios.

## Decisiones técnicas
- **DSL propio**: más seguro y controlado que expresiones JavaScript/SpEL. *Alternativa descartada:* MVEL/SpEL (riesgo de inyección).
- **Fila por entidad**: patrón estándar en informes IoT. *Alternativa descartada:* tabla dinámica tipo pivot (complejidad excesiva).
- **Snapshot privado**: permite reutilizar sin compartir entre tenants. *Alternativa descartada:* plantillas globales (problemas de permisos).

## Estrategia de tests
- `yarn test` en `table-config-dialog` y `table-preview`. Cubre: RF-1, RF-2, RF-3.
- `mvn test -pl application` en `TableEngineTest`, `TableFormulaPlanTest`, `ArithmeticExpressionTest`. Cubre: RF-2, RF-4, RF-5, RF-6, RF-7.

## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| `table-config-dialog`, `ReportTableDefinition` | RF-1, RF-8 |
| `ArithmeticExpression`, `TableFormulaPlan` | RF-2, RF-6, RF-7 |
| `table-preview`, `TableDataProvider` | RF-3, RF-4, RF-5 |
| `TableEngine` | RF-7 |
