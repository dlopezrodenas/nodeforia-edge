# Decisiones abiertas y supuestos

## Resuelto por el usuario

Los roles creadores son TENANT_ADMIN, TENANT_CONFIGURATOR y CUSTOMER_ADMIN. Corregido el documento de partida y todo el SDD; no crear un rol nuevo ni equiparar configurator a administrador.

## Decisiones para aprobar el SDD

| Decisión | Propuesta concreta | Consecuencia |
| --- | --- | --- |
| Alcance inicial | MVP Core CSV/PDF/tablas básicas y preview; fórmulas/widgets/snapshots Advanced | evita prometer los 40 criterios en el primer hito; todos siguen en plan |
| Ownership | plantilla/output con tenant/customer/owner, permisos actuales y revalidación de referencias también descarga | una revocación puede impedir descargar un output histórico |
| Tecnología PDF | Playwright+Chromium aislado; spike antes de consolidar | añade worker y presupuesto de recursos |
| Operación inicial | volumen privado persistente para nodo único; store compartido/objeto privado si cluster | confirmar topología antes de despliegue, no afecta puerto OutputStore |

La aprobación del SDD puede aceptar estos valores propuestos; no se necesita decidir versiones de librerías para revisar arquitectura. El encargo exige aprobación explícita antes de tareas de desarrollo.

## Gates técnicos de implementación

- Confirmar TinyMCE exacto instalado, licencia/soporte y round-trip AST; TipTap es alternativa si el adaptador no satisface requisitos.
- Medir PDF con tablas, fuentes, widgets y concurrencia; no hay benchmarks de la solución nueva en esta entrega.
- Verificar FIRST/LAST por bucket: enum Aggregation existente no los ofrece directamente. Adaptar consultas de extremo global; definir extensión acotada para buckets sin N consultas descontroladas.
- Confirmar volumen y variedad de plantillas reales mediante inventario staging. El análisis actual es de código/capturas, no de base productiva.
- Fijar precisión de cálculo y tolerancia AT_TIMESTAMP con fixtures de tipos numéricos existentes antes de estabilizar el schema.
- Seleccionar catálogo inicial de widgets auditados; widgets arbitrarios con scripts/recursos no quedan habilitados por defecto.
- Validar cifrado/backup/retención del store según entorno. Propuestas iniciales de cuotas/TTL en 15, ajustables por medidas y necesidades.

## Respuestas a las 24 decisiones del encargo

| Preguntas S47 | Respuesta / capítulo |
| --- | --- |
| 1–4 formato, datasources, variables, periodos | JSON schemaVersion2, IDs estables, referencias tipadas, unión temporal; 04 |
| 5 reutilización timeseries | adaptadores sobre servicios existentes, límites y paging; 10 |
| 6 PDF | Chromium/Playwright aislado condicionado a spike; 08 |
| 7–8 tablas y fórmulas | columnas tipadas y AST DSL acotado; 04,10 |
| 9–10 widgets/snapshot | runtime auditado con datos congelados y readiness; 12 |
| 11–12 preview/paridad | pipeline común, snapshot/versiones/periodo fijos; 11 |
| 13–14 async/storage | JobManager + report_execution + OutputStore; 05,15 |
| 15–18 roles y revalidación | capacidades existentes extendidas, scope y checks runtime; 14 |
| 19 Rule Chain | contrato común durable sin dependencia application desde nodo; 13 |
| 20–21 versiones/migración | revisión inmutable, lector dual y dry-run conservando original; 05,16 |
| 22 RAM/CPU | streaming, presupuestos, pool, cgroups y medición; 15 |
| 23–24 MVP/Advanced/Future | clasificación trazable y fases; 02,18 |
