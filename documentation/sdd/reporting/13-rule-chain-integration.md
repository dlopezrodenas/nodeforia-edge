# 13 — Automatización y Rule Chains

## Evidencia y fronteras

`DefaultSchedulerRuntimeService.generateReport` ya resuelve plantilla/ejecutor y llama `TbReportingService.generateReport`; falla si GeneratedReportStatus no es SUCCESS. No se encontró nodo Reporting dedicado en rule-engine-components. `rule-engine/rule-engine-api/src/main/java/tech/nodeforia/rule/engine/api/TbContext.java` expone getJobManager/getJobService; `DefaultJobManager` en application procesa jobs mediante JobProcessor. Reutilizar estos contratos: **rule-engine-components no puede depender de application**.

Diseño propuesto: interfaz ReportGenerationService y DTOs de solicitud/contexto en módulo común/API compatible con ambas capas; implementación en application. Adaptador para Rule Engine utiliza envío durable del comando mediante infraestructura de jobs existente y autoridad persistida. El consumidor core invoca el mismo servicio que UI y scheduler; no duplicar compilación, resolver ni renderer. Añadir JobType.REPORT, serialización de configuración/resultados/tasks y soporte REPORT_TEMPLATE a Job; esos puntos no existen hoy.

```mermaid
flowchart TD
  Node[Generate Report RuleNode] --> API[Contrato común ReportGenerationService]
  UI[ReportingController] --> API
  Scheduler[SchedulerRuntimeService] --> API
  API --> Auth[Contexto persistido y autorización]
  Auth --> Job[JobManager: REPORT]
  Job --> Worker[ReportJobProcessor en core]
  Worker --> Recheck[Revalidación del actor y referencias]
  Recheck --> Engine[Compiler y DataResolver]
  Engine --> Renderer[PDF o CSV]
  Renderer --> Output[OutputStore]
```

## Contrato del nodo

Configuración del nodo: templateId fijo o referencia validada a un campo del mensaje, executionPrincipalId de una concesión autorizada al configurar, formato compatible, política de overrides y timeout de aceptación. No almacenar tokens. Entrada de datos permitida:

```json
{
  "templateId": "uuid",
  "periodOverride": {"type":"ABSOLUTE","startTs":1788213600000,"endTs":1788300000000,"timezone":"Europe/Madrid"},
  "blockPeriodOverrides": {
    "table-energy": {"type":"RELATIVE","value":7,"unit":"DAYS","timezone":"Europe/Madrid"}
  }
}
```

Contrato idéntico a GenerationRequest de [06](06-api-design.md); aceptar alias legacy period solo mediante adaptador explícito, sin dos interpretaciones temporales. Overrides de tabla/widget/dashboard se aplican por ID estable, limitados a periodos; no permiten reemplazar entityId, actor, tenant ni permisos. Resolver periodo relativo una vez al aceptar y persistirlo. Precedencia: override de bloque permitido → periodo local de bloque → override de reporte → periodo de plantilla.

Si existe periodo propio del datasource, la precedencia completa es la de 04/10: override bloque → OWN/NATIVE bloque → OWN datasource → reporte efectivo (override general o periodo de plantilla). No se permite sobrescribir seguridad ni entidades a través de periodos.

Relación Success significa comando duramente aceptado e incluye reportJobId; Failure significa rechazo/validación o fallo de aceptación. La finalización posterior publica evento REPORT_COMPLETED/REPORT_FAILED con jobId/outputId y código saneado, correlacionado al mensaje original. No retener el hilo del nodo esperando Chromium. Acknowledgement después de persistir job/comando; reentrega deduplicada por tenant + ruleChainId + nodeId + messageId + revisión de configuración. No prometer exactly-once: salida efectiva única con consumo al menos una vez.

## Identidad automatizada

Una Rule Chain no es un usuario y el originator no concede acceso. Contexto = tenant, customer restringido si aplica, principal persistido, configurador/initiator, ruleChainId, nodeId, revisión y concesión. Validar autoridad del configurador para usar plantilla y delegar identidad al guardar nodo; el principal debe existir, estar habilitado, pertenecer al mismo tenant y conservar permisos en cada intento. Revocación/cambio de customer falla cerrado. Campos de mensaje runAsUserId/customerId se rechazan. CUSTOMER_ADMIN puede crear reportes sin adquirir automáticamente permisos de administración de Rule Chains.

Scheduler migra al mismo submit; su resultado de disparo representa aceptación, con correlación durable al job para mostrar resultado definitivo. Actualizar tests que hoy esperan SUCCESS inmediato. No usar páginas de UI para invocar Reporting: Chromium es únicamente implementación del renderer PDF/snapshot.

## Pruebas de aceptación

Nodo con CSV/PDF llega al mismo pipeline; doble entrega produce un job; override inválido falla; principal eliminado/revocado entre cola y ejecución no consulta datos; customer no usa plantilla ajena; reinicio tras aceptación no pierde ejecución; timeout renderer produce evento de fallo sin reintento infinito. Probar monolito y despliegue separado core/rule-engine, asegurando ausencia de dependencia hacia application desde rule-engine-components.
