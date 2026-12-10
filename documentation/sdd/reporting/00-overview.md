# Reporting v2 — SDD

Estado: aprobado el 2026-09-10; implementación incremental en curso. Fuente funcional: `evidencias/Reportes/NodeForIA_Reporting_SDD_Multiagente.md` y sus dos capturas.

## Decisiones principales

- Definición JSON validada, `schemaVersion: 2`, bloques con IDs estables, datasources y referencias tipadas. El legacy ya tiene `configuration.version: 2`: no se identifica el nuevo formato por el número aislado.
- Mantener fachada `/api/reporting`; separar compilación/autorización, consulta y renderizado. Preview y generación usan el mismo plan y renderer.
- CSV LONG por streaming independiente de PDF. PDF mediante worker aislado Playwright/Chromium; aprobación técnica definitiva condicionada a spike de fidelidad, seguridad y consumo.
- Reutilizar EntityQueryService, TimeseriesService, atributos, TinyMCE, widgets y JobManager; extenderlos mediante adaptadores, sin un segundo motor de telemetría o widgets.
- Ownership explícito de plantilla/output y revalidación de referencias en ejecución. Los creadores son `TENANT_ADMIN`, `TENANT_CONFIGURATOR` y `CUSTOMER_ADMIN`, según corrección explícita del usuario; se reutilizan los roles existentes.
- Jobs y almacenamiento acotado forman parte de Core: no esperar a la última fase para resolver límites de memoria y recuperación.
- Cada `TASK-ID` se entrega en un commit propio una vez cumplidos sus criterios y validaciones. El asunto del commit comienza por el identificador de tarea; no se mezclan tareas independientes y los ajustes de integración se atribuyen a la tarea que posee el contrato compartido.

## Índice

| Documento | Contenido |
| --- | --- |
| [01](01-current-state-analysis.md) | Evidencia de arquitectura actual y REUSE/EXTEND/REPLACE/NEW |
| [02](02-requirements.md) | Requisitos, prioridades y aceptación |
| [03](03-architecture.md) | Componentes, límites e integración |
| [04](04-domain-model.md) | Definición, bloques, variables y fórmulas |
| [05](05-data-model.md) | Persistencia y ownership |
| [06](06-api-design.md) | API y errores |
| [07](07-frontend-editor.md) | Editor, capturas, theme e i18n |
| [08](08-pdf-rendering.md) | Decisión tecnológica PDF |
| [09](09-csv-rendering.md) | CSV y streaming |
| [10](10-data-query-and-aggregation.md) | Periodos, consultas y agregación |
| [11](11-preview-architecture.md) | Preview común y cancelación |
| [12](12-widget-dashboard-integration.md) | Widgets y snapshots |
| [13](13-rule-chain-integration.md) | Automatización |
| [14](14-security-and-permissions.md) | Seguridad y roles |
| [15](15-performance-and-scalability.md) | Límites, jobs y observabilidad |
| [16](16-migration.md) | Migración y rollback |
| [17](17-testing-strategy.md) | Pruebas y aceptación |
| [18](18-implementation-plan.md) | Hitos y orden de ejecución |
| [19](19-agent-task-plan.md) | Tareas, ownership y grafo completo |
| [20](20-open-questions.md) | Decisiones pendientes y supuestos |

## MVP y evolución

MVP incluye permisos, definición versionada, consultas acotadas, CSV y PDF Core, preview sin guardar, variables, tablas básicas, jobs/output y migración segura. Advanced añade fórmulas, widgets, snapshots y Rule Chain. WIDE CSV, tamaño de papel Custom y formato condicional visual avanzado quedan Future, pero el modelo reserva sus extensiones. Los 40 criterios globales del encargo se cubren entre MVP y Advanced, no se anuncian como ya entregados.

La inspección de código y capturas está completada como análisis estático; no sustituye pruebas runtime, benchmarks ni auditoría exhaustiva. Los riesgos prioritarios son permisos por rol, delegación runAs, widgets con JavaScript, aislamiento del navegador y migración legacy.
