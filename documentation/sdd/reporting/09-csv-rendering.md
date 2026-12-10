# 09 — CSV independiente y streaming

Estado: diseño propuesto, `schemaVersion: 2`; sin implementación.

## Estado actual y elección

`application/src/main/java/tech/nodeforia/server/service/reporting/CsvReportRenderer.java` acumula listas, un StringBuilder y finalmente byte[]. Mezcla metadatos, texto y tablas con distintas cabeceras en un único archivo. Protege prefijos `=+-@` pero solo cuando son el primer carácter. `DefaultTbReportingService.java` comprueba 5 MiB después de materializar el resultado. REPLACE de la estrategia de buffering; conservar la intención de escapado y seguridad mediante casos de regresión. El contrato `ReportRenderResult` debe extenderse a output sink/reference, no mantener byte[] obligatorio.

PRIMARY: Java Apache Commons CSV con Writer sobre un sink limitado y dataset paginado. Ya está declarado `commons-csv.version=1.10.0` en `pom.xml`. [Commons CSV](https://commons.apache.org/proper/commons-csv/) ofrece formato/escapado; [CSVPrinter](https://commons.apache.org/proper/commons-csv/apidocs/org/apache/commons/csv/CSVPrinter.html) escribe sobre Appendable. La documentación web corresponde a otra versión: verificar API compatible con la versión local antes de programar. Licencia Apache-2.0, mantenimiento ASF. La librería no proporciona autorización, paginación de datos ni protección contra fórmulas automáticamente.

SECONDARY: encoder Java dedicado solo si un benchmark prueba un problema real del anterior, con coste propio de mantener escaping, Unicode y seguridad. REJECTED: exportación íntegra en navegador, StringBuilder global y renderer PDF como dependencia. No hay benchmarks que permitan afirmar cifras RAM/CPU. La memoria acotada depende de todo el pipeline, no de la librería CSV por sí sola.

## MVP LONG

Cabecera estable: `timestamp,deviceName,key,value`. Para Device, deviceName es el nombre; para otras entidades admitidas representa su nombre visible por compatibilidad con el formato solicitado. Metadata del output registra entityType/entityId por datasource y nombres congelados; la UI avisa de nombres repetidos. Futuro esquema extendido permite columnas entityId/entityType sin cambiar silenciosamente esta cabecera.

UTF-8, coma, CRLF, quoting RFC4180, números con punto y timestamp epoch milisegundos. No añadir líneas narrativas antes de la cabecera. BOM opcional de compatibilidad spreadsheet documentado en configuración. Timestamp vacío no equivale a epoch cero. Telemetría ausente no produce muestra; null presente se serializa campo vacío y se explica en metadata, porque MVP no distingue null de string vacío en CSV. Datasets sin muestras producen solo cabecera y estado COMPLETED con cero filas.

Orden determinista MVP por datasourceId/key/timestamp ascendente; no prometer orden cronológico global. Si se ofrece orden global, deberá implementarse merge paginado con heap acotado y empate por entityId/key, sin ordenar el dataset completo en RAM. No interpolar datos ni cambiar NONE por AVG silenciosamente.

Atributos: selección con scope SERVER/SHARED/CLIENT; no son historia de telemetría. Se exportan como filas snapshot separadas por key con prefijo estable `attribute.SERVER.serialNumber`, timestamp de última actualización si el servicio lo aporta; en otro caso vacío. La UI explica que son valores actuales leídos para el job, no valores históricos al inicio del periodo. Una constante de tabla no se convierte en falsa muestra histórica. Futuro WIDE necesita política de alineación y colisiones del capítulo [10](10-data-query-and-aggregation.md), por lo que no forma parte del CSV MVP.

## Flujo y límites

```mermaid
flowchart LR
  C[Compilación y autorización] --> Q[Cursor de queries por páginas]
  Q --> R[Filas tipadas]
  R --> S[CSVPrinter y sink con cuota]
  S --> T[Objeto temporal]
  T --> P[Publicación atómica de output]
```

El productor pide la siguiente página cuando el consumidor termina la actual. Máximo páginas en vuelo, entidades, keys, bytes por celda, total filas, total bytes, duración y jobs por tenant configurables. Escribir al almacenamiento temporal fuera de la transacción larga de DB; finalizar hash/tamaño y publicar solo tras flush/cierre correcto. Un error, límite excedido o cancelación elimina/invalida objeto parcial y marca estado explícito: nunca ofrecer archivo truncado como COMPLETED. El streaming hacia storage desacopla generación de una conexión HTTP lenta; la descarga posterior lee el objeto sin cargarlo entero.

Cancelación se comprueba antes de cada query, lote y escritura; propagar a futures y storage. Si el almacenamiento se ralentiza, backpressure frena lectura de telemetría. Registrar filas/bytes y punto de fallo sin valores sensibles. Los reintentos crean un objeto temporal nuevo; no concatenar al archivo anterior sin protocolo de checkpoint validado. Véase jobs/storage en capítulos [03](03-architecture.md) y [15](15-performance-and-scalability.md).

## Seguridad de celdas

Autorización por datasource antes de consultar y revalidación de job/output; nunca confiar en IDs de plantilla. Tratar valores, aliases y nombres como datos no confiables. Escapar comillas, comas y saltos mediante biblioteca. En modo spreadsheet-safe, anteponer apóstrofo a strings que puedan comenzar fórmula, incluidos prefijos tras espacios/control según reglas ensayadas; no convertir valores numéricos negativos tipados en texto por confundirlos con expresión. La elección y transformación se informa en metadata/UI. No ejecutar fórmulas del usuario al serializar CSV; únicamente resultados del motor acotado. Probar tab/CR/LF y variantes de `=`, `+`, `-`, `@`.

## Preview y aceptación

CSV preview usa el mismo plan, tipos, autorización, límites/intervalo efectivo y serialización; devuelve columnas/filas de muestra más `truncated`, resolvedPeriod, rowLimit y advertencias. La muestra no cambia la agregación del informe ni calcula medias sobre una página parcial. Cambio de datasource/periodo invalida y cancela; el cliente descarta respuesta cuyo requestId ya no está activo.

Aceptación: salida parseable por lector CSV independiente; escapado de comas/comillas/Unicode/newlines; fórmulas spreadsheet neutralizadas; varios devices/keys/atributos; cero filas; límites durante escritura; cancelación; permisos cruzados; storage lento sin crecimiento ilimitado; millones de muestras en fixture generado por páginas. Medir RSS en escalones de tamaño de dataset manteniendo concurrencia y tamaño de página, comprobar memoria acotada al buffer/driver/sink y no lineal con N. Documentar resultados, no asumir streaming por usar Writer.
