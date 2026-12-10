# 05 — Persistencia propuesta

Todo cambio aquí es diseño pendiente de implementación. Mantener report_template y generated_report, servicios DAO, eventos y IDs existentes. No usar additionalInfo como frontera de autorización.

## Tablas y campos

| Objeto | Extensión propuesta | Invariantes |
|---|---|---|
| report_template | customer_id nullable, owner_user_id nullable solo legacy, version bigint, schema_version int, archived boolean, updated_time bigint | tenant inmutable; customer/owner derivados del actor en creación; version optimista; configuration contiene ReportDefinition schemaVersion 2 |
| report_template_revision (nueva) | template_id, revision, tenant_id, customer_id, definition, definition_hash, created_by, created_time, migration_source | PK(template_id,revision); revisión inmutable; captura configuración previa antes de actualizar |
| job (existente) | JobType REPORT, configuración/resultados tipados; sin nueva cola propia | ampliar Job.SUPPORTED_ENTITY_TYPES, presetResult, serialización y procesamiento antes de uso |
| report_execution (nueva extensión 1:1 de job) | job_id PK, tenant_id, customer_id, actor_user_id, initiator_user_id, template_id nullable, template_revision, definition_snapshot, definition_hash, resolved_period, authorization_context, trigger_type, trigger_id, idempotency_key, started_time, completed_time, expires_time, output_id, error_code | ejecución fija revisión y periodo; plantilla efímera solo preview; contexto no contiene JWT/password; configuración nunca concede permisos |
| generated_report | job_id nullable legacy, customer_id nullable, owner_user_id, template_revision, storage_backend, storage_key, checksum, expires_time, deleted_time | mantiene campos legacy; bytea solo lectura/transición; storage_key interno no expuesto; objeto publicado completo o ausente |
| report_resource_binding (nueva si recurso no posee ACL customer) | tenant_id, customer_id, resource_id, owner_user_id | restringe imágenes privadas sin ampliar globalmente permisos de recursos |

La revisión actual permanece en configuration para compatibilidad del DAO. Mantener varchar y JsonConverter inicialmente; JSONB es optimización futura, no requisito. Límite del documento 1 MiB configurable, sin blobs ni datasets resueltos. Migración de unique(tenant_id,name): preservar inicialmente y devolver conflicto descriptivo; si se habilitan nombres repetidos por customer, migrar a índices parciales tenant/name con customer null y tenant/customer/name con customer no null tras prueba de compatibilidad.

Índices nuevos: templates(tenant_id,customer_id,archived,created_time,id); executions(tenant_id,customer_id,created_time,job_id); outputs(tenant_id,customer_id,created_time,id) y expires_time. Unicidad de idempotencia por tenant + actor + trigger + key. Paginación filtrada en SQL, incluyendo conteo, nunca filtrar después de paginar.

## Estados y almacenamiento

Reutilizar JobStatus: QUEUED → PENDING (infraestructura interna) → RUNNING → COMPLETED/FAILED/CANCELLED. API Reporting normaliza PENDING a QUEUED. No reutilizar SUCCESS legacy como estado del job: adaptar GeneratedReportStatus.SUCCESS a COMPLETED en proyección nueva; consumidores antiguos conservan SUCCESS.

OutputStore es un puerto nuevo para escritura streaming y apertura autenticada. MVP filesystem compartido con volumen persistente en despliegue local; varios nodos requieren almacenamiento compartido u objeto privado compatible S3 como adaptador. No se ha confirmado un object store de outputs reutilizable en Reporting: no presentarlo como existente. Key generado por servidor, rutas normalizadas, temporales fuera de directorios públicos, checksum/size al finalizar. Publicación atómica y limpieza de parciales; una transacción corta enlaza output y job, sin transacción SQL abierta durante render.

Reintentos usan snapshot inmutable, reevaluación de permisos y key determinista por ejecución/intento; un solo output vigente. Cancelación no publica artefactos. Un reconciliador elimina temporales huérfanos por TTL y reintenta borrados; métricas por edad. Retención y cuotas parametrizadas por tenant, registradas en ejecución. Descarga de legacy continúa desde bytea hasta verificar copia por checksum; no borrar original en la misma fase de migración.

## Validación de integridad

Comprobar tenant/customer coincidentes entre plantilla, revisión, job y output. Borrado de usuario deshabilita futuras ejecuciones pero conserva atribución histórica; owner desconocido legacy no se inventa. Archivar plantilla preserva revisión/output y bloquea nuevas generaciones. Borrado de customer/tenant requiere usar lifecycle existente y limpieza durable del store. Preview temporal no crea plantilla/revisión permanente; su registro de control posee actor, scope, expiración y cancelación.
