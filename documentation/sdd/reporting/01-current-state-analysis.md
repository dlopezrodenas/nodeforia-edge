# 01 — Estado actual: evidencia del repositorio

Fecha de inspección: 2026-09-10. Este documento describe código inspeccionado, no una validación de ejecución. Las decisiones de evolución están identificadas como propuestas.

| Componente y evidencia | Comportamiento existente | Decisión |
|---|---|---|
| `application/src/main/java/tech/nodeforia/server/controller/ReportingController.java` | CRUD, import/export, generación síncrona y descarga bajo `/api/reporting`; todas las operaciones requieren Authority SYS_ADMIN o TENANT_ADMIN | EXTEND: mantener rutas, introducir DTOs y autorización por capacidades |
| `application/src/main/java/tech/nodeforia/server/service/reporting/DefaultTbReportingService.java#generateReport` | Persiste RUNNING, resuelve variables/datos, renderiza `byte[]`, limita a 5 MiB después de generar, guarda SUCCESS/FAILED dentro de método transaccional | REPLACE orquestación síncrona; conservar auditoría y fachada |
| `application/src/main/java/tech/nodeforia/server/service/reporting/ReportRenderer.java` | Abstracción por formato, resultado en memoria | EXTEND a sink/stream y resultado de metadatos |
| `application/src/main/java/tech/nodeforia/server/service/reporting/CsvReportRenderer.java#render` | CSV documental con metadatos y secciones; acumula listas y StringBuilder, neutraliza prefijos `=+-@` | REPLACE flujo de datos CSV v2; REUSE escape con pruebas ampliadas |
| `application/src/main/java/tech/nodeforia/server/service/reporting/HtmlReportRenderer.java` | Renderer HTML existente | REUSE únicamente compatibilidad legacy; no es un renderer PDF |
| `application/src/main/java/tech/nodeforia/server/service/reporting/ReportDataResolver.java#resolve` | `sections`: entityTable/latestTelemetryTable/alarmTable; EntityQueryService con SecurityUser; página cero, límite 50 por defecto/100 máximo; no series históricas de Reporting | EXTEND adaptación de consultas y autorización, REPLACE materialización de todo el dataset |
| `common/data/src/main/java/tech/nodeforia/server/common/data/reporting/ReportTemplate.java` | tenant/name/format/type/configuration/fileNamePattern/additionalInfo; sin customer, propietario, revisión ni schemaVersion explícitos | EXTEND |
| `common/data/src/main/java/tech/nodeforia/server/common/data/reporting/GeneratedReport.java` | tenant/template/createdBy/status/content; byte[] excluido de JSON con JsonIgnore | EXTEND como output; separar ejecución |
| `dao/src/main/resources/sql/schema-entities.sql` | report_template.configuration varchar(1000000); generated_report.content bytea; nombre único por tenant | EXTEND aditivo y migración reversible |
| `dao/src/main/java/tech/nodeforia/server/dao/service/validator/ReportTemplateDataValidator.java` | Valida nombre, formato, tipo y configuration objeto, no esquema ni referencias internas | EXTEND compilación y autorización semántica |
| `application/src/main/java/tech/nodeforia/server/service/job/DefaultJobManager.java` | submitJob/cancelJob/reprocessJob, distribución de tareas y lifecycle; procesadores extensibles | REUSE/EXTEND infraestructura |
| `common/data/src/main/java/tech/nodeforia/server/common/data/job/Job.java` | SUPPORTED_ENTITY_TYPES solo device/asset y perfiles; presetResult switch por JobType (solo DUMMY) | EXTEND antes de vincular REPORT_TEMPLATE; no asumir soporte listo |
| `application/src/main/java/tech/nodeforia/server/service/scheduler/DefaultSchedulerRuntimeService.java#generateReport` | GENERATE_REPORT ya ejecuta TbReportingService con runAsUserId y formato, verificando tenant del ejecutor | EXTEND hacia mismo servicio de jobs y contexto revalidado |
| `rule-engine/rule-engine-api/src/main/java/tech/nodeforia/rule/engine/api/TbContext.java` | Expone getJobService/getJobManager; búsqueda no encontró nodo Generate Report | NEW nodo; REUSE frontera API de jobs |
| `application/src/test/java/tech/nodeforia/server/controller/ReportingControllerTest.java` | Flujo CSV tenant admin y rechazo global customer; no cubre roles solicitados ni preview | EXTEND y sustituir rechazo indiscriminado por matriz |
| `msa/black-box-tests/src/test/java/tech/nodeforia/server/msa/connectivity/ReportingBlackBoxTest.java` | Suite black-box de Reporting existente | EXTEND regresiones tras migración |

## Brecha de roles confirmada

`common/data/src/main/java/tech/nodeforia/server/common/data/security/Authority.java` contiene SYS_ADMIN, TENANT_ADMIN y CUSTOMER_USER como autoridades de usuarios. `UserRole.java` añade roles de producto: TENANT_ADMIN, TENANT_CONFIGURATOR, CUSTOMER_ADMIN, CUSTOMER_CONFIGURATOR, CUSTOMER_OPERATOR, CUSTOMER_VIEWER y SYSADMIN. Por corrección expresa del usuario, el rol solicitado es **TENANT_CONFIGURATOR**, ya existente. `UserDataValidator` restringe qué roles pueden acompañar a cada autoridad. No hay que crear ni renombrar roles.

`TenantAdminPermissions.reportingPermissionChecker` permite operaciones para objetos Reporting del tenant sin capability específica. `CustomerUserPermissions` no registra Resource.REPORTING. `UserRolePermissionService` carece de capacidades Reporting. `DefaultTbReportingService.resolveExecutor` permite escoger cualquier usuario del mismo tenant: al ampliar acceso hay que impedir que un customer seleccione un tenant admin.

## Reutilización complementaria y límites

`BaseController.checkReportTemplateId/checkGeneratedReportId` reutilizan el patrón checkEntityId y Resource.REPORTING. `BaseReportTemplateService.save/deleteEntity` emiten SaveEntityEvent/DeleteEntityEvent. Conservar ambos y auditoría de entidades. Eliminar una plantilla hoy no elimina explícitamente sus outputs en ese servicio: la política nueva debe ser explícita, sin introducir cascadas destructivas.

Widgets, consultas temporales, recursos, editor y evidencia visual se desarrollan en [07](07-frontend-editor.md), [10](10-data-query-and-aggregation.md) y [12](12-widget-dashboard-integration.md). Ausencia de preview/PDF se refiere al paquete Reporting inspeccionado; no implica ausencia de capacidades similares en toda la plataforma.
