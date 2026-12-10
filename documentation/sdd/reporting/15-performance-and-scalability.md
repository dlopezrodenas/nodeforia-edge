# Rendimiento, ejecución y observabilidad

Situación comprobada: `DefaultTbReportingService.generateReport` es síncrono y transaccional; verifica 5 MiB después de renderizar. `CsvReportRenderer` acumula listas, StringBuilder y byte[]. Reemplazar el contrato de salida es necesario para streaming real. No hay benchmark de la solución propuesta todavía.

## Presupuestos iniciales de diseño

Valores propuestos para el spike, configurables por despliegue y tenant, no límites existentes ni garantías medidas:

| Recurso | Preview | Generación |
| --- | --- | --- |
| Documento JSON | 1 MiB, 200 bloques, profundidad 20 | igual |
| Datasources/keys | 20 entidades, 50 keys totales | 100 entidades, 200 keys totales |
| Lectura por lote | hasta 1000 puntos, presupuesto compartido | hasta 5000 puntos, presupuesto compartido |
| Filas | 1000 DATA, FINAL sujeto a política informada | 1 millón CSV; 20 000 celdas PDF iniciales |
| Tiempo | 10 s DATA / 30 s DOCUMENT | 120 s PDF / 300 s CSV |
| Concurrencia por tenant | 1 render | 2 jobs; cola máxima 20 |
| Artefacto | 10 MiB / TTL 10 min | 100 MiB CSV, 25 MiB PDF / retención propuesta 30 días |

Dimensionar worker PDF inicialmente con 1 proceso concurrente y cgroup de 1 GiB; medir RSS/CPU/tiempo y ajustar antes de fijar SLA. No deducir rendimiento de la elección tecnológica. Agregar límites globales para impedir que muchos tenants agoten el host. Políticas más restrictivas del entorno prevalecen; guardar límites efectivos en ejecución.

## Datos y almacenamiento

Paginación keyset por entidad/key/timestamp con rango final congelado; batching, backpressure y flush al sink. Detectar final de página sin repetir/perder timestamps; orden determinista. NONE no se convierte silenciosamente a AVG: recomendar intervalo o rechazar exceso. ALL_DATA descubre rango acotado por retención y presupuesto; lectura completa grande solo async.

Filesystem privado persistente para nodo único; store compartido/objeto privado para cluster. Store temporal → checksum/bytes → publicación atómica → vínculo SQL. Sin servir parciales. Garbage collector de huérfanos tras fallo entre storage y DB; borrado idempotente con retry. Cuota bytes por tenant y reserva previa aproximada; contador de bytes durante escritura detiene antes de superar límite. Imágenes limitadas por bytes y dimensiones descomprimidas, fuentes de catálogo local.

## Jobs y recuperación

Reutilizar `DefaultJobManager` y `JobProcessor` con JobType REPORT; `report_execution` amplía contexto y snapshot. Estados públicos QUEUED/RUNNING/COMPLETED/FAILED/CANCELLED, PENDING interno proyectado a QUEUED. Lease/heartbeat y recuperación deben probarse sobre infraestructura existente: no dar por resuelta la idempotencia de publicación.

Retry solo errores transitorios y con tope/backoff; permisos revocados, schema inválido y exceso de cuota no se reintentan automáticamente. Reinicio conserva contexto sin credenciales y recarga actor. Cancelar detiene consultas/browser, elimina parciales y evita commit. Progreso por etapas y filas conocidas; no mostrar porcentaje exacto si total desconocido. Regenerar crea ejecución nueva con snapshot elegido explícitamente, revalidando permisos actuales.

## Observabilidad

Counters: report_generation_total, report_generation_failed, report_preview_total, report_preview_failed. Histograms: report_generation_duration, report_pdf_render_duration, report_data_query_duration, report_output_size, report_preview_duration. Gauge: report_generation_queue_size y workers activos; añadir rechazos por cuota, cancelaciones y temporales huérfanos. Labels de baja cardinalidad (format,status,reason); no tenantId/jobId como labels de métricas.

Logs estructurados: reportId, templateId, tenantId, customerId, userId, jobId, correlationId, stage, duration y errorCode; acceso restringido, sin telemetría, emails, JSON íntegro ni tokens. Auditoría conserva crear/editar/generar/descargar/eliminar/regenerar/cancelar conforme al patrón de entidad. Alertas: cola sostenida, tiempo p95, fallos renderer y antigüedad de temporales.

Pruebas de carga reproducibles: 1/10/100 entidades, 1/10 keys, 10k/100k/1M puntos, 1/2/4 workers; registrar versión, hardware, contenedor, RSS pico, CPU, p50/p95, bytes y errores. Aceptación: memoria acotada al crecer filas CSV, sin fuga cross-tenant, límite aplicado antes de OOM y recuperación sin outputs duplicados.

## Implementación REPORT-020

La admisión de `GeneratedReport` reserva el límite de salida en `additional_info.reportOutputLimitBytes`. Una transacción PostgreSQL con advisory lock global suma las reservas de informes QUEUED/RUNNING y el tamaño real de los terminados, y aplica topes globales y por tenant. El paso a RUNNING usa el mismo lock. Un retry desde FAILED vuelve a reservar; la recuperación de RUNNING mantiene su reserva. El límite se congela en el contexto del job y un stream acotado rechaza la escritura que lo superaría antes de publicarla.

Los valores iniciales configurables son 64 informes activos globales/22 por tenant, 8 RUNNING globales/2 por tenant y 20 GiB/1 GiB almacenados. La salida por informe admite hasta 100 MiB CSV, 25 MiB PDF o 5 MiB HTML. Los previews tienen 100 entradas globales/4 por tenant, 10 MiB por artefacto y TTL de diez minutos; una tarea programada elimina las entradas vencidas cada minuto. Estas cifras son límites de protección iniciales, no capacidad o SLA medidos.

El store filesystem publica un fichero completo sin reemplazar el primero si hay reentrega. El GC periódico solo considera artefactos con antigüedad superior a 24 horas y consulta referencias durables, incluido el job activo, antes de borrar. Ignora enlaces simbólicos y temporales activos del proceso; ante un fallo de consulta conserva el fichero. La limpieza de referencias entre la comprobación SQL y el borrado exige que el filesystem sea privado para este servicio o se coordine externamente al operar en cluster. Los informes vinculados no se eliminan por antigüedad: su retención sigue siendo una decisión operativa pendiente.

Las métricas Micrometer `reporting.active`, `reporting.completed`, `reporting.duration`, `reporting.output.bytes`, `reporting.rejections` y `reporting.orphans.deleted` usan dimensiones cerradas (`mode`, `format`, `outcome`, `reason`, `kind`). No contienen IDs de tenant, usuario o job. No se han fijado umbrales p95 ni tamaño definitivo del pool desde estas pruebas.
