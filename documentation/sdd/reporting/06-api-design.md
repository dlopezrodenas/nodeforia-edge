# 06 — API propuesta y compatibilidad

Base existente: `/api/reporting`, `ReportingController`. Se conservan nombres template/templates/generated. Todas las nuevas operaciones pasan por autorización de Reporting y autorización de referencias. IDs de tenant/customer/owner del cuerpo nunca cambian el contexto autenticado.

| Método/ruta relativa | Contrato | Estado |
|---|---|---|
| POST /template | TemplateWrite{name,format,type,configuration,fileNamePattern,id?,version?}; configuration=ReportDefinition v2 | existente, ampliar DTO; 200 |
| GET /templates | pageSize 1..100, page≥0, textSearch, sortProperty whitelist, sortOrder ASC/DESC | existente, PageData; filtrar scope antes del conteo |
| GET /template/{id} | TemplateView + version/owner/customer | existente |
| DELETE /template/{id} | archivo lógico v2; sin borrar outputs | existente; documentar cambio funcional |
| POST /template/import | mismo DTO sin identidad persistente; validar todas las referencias como creación | existente |
| GET /template/{id}/export | definición portable; omitir contexto interno y secretos | existente |
| POST /template/{id}/duplicate | {name,version}; nuevo id/owner/revisión | nueva |
| POST /template/{id}/generate | GenerationRequest; legado síncrono acotado, modo async explícito devuelve JobView | existente, extensión negociada |
| POST /preview | PreviewRequest sin guardar; 202 PreviewView | nueva |
| GET /preview/{id} | estado, warnings, resolvedPeriod, truncation, artifact metadata | nueva |
| GET /preview/{id}/content | PDF real o CSV limitado; privado y temporal | nueva |
| DELETE /preview/{id} | cancelación idempotente; 204 | nueva |
| POST /preview/validate | definición/bloque/expresión; 200 diagnostics tipados sin ejecutar fórmulas arbitrarias | nueva |
| GET /jobs | PageData<JobView> scope Reporting | nueva proyección sobre infraestructura jobs |
| GET /jobs/{id} | JobView y progreso | nueva |
| POST /jobs/{id}/cancel | 202; operación repetida terminal devuelve estado vigente | nueva |
| GET /generated | PageData<GeneratedReportView>; templateId opcional, rango/estado/formato | existente ampliar |
| GET /generated/{id} | metadatos sin content/storage_key | existente |
| GET /generated/{id}/download | stream autenticado; Content-Disposition saneado, Content-Length si conocido, no-store | existente ampliar streaming |
| DELETE /generated/{id} | marca inaccesible inmediata y borrado durable posterior | existente |
| POST /generated/{id}/regenerate | nueva ejecución de snapshot original; permisos vigentes; 202 | nueva |

```json
{
  "executionMode": "ASYNC",
  "templateRevision": 3,
  "format": "CSV",
  "periodOverride": {"type": "ABSOLUTE", "startTs": 1788213600000, "endTs": 1788300000000, "timezone": "Europe/Madrid"},
  "blockPeriodOverrides": {},
  "idempotencyKey": "daily-export-2026-09-01"
}
```

ASYNC requiere 202 + Location `/api/reporting/jobs/{id}` y JobView{id,status,templateId,templateRevision,createdTime,startedTime,completedTime,progress,outputId,errorCode}. Clientes legacy que omiten executionMode conservan GeneratedReport y status SUCCESS/FAILED, con tamaño/tiempo acotados; no cambiar silenciosamente el DTO de respuesta. Retirada futura del modo síncrono requiere versión/aviso. `runAsUserId` legacy: actor propio permitido; actor distinto solo concesión explícita administrativa, comprobada también por servicio. No aceptar formato incompatible con definición CSV/PDF; error 400, no conversión accidental.

PreviewRequest = {definition, format, level: DATA|DOCUMENT|FINAL, blockIds?, clientRevision, periodOverride?, blockPeriodOverrides?}. Actor/tenant/customer los fija el servidor. Respuesta incorpora clientRevision, definitionHash, resolvedPeriod, dataSnapshotId, expiresTime, truncated, warnings y diagnostics[{path,code,messageKey,args}]. FINAL ejecuta el mismo renderer que generación; si hay límite efectivo, informa truncation y no promete dataset idéntico. Generación puede reutilizar snapshot no caducado tras revalidación; telemetría mutable fuera de ese snapshot puede cambiar el resultado.

## Errores y validación

Reutilizar sobre de errores de BaseController/NodeForIAException; añadir códigos de dominio sin respuestas ad hoc: INVALID_DEFINITION/INVALID_PERIOD/INVALID_FORMULA/UNSUPPORTED_FORMAT (400), UNAUTHENTICATED (401), REPORTING_FORBIDDEN (403), ENTITY_NOT_FOUND (404 siguiendo política anti-enumeración existente), REVISION_CONFLICT/IDEMPOTENCY_CONFLICT (409), PREVIEW_EXPIRED (410), PAYLOAD_LIMIT (413), QUOTA_EXCEEDED (429), RENDERER_UNAVAILABLE (503). Error de trabajo aceptado aparece como FAILED con código saneado, no stack trace. No revelar nombres ni existencia de recursos ajenos en diagnostics.

Guardar valida schema, referencias, claves y capacidades; preview/generate vuelven a validarlos. Limitar profundidad, bloques, keys, entidades, bytes y paginación. `blockPeriodOverrides` usa IDs estables de bloques existentes; rechazar desconocidos y tipos incompatibles. La misma idempotencyKey y payload canónico devuelve job previo; payload distinto 409. No confiar en tenantId opcional de listado salvo modo SYS_ADMIN explícito que conserve política definida en [14](14-security-and-permissions.md).
