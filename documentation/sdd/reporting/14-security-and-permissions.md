# 14 — Seguridad y permisos

## Modelo existente y cambio propuesto

Authority y UserRole son distintos. Evidencia: `common/data/.../security/Authority.java`, `UserRole.java`, `application/.../security/permission/UserRolePermissionService.java`, `dao/.../validator/UserDataValidator.java`. CUSTOMER_ADMIN utiliza Authority.CUSTOMER_USER. Por corrección expresa del usuario, el tercer rol de creación es **TENANT_CONFIGURATOR**, que ya existe bajo Authority.TENANT_ADMIN. Mantener sus capacidades y límites actuales; no crear roles ni equipararlo a TENANT_ADMIN.

Capacidades nuevas propuestas: CREATE_REPORTS, READ_REPORTS, MANAGE_REPORTS, GENERATE_REPORTS, PREVIEW_REPORTS, DOWNLOAD_REPORTS, DELEGATE_REPORT_EXECUTION. Capacidades no sustituyen el scope. TENANT_CONFIGURATOR recibe las seis primeras, conservando lecturas y restricciones existentes; Reporting no le concede administrar usuarios/customers ni delegar. Guardas del controller admiten autoridades base pertinentes y el servicio decide capacidades y ownership. Mantener `Resource.REPORTING`, extender TenantAdminPermissions y registrar checker específico en CustomerUserPermissions.

| Rol | Crear/preview/generate | Plantillas y outputs | Datos y referencias | Delegar |
|---|---|---|---|---|
| TENANT_ADMIN | sí | su tenant, incluso ámbitos customer bajo administración | únicamente permisos de entidad/operación existentes | concesión explícita auditada |
| TENANT_CONFIGURATOR | sí | ámbito tenant conservando política existente; no ampliar escrituras a objetos customer | lectura autorizada por política del rol, nunca inferida de administración | no |
| CUSTOMER_ADMIN | sí | ámbito de su customer; recursos tenant compartidos solo si ACL explícita | asignación/customer + autorización por tipo de dato | no |
| Otros roles customer | no por defecto | no por defecto | sin elevación por disponer de ID | no |
| SYS_ADMIN | compatibilidad administrativa | consulta metadatos con tenant explícito | no ejecutar datos tenant sin principal autorizado | solo concesión explícita |

TENANT_CONFIGURATOR hoy entra por autoridad TENANT_ADMIN; conservar este acceso y hacerlo explícito por capacidades. `TenantAdminPermissions.tenantEntityPermissionChecker` limita sus operaciones sobre entidades con customer a READ/READ_ATTRIBUTES/READ_TELEMETRY. Aplicar esa frontera al ampliar ReportTemplate con customer, sin reducir las lecturas autorizadas actuales.

## Evaluación obligatoria

```mermaid
flowchart TD
  Actor[Usuario autenticado + UserRole] --> Context[AuthorizationContext derivado en servidor]
  Context --> Capability[Capacidad de operación]
  Capability --> Template[Scope y ownership de plantilla]
  Template --> References[Entidades, dashboards, recursos y keys]
  References --> Queue[Persistir actor y scope; sin credenciales]
  Queue --> Revalidate[Recargar usuario y permisos al ejecutar]
  Revalidate --> Resolver[DataResolver con checks por operación]
  Resolver --> Output[Output restringido + autorización al descargar]
```

Aplicar en listado/conteo, creación, lectura, edición, import/export/duplicate, validación, preview, generación, cancelación, descarga, borrado, regeneración y automatización. El scope se deriva del usuario; editar tenant/customer/owner de un objeto existente se rechaza. Las listas filtran en DAO antes de paginar. El servicio, además del controller, aplica checks para evitar bypass por scheduler/nodos.

Por referencia: READ de entidad + READ_TELEMETRY para series y READ_ATTRIBUTES con scope CLIENT/SHARED/SERVER según reglas existentes. Resolver EntityQueryService con actor; comprobar también IDs explícitos, filtros, relaciones, aliases y cada expansión dinámica. Dashboard accesible no implica acceso a todas sus entidades: autorizar datasources antes de capturar. Para imágenes usar Resource.NF_RESOURCE; `CustomerUserPermissions` admite recursos según resourceType.isCustomerAccess y tenant, no ACL customer genérica. Reutilizarlo solo para recursos realmente compartidos; imágenes privadas necesitan binding customer adicional. No convertir un recurso del tenant en privado solo por ocultarlo del selector.

## Ejecución y revocación

Hoy `DefaultTbReportingService.resolveExecutor` solo verifica tenant del runAsUserId. Reemplazar por política: actor propio predeterminado; terceros requieren DELEGATE_REPORT_EXECUTION y concesión registrada. Conservar iniciador y ejecutor separados. Al desencolar, reintentar y antes de publicar output, recargar usuario activo, capabilities, customer y referencias; si cambian, cancelar/fallar cerrado. Para largas consultas revalidar por lote o versión de política. IDs persistidos y contexto capturado son restricciones, nunca credenciales.

Descargar exige permiso actual sobre output, scope actual del actor y referencias del manifiesto de ejecución: revocación de entidad/dashboard/recurso impide extraer su información histórica vía output. Plantilla archivada puede conservar descargas si el manifiesto sigue autorizado. Aplicar igual criterio a caché/preview, cuyo namespace incluye tenant/customer/actor, hash de definición, periodo resuelto y versión de autorización; invalidar al revocar, caducar rápido, no compartir por hash únicamente.

## Superficies de ataque

Render PDF sin acceso libre a red, metadata cloud, localhost o filesystem; recursos mediante bundle firmado de vida corta y mínimo alcance. Bloquear scripts de texto enriquecido/URLs peligrosas; allowlist de fuentes y MIME, límite de bytes/dimensiones y comprobación de contenido. Widget JS custom no confiable requiere aislamiento adicional y queda fuera del primer subconjunto soportado. Expression Engine sin eval ni acceso a clases/red. CSV neutraliza formula injection también con whitespace/control inicial; escape correcto de comillas y saltos. Logs no incluyen telemetría, tokens, HTML ni fórmulas con secretos. Almacenamiento privado y nombres saneados, sin path traversal; errores sin enumeración de entidades ajenas.

## Matriz mínima de pruebas

Para cada operación anterior: positivo de los tres roles; tenant A→B; customer A→B; configurator intentando escribir plantilla customer; manipulación de JSON profundo; key/attribute scope prohibido; dashboard con datasource ajeno; recurso privado ajeno; runAsUserId elevado; rol modificado mientras espera; usuario eliminado; reintento y descarga tras revocación; cancelación ajena; paginación y conteo sin filtración; preview sin guardar y caché entre actores. Agregar regresión de capacidades para demostrar que TENANT_CONFIGURATOR no adquiere administración adicional por los cambios Reporting.
