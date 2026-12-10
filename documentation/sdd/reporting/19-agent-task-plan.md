# Plan de tareas y grafo completo

Estado: aprobado el 2026-09-10; ejecución en curso. 16 épicas (R0–R15), 47 tareas.

## Contrato de ejecución

Cada agente lee el SDD y código antes de modificar, conserva cambios ajenos y reporta archivos, pruebas, riesgos y notas de integración. Rutas nuevas son propuestas, no archivos existentes. Dependencias significan aceptación del entregable previo, no solo inicio. Backend/QA validan ownership con fixtures tenant A/B y customer A/B. Los documentos citados por número se encuentran en el índice 00.

La unidad de entrega Git es la tarea: cada `TASK-ID` aceptada produce exactamente un commit lógico cuyo asunto comienza por el ID, por ejemplo `REPORT-004: implementar compiler temporal`. Antes del commit se ejecutan sus pruebas declaradas y `git diff --check`; el expediente registra hash, validaciones y pendientes. No se incluyen cambios de otra tarea ni se declara completada una tarea que todavía comparta cambios sin separar. Correcciones posteriores usan un nuevo commit con el mismo `TASK-ID` y una descripción específica; no se reescribe historia publicada salvo instrucción expresa.

PARALLELIZABLE=YES significa paralelizable con ramas del grafo que no compartan rutas; no autoriza escribir simultáneamente el mismo archivo. SECURITY es propietario de permisos; BACKEND de DAO/DTO; DATA de compiler/provider; CSV y PDF de adaptadores; JOBS de lifecycle; FRONTEND del editor; PREVIEW de servicio/vistas preview; WIDGET de adaptadores visuales; RULE del nodo; I18N de locales/estilos; QA de pruebas. El orquestador serializa puntos compartidos ReportingController, DTOs, ReportRenderer, routing y locales. Máximo operativo actual: orquestador + 3 agentes; cada wave se despacha en lotes sin conflictos.

## REPORT-001 — Discovery y contratos aprobados

- TASK-ID: REPORT-001
- TITLE: Discovery y contratos aprobados
- EPIC: R0
- OWNER: ARCHITECT
- DESCRIPTION: Implementar/validar discovery y contratos aprobados conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: ninguna
- FILES / MODULES: documentation/sdd/reporting/
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: SDD revisable y registro de aprobación.
- ACCEPTANCE CRITERIA: SDD trazable a código/capturas y aprobación registrada.
- TESTS: enlaces, cobertura y DAG. No ejecutados durante este diseño.
- RISK: LOW
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-002 — Schema y DTOs versionados

- TASK-ID: REPORT-002
- TITLE: Schema y DTOs versionados
- EPIC: R2
- OWNER: BACKEND
- DESCRIPTION: Implementar/validar schema y dtos versionados conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-001
- FILES / MODULES: common/data/**/reporting/
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: Schema distingue legacy version:2; fixtures válidos/inválidos compartidos.
- TESTS: unit schema, round-trip y límites. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-003 — Persistencia, revisiones y ownership

- TASK-ID: REPORT-003
- TITLE: Persistencia, revisiones y ownership
- EPIC: R2
- OWNER: BACKEND
- DESCRIPTION: Implementar/validar persistencia, revisiones y ownership conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-002, REPORT-SEC-001
- FILES / MODULES: dao/**/reporting/; schema SQL
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: revisión inmutable y filtro customer antes de paginar.
- TESTS: integration DAO, conflicto y conteo cross-customer. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-004 — Compiler y precedencia temporal

- TASK-ID: REPORT-004
- TITLE: Compiler y precedencia temporal
- EPIC: R3
- OWNER: DATA
- DESCRIPTION: Implementar/validar compiler y precedencia temporal conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-002
- FILES / MODULES: application/**/reporting/compiler/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: plan inmutable y un periodo resuelto; overrides por ID.
- TESTS: unit DST, meses, límites y overrides. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-005 — Provider timeseries y atributos

- TASK-ID: REPORT-005
- TITLE: Provider timeseries y atributos
- EPIC: R3
- OWNER: DATA
- DESCRIPTION: Implementar/validar provider timeseries y atributos conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-004, REPORT-SEC-005
- FILES / MODULES: application/**/reporting/data/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: consultas autorizadas por páginas, agregaciones correctas sin truncar promedio.
- TESTS: integration timeseries, FIRST/LAST y backpressure. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-006 — Jobs, contexto y output streaming

- TASK-ID: REPORT-006
- TITLE: Jobs, contexto y output streaming
- EPIC: R12
- OWNER: JOBS
- DESCRIPTION: Implementar/validar jobs, contexto y output streaming conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-003, REPORT-SEC-007
- FILES / MODULES: application/**/job/; application/**/reporting/storage/ (nuevo); common/data/**/job/
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: JobType REPORT y publicación atómica recuperable, actor revalidado.
- TESTS: integration reinicio, cancelación y duplicados. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-007 — CSV LONG streaming

- TASK-ID: REPORT-007
- TITLE: CSV LONG streaming
- EPIC: R4
- OWNER: CSV
- DESCRIPTION: Implementar/validar csv long streaming conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-005, REPORT-006
- FILES / MODULES: application/**/reporting/CsvReportRenderer.java; ReportRenderer.java; ReportRenderResult.java
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: cabecera LONG, bytes acotados, CSV sin dependencia browser.
- TESTS: unit escaping e injection; integration 1M filas. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-008 — Spike PDF y decisión definitiva

- TASK-ID: REPORT-008
- TITLE: Spike PDF y decisión definitiva
- EPIC: R5
- OWNER: PDF
- DESCRIPTION: Implementar/validar spike pdf y decisión definitiva conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-002
- FILES / MODULES: prototipo aislado bajo tests/harness/reporting/pdf/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: tabla fidelidad/CPU/RSS/versiones y sandbox valida elección.
- TESTS: performance 1/10/100 páginas; seguridad red. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-009 — Worker PDF y contrato de página

- TASK-ID: REPORT-009
- TITLE: Worker PDF y contrato de página
- EPIC: R5
- OWNER: PDF
- DESCRIPTION: Implementar/validar worker pdf y contrato de página conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-008, REPORT-006, REPORT-004
- FILES / MODULES: msa/report-renderer/ (nuevo); application/**/reporting/pdf/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: A4/A3/A5/Letter/Legal, fuentes y output por sink.
- TESTS: integration paginación, timeout y sandbox. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-010 — Builder CSV y selectors autorizados

- TASK-ID: REPORT-010
- TITLE: Builder CSV y selectors autorizados
- EPIC: R4
- OWNER: FRONTEND
- DESCRIPTION: Implementar/validar builder csv y selectors autorizados conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-007, REPORT-PREVIEW-005, REPORT-SEC-004
- FILES / MODULES: ui-ngx/**/pages/reporting/csv/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: varios dispositivos/keys, periodo/agregación y preview CSV; debounce/cancelación básica y descarte de respuestas obsoletas desde H1, sin esperar al editor PDF.
- TESTS: e2e tres roles y cambio rápido de selección. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-011 — Shell editor y bloques PDF Core

- TASK-ID: REPORT-011
- TITLE: Shell editor y bloques PDF Core
- EPIC: R7
- OWNER: FRONTEND
- DESCRIPTION: Implementar/validar shell editor y bloques pdf core conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-009, REPORT-PREVIEW-004, REPORT-010
- FILES / MODULES: ui-ngx/**/pages/reporting/editor/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: canvas/inspector, heading/rich text/image/pagebreak/header/footer, guardar/duplicar/undo.
- TESTS: unit AST TinyMCE, e2e round-trip y PDF. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-012 — Tablas y estilos

- TASK-ID: REPORT-012
- TITLE: Tablas y estilos
- EPIC: R8
- OWNER: DATA
- DESCRIPTION: Implementar/validar tablas y estilos conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-005, REPORT-009
- FILES / MODULES: application/**/reporting/table/ (nuevo); modelos TABLE
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: timestamps alineados, aliases, formatos/null, filas multipágina.
- TESTS: unit joins/buckets; integration tablas PDF. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-013 — DSL y columnas calculadas

- TASK-ID: REPORT-013
- TITLE: DSL y columnas calculadas
- EPIC: R8
- OWNER: DATA
- DESCRIPTION: Implementar/validar dsl y columnas calculadas conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-012
- FILES / MODULES: application/**/reporting/expression/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: parser tipado, whitelist, DAG y presupuesto; sin eval.
- TESTS: unit ciclos/división cero/null; security fuzz. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-014 — Widgets auditados y adaptador

- TASK-ID: REPORT-014
- TITLE: Widgets auditados y adaptador
- EPIC: R9
- OWNER: WIDGET
- DESCRIPTION: Implementar/validar widgets auditados y adaptador conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-011, REPORT-013
- FILES / MODULES: ui-ngx/**/pages/reporting/widget-render/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: reutiliza descriptor y datos congelados; bloquea scripts no autorizados.
- TESTS: integration SVG/Canvas/no datos/error; security. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-015 — Dashboard snapshots

- TASK-ID: REPORT-015
- TITLE: Dashboard snapshots
- EPIC: R10
- OWNER: WIDGET
- DESCRIPTION: Implementar/validar dashboard snapshots conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-014, REPORT-PREVIEW-009
- FILES / MODULES: ui-ngx/**/pages/reporting/dashboard-render/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: dashboard y datasources autorizados, viewport/readiness explícitos.
- TESTS: e2e lazy chart, dashboard lento y acceso cruzado. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-016 — RuleNode y adaptación scheduler

- TASK-ID: REPORT-016
- TITLE: RuleNode y adaptación scheduler
- EPIC: R11
- OWNER: RULE
- DESCRIPTION: Implementar/validar rulenode y adaptación scheduler conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-006, REPORT-SEC-009, REPORT-007
- FILES / MODULES: rule-engine/**; common/**/reporting/; application/**/scheduler/
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: mismo servicio, aceptación durable, overrides y eventos finalización.
- TESTS: integration duplicados y core separado; regresión scheduler. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-017 — Listado y lifecycle outputs

- TASK-ID: REPORT-017
- TITLE: Listado y lifecycle outputs
- EPIC: R12
- OWNER: FRONTEND
- DESCRIPTION: Implementar/validar listado y lifecycle outputs conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-010, REPORT-SEC-008
- FILES / MODULES: ui-ngx/**/pages/reporting/; core/http/reporting.service.ts
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: estado/periodo/contexto/tamaño, descargar/borrar/regenerar paginados.
- TESTS: e2e scope, expiración y cancelación. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-018 — Theme e i18n integral

- TASK-ID: REPORT-018
- TITLE: Theme e i18n integral
- EPIC: R13
- OWNER: I18N
- DESCRIPTION: Implementar/validar theme e i18n integral conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-011, REPORT-017
- FILES / MODULES: ui-ngx/src/assets/locale/; reporting estilos/templates
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: toolbar usa branding activo y no claves crudas en idiomas distribuidos.
- TESTS: auditoría claves y e2e cambio theme/locale. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-019 — Migrador y lector dual legacy

- TASK-ID: REPORT-019
- TITLE: Migrador y lector dual legacy
- EPIC: R14
- OWNER: BACKEND
- DESCRIPTION: Implementar/validar migrador y lector dual legacy conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-003
- FILES / MODULES: application/**/reporting/migration/ (nuevo); upgrade SQL
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: dry-run, revisión original, legacy HTML/CSV y rollback preservados.
- TESTS: integration version:2, schema desconocido y replay. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-020 — Métricas, cuotas y cleanup

- TASK-ID: REPORT-020
- TITLE: Métricas, cuotas y cleanup
- EPIC: R15
- OWNER: JOBS
- DESCRIPTION: Implementar/validar métricas, cuotas y cleanup conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-006, REPORT-007, REPORT-009
- FILES / MODULES: application/**/reporting/metrics/ (nuevo); configuración
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: cuotas tenant/global, métricas baja cardinalidad y GC idempotente.
- TESTS: performance carga/sink lento; integration huérfanos. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-021 — Aceptación MVP y migración staging

- TASK-ID: REPORT-021
- TITLE: Aceptación MVP y migración staging
- EPIC: R15
- OWNER: QA
- DESCRIPTION: Implementar/validar aceptación mvp y migración staging conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-011, REPORT-012, REPORT-018, REPORT-019, REPORT-020, REPORT-PREVIEW-007, REPORT-PREVIEW-011, REPORT-PREVIEW-012, REPORT-PREVIEW-013, REPORT-SEC-010, REPORT-SEC-011
- FILES / MODULES: tests/harness/reporting/; application/src/test/; msa/black-box-tests/
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: MVP validado tres roles, CSV/PDF/preview y restauración staging.
- TESTS: unit/integration/e2e/security/performance. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-022 — Aceptación Advanced

- TASK-ID: REPORT-022
- TITLE: Aceptación Advanced
- EPIC: R15
- OWNER: QA
- DESCRIPTION: Implementar/validar aceptación advanced conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-021, REPORT-016, REPORT-PREVIEW-008, REPORT-PREVIEW-010, REPORT-PREVIEW-014
- FILES / MODULES: tests/harness/reporting/; documentation/sdd/reporting/
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: 40 criterios globales con evidencia, matrices de widgets soportados.
- TESTS: e2e widgets/snapshot/fórmulas/Rule Chain; soak. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-001 — Modelo de capacidades

- TASK-ID: REPORT-SEC-001
- TITLE: Modelo de capacidades
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar modelo de capacidades conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-001
- FILES / MODULES: 14-security-and-permissions.md
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: matriz tres roles existente y scope por operación sin ampliación administrativa.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-002 — Scope TENANT_ADMIN

- TASK-ID: REPORT-SEC-002
- TITLE: Scope TENANT_ADMIN
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar scope tenant_admin conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-SEC-001
- FILES / MODULES: TenantAdminPermissions.java
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: acceso tenant autorizado y bloqueo entre tenants.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-003 — Scope TENANT_CONFIGURATOR

- TASK-ID: REPORT-SEC-003
- TITLE: Scope TENANT_CONFIGURATOR
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar scope tenant_configurator conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-SEC-001
- FILES / MODULES: UserRolePermissionService.java; TenantAdminPermissions.java
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: creación permitida, sin escrituras customer ni delegación indebida.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-004 — Scope CUSTOMER_ADMIN

- TASK-ID: REPORT-SEC-004
- TITLE: Scope CUSTOMER_ADMIN
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar scope customer_admin conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-SEC-001
- FILES / MODULES: CustomerUserPermissions.java; ReportingController.java
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: autoridad CUSTOMER_USER admitida con capacidad y aislamiento customer.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-005 — Autorización plantillas y referencias

- TASK-ID: REPORT-SEC-005
- TITLE: Autorización plantillas y referencias
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar autorización plantillas y referencias conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-003, REPORT-SEC-002, REPORT-SEC-003, REPORT-SEC-004
- FILES / MODULES: reporting authorization service (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: save/import/duplicate valida JSON profundo y ownership inmutable.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-006 — Autorización preview

- TASK-ID: REPORT-SEC-006
- TITLE: Autorización preview
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar autorización preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-SEC-005, REPORT-PREVIEW-001
- FILES / MODULES: reporting preview authorization (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: definición sin guardar aplica todos los checks y cache por actor.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-007 — Autorización runtime y runAs

- TASK-ID: REPORT-SEC-007
- TITLE: Autorización runtime y runAs
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar autorización runtime y runas conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-SEC-005
- FILES / MODULES: DefaultTbReportingService.java; contexto ejecución (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: runAs ajeno exige concesión; revocación falla cerrado.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-008 — Autorización output y descarga

- TASK-ID: REPORT-SEC-008
- TITLE: Autorización output y descarga
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar autorización output y descarga conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-006
- FILES / MODULES: ReportingController.java; output authorization (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: scope y manifiesto revalidados en descarga/borrado/regeneración.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-009 — Contexto Rule Chain

- TASK-ID: REPORT-SEC-009
- TITLE: Contexto Rule Chain
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar contexto rule chain conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-SEC-007
- FILES / MODULES: contrato común reporting/rule-engine
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: principal configurado autorizado, mensaje no puede imponer actor.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-010 — Pruebas escalada horizontal

- TASK-ID: REPORT-SEC-010
- TITLE: Pruebas escalada horizontal
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar pruebas escalada horizontal conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-002, REPORT-SEC-008
- FILES / MODULES: application/src/test/**/ReportingControllerTest.java
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: todas las operaciones tenant A/B y customer A/B rechazan IDs ajenos.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-SEC-011 — Pruebas escalada vertical

- TASK-ID: REPORT-SEC-011
- TITLE: Pruebas escalada vertical
- EPIC: R1
- OWNER: SECURITY
- DESCRIPTION: Implementar/validar pruebas escalada vertical conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-002, REPORT-SEC-008
- FILES / MODULES: application/src/test/**/security/
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: configurator/customer no adquieren admin ni runAs elevado.
- TESTS: unit capacidades; integration positivos/negativos y regresión. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-001 — Arquitectura preview

- TASK-ID: REPORT-PREVIEW-001
- TITLE: Arquitectura preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar arquitectura preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-004
- FILES / MODULES: contrato preview en common/data y application
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: pipeline común, niveles, snapshot, TTL y cancelación definidos.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-002 — API preview sin guardar

- TASK-ID: REPORT-PREVIEW-002
- TITLE: API preview sin guardar
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar api preview sin guardar conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-001, REPORT-SEC-006, REPORT-006
- FILES / MODULES: ReportingController.java; PreviewService (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: POST/GET/content/DELETE y validate, clientRevision y errores; cancelación cooperativa backend desde H1. PREVIEW-012 consolida cache y flujos avanzados, no retrasa esta garantía.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-003 — Integración DataResolver preview

- TASK-ID: REPORT-PREVIEW-003
- TITLE: Integración DataResolver preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar integración dataresolver preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-002, REPORT-005
- FILES / MODULES: application/**/reporting/preview/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: límites sin alterar semántica de agregación y permisos.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-004 — PDF document/final preview

- TASK-ID: REPORT-PREVIEW-004
- TITLE: PDF document/final preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar pdf document/final preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-003, REPORT-009
- FILES / MODULES: application/**/reporting/preview/pdf/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: mismo PDF renderer con dataset congelado y paginación real.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-005 — CSV preview

- TASK-ID: REPORT-PREVIEW-005
- TITLE: CSV preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar csv preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-003, REPORT-007
- FILES / MODULES: application/**/reporting/preview/csv/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: mismo dialecto y muestra con truncamiento visible.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-006 — Table preview

- TASK-ID: REPORT-PREVIEW-006
- TITLE: Table preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar table preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-004, REPORT-012
- FILES / MODULES: application/**/reporting/preview/table/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: joins/null y estilos equivalentes a tabla final.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-007 — Variable preview

- TASK-ID: REPORT-PREVIEW-007
- TITLE: Variable preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar variable preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-003
- FILES / MODULES: application/**/reporting/preview/variables/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: latest/first/last/avg/min/max/instante y atributos autorizados.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-008 — Validación y preview fórmulas

- TASK-ID: REPORT-PREVIEW-008
- TITLE: Validación y preview fórmulas
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar validación y preview fórmulas conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-006, REPORT-013
- FILES / MODULES: application/**/reporting/preview/formula/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: AST común y diagnostics por posición, cero/null/ciclo.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-009 — Widget preview

- TASK-ID: REPORT-PREVIEW-009
- TITLE: Widget preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar widget preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-014
- FILES / MODULES: ui-ngx/**/pages/reporting/widget-render/
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: renderer común, datasource/periodo y widgets auditados.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-010 — Dashboard snapshot preview

- TASK-ID: REPORT-PREVIEW-010
- TITLE: Dashboard snapshot preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar dashboard snapshot preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-015
- FILES / MODULES: ui-ngx/**/pages/reporting/dashboard-render/
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: snapshot común y sin datos ajenos; timeout explícito.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-011 — Modo preview frontend

- TASK-ID: REPORT-PREVIEW-011
- TITLE: Modo preview frontend
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar modo preview frontend conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-011, REPORT-PREVIEW-006
- FILES / MODULES: ui-ngx/**/pages/reporting/preview/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: navegar páginas PDF/filas CSV, diagnostics y modo diseño.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-012 — Cache debounce cancelación

- TASK-ID: REPORT-PREVIEW-012
- TITLE: Cache debounce cancelación
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar cache debounce cancelación conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-011
- FILES / MODULES: ui-ngx/**/pages/reporting/preview/; PreviewService
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: descartar respuestas antiguas; cancelación backend y ACL cache.
- TESTS: unit contrato; integration paridad y e2e del bloque. No ejecutados durante este diseño.
- RISK: MEDIUM
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-013 — Tests seguridad preview

- TASK-ID: REPORT-PREVIEW-013
- TITLE: Tests seguridad preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar tests seguridad preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-012, REPORT-SEC-006
- FILES / MODULES: application/src/test/**/reporting/preview/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: revocación con cache caliente y preview sin guardar aislados.
- TESTS: security cross-tenant/customer, cache, IDs manipulados. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## REPORT-PREVIEW-014 — Tests performance preview

- TASK-ID: REPORT-PREVIEW-014
- TITLE: Tests performance preview
- EPIC: R6
- OWNER: PREVIEW
- DESCRIPTION: Implementar/validar tests performance preview conforme al SDD; preservar contratos legacy aplicables.
- DEPENDENCIES: REPORT-PREVIEW-010, REPORT-PREVIEW-012, REPORT-020
- FILES / MODULES: tests/harness/reporting/preview/ (nuevo)
- INPUTS: SDD 00–17, código existente del dominio y entregables de las dependencias anteriores.
- OUTPUTS: cambio revisable, fixtures/evidencia y documentación de contrato actualizada.
- ACCEPTANCE CRITERIA: límites interactivos, cancelación rápida y RSS estable en carga.
- TESTS: performance concurrencia/cancelación y comparación final. No ejecutados durante este diseño.
- RISK: HIGH
- PARALLELIZABLE: YES, solo con tareas listas y ownership disjunto.

## Grafo de todas las tareas

```mermaid
graph TD
  REPORT-001["REPORT-001: Discovery y contratos aprobados"]
  REPORT-002["REPORT-002: Schema y DTOs versionados"]
  REPORT-003["REPORT-003: Persistencia, revisiones y ownership"]
  REPORT-004["REPORT-004: Compiler y precedencia temporal"]
  REPORT-005["REPORT-005: Provider timeseries y atributos"]
  REPORT-006["REPORT-006: Jobs, contexto y output streaming"]
  REPORT-007["REPORT-007: CSV LONG streaming"]
  REPORT-008["REPORT-008: Spike PDF y decisión definitiva"]
  REPORT-009["REPORT-009: Worker PDF y contrato de página"]
  REPORT-010["REPORT-010: Builder CSV y selectors autorizados"]
  REPORT-011["REPORT-011: Shell editor y bloques PDF Core"]
  REPORT-012["REPORT-012: Tablas y estilos"]
  REPORT-013["REPORT-013: DSL y columnas calculadas"]
  REPORT-014["REPORT-014: Widgets auditados y adaptador"]
  REPORT-015["REPORT-015: Dashboard snapshots"]
  REPORT-016["REPORT-016: RuleNode y adaptación scheduler"]
  REPORT-017["REPORT-017: Listado y lifecycle outputs"]
  REPORT-018["REPORT-018: Theme e i18n integral"]
  REPORT-019["REPORT-019: Migrador y lector dual legacy"]
  REPORT-020["REPORT-020: Métricas, cuotas y cleanup"]
  REPORT-021["REPORT-021: Aceptación MVP y migración staging"]
  REPORT-022["REPORT-022: Aceptación Advanced"]
  REPORT-SEC-001["REPORT-SEC-001: Modelo de capacidades"]
  REPORT-SEC-002["REPORT-SEC-002: Scope TENANT_ADMIN"]
  REPORT-SEC-003["REPORT-SEC-003: Scope TENANT_CONFIGURATOR"]
  REPORT-SEC-004["REPORT-SEC-004: Scope CUSTOMER_ADMIN"]
  REPORT-SEC-005["REPORT-SEC-005: Autorización plantillas y referencias"]
  REPORT-SEC-006["REPORT-SEC-006: Autorización preview"]
  REPORT-SEC-007["REPORT-SEC-007: Autorización runtime y runAs"]
  REPORT-SEC-008["REPORT-SEC-008: Autorización output y descarga"]
  REPORT-SEC-009["REPORT-SEC-009: Contexto Rule Chain"]
  REPORT-SEC-010["REPORT-SEC-010: Pruebas escalada horizontal"]
  REPORT-SEC-011["REPORT-SEC-011: Pruebas escalada vertical"]
  REPORT-PREVIEW-001["REPORT-PREVIEW-001: Arquitectura preview"]
  REPORT-PREVIEW-002["REPORT-PREVIEW-002: API preview sin guardar"]
  REPORT-PREVIEW-003["REPORT-PREVIEW-003: Integración DataResolver preview"]
  REPORT-PREVIEW-004["REPORT-PREVIEW-004: PDF document/final preview"]
  REPORT-PREVIEW-005["REPORT-PREVIEW-005: CSV preview"]
  REPORT-PREVIEW-006["REPORT-PREVIEW-006: Table preview"]
  REPORT-PREVIEW-007["REPORT-PREVIEW-007: Variable preview"]
  REPORT-PREVIEW-008["REPORT-PREVIEW-008: Validación y preview fórmulas"]
  REPORT-PREVIEW-009["REPORT-PREVIEW-009: Widget preview"]
  REPORT-PREVIEW-010["REPORT-PREVIEW-010: Dashboard snapshot preview"]
  REPORT-PREVIEW-011["REPORT-PREVIEW-011: Modo preview frontend"]
  REPORT-PREVIEW-012["REPORT-PREVIEW-012: Cache debounce cancelación"]
  REPORT-PREVIEW-013["REPORT-PREVIEW-013: Tests seguridad preview"]
  REPORT-PREVIEW-014["REPORT-PREVIEW-014: Tests performance preview"]
  REPORT-001 --> REPORT-002
  REPORT-002 --> REPORT-003
  REPORT-SEC-001 --> REPORT-003
  REPORT-002 --> REPORT-004
  REPORT-004 --> REPORT-005
  REPORT-SEC-005 --> REPORT-005
  REPORT-003 --> REPORT-006
  REPORT-SEC-007 --> REPORT-006
  REPORT-005 --> REPORT-007
  REPORT-006 --> REPORT-007
  REPORT-002 --> REPORT-008
  REPORT-008 --> REPORT-009
  REPORT-006 --> REPORT-009
  REPORT-004 --> REPORT-009
  REPORT-007 --> REPORT-010
  REPORT-PREVIEW-005 --> REPORT-010
  REPORT-SEC-004 --> REPORT-010
  REPORT-009 --> REPORT-011
  REPORT-PREVIEW-004 --> REPORT-011
  REPORT-010 --> REPORT-011
  REPORT-005 --> REPORT-012
  REPORT-009 --> REPORT-012
  REPORT-012 --> REPORT-013
  REPORT-011 --> REPORT-014
  REPORT-013 --> REPORT-014
  REPORT-014 --> REPORT-015
  REPORT-PREVIEW-009 --> REPORT-015
  REPORT-006 --> REPORT-016
  REPORT-SEC-009 --> REPORT-016
  REPORT-007 --> REPORT-016
  REPORT-010 --> REPORT-017
  REPORT-SEC-008 --> REPORT-017
  REPORT-011 --> REPORT-018
  REPORT-017 --> REPORT-018
  REPORT-003 --> REPORT-019
  REPORT-006 --> REPORT-020
  REPORT-007 --> REPORT-020
  REPORT-009 --> REPORT-020
  REPORT-011 --> REPORT-021
  REPORT-012 --> REPORT-021
  REPORT-018 --> REPORT-021
  REPORT-019 --> REPORT-021
  REPORT-020 --> REPORT-021
  REPORT-PREVIEW-007 --> REPORT-021
  REPORT-PREVIEW-011 --> REPORT-021
  REPORT-PREVIEW-012 --> REPORT-021
  REPORT-PREVIEW-013 --> REPORT-021
  REPORT-SEC-010 --> REPORT-021
  REPORT-SEC-011 --> REPORT-021
  REPORT-021 --> REPORT-022
  REPORT-016 --> REPORT-022
  REPORT-PREVIEW-008 --> REPORT-022
  REPORT-PREVIEW-010 --> REPORT-022
  REPORT-PREVIEW-014 --> REPORT-022
  REPORT-001 --> REPORT-SEC-001
  REPORT-SEC-001 --> REPORT-SEC-002
  REPORT-SEC-001 --> REPORT-SEC-003
  REPORT-SEC-001 --> REPORT-SEC-004
  REPORT-003 --> REPORT-SEC-005
  REPORT-SEC-002 --> REPORT-SEC-005
  REPORT-SEC-003 --> REPORT-SEC-005
  REPORT-SEC-004 --> REPORT-SEC-005
  REPORT-SEC-005 --> REPORT-SEC-006
  REPORT-PREVIEW-001 --> REPORT-SEC-006
  REPORT-SEC-005 --> REPORT-SEC-007
  REPORT-006 --> REPORT-SEC-008
  REPORT-SEC-007 --> REPORT-SEC-009
  REPORT-PREVIEW-002 --> REPORT-SEC-010
  REPORT-SEC-008 --> REPORT-SEC-010
  REPORT-PREVIEW-002 --> REPORT-SEC-011
  REPORT-SEC-008 --> REPORT-SEC-011
  REPORT-004 --> REPORT-PREVIEW-001
  REPORT-PREVIEW-001 --> REPORT-PREVIEW-002
  REPORT-SEC-006 --> REPORT-PREVIEW-002
  REPORT-006 --> REPORT-PREVIEW-002
  REPORT-PREVIEW-002 --> REPORT-PREVIEW-003
  REPORT-005 --> REPORT-PREVIEW-003
  REPORT-PREVIEW-003 --> REPORT-PREVIEW-004
  REPORT-009 --> REPORT-PREVIEW-004
  REPORT-PREVIEW-003 --> REPORT-PREVIEW-005
  REPORT-007 --> REPORT-PREVIEW-005
  REPORT-PREVIEW-004 --> REPORT-PREVIEW-006
  REPORT-012 --> REPORT-PREVIEW-006
  REPORT-PREVIEW-003 --> REPORT-PREVIEW-007
  REPORT-PREVIEW-006 --> REPORT-PREVIEW-008
  REPORT-013 --> REPORT-PREVIEW-008
  REPORT-014 --> REPORT-PREVIEW-009
  REPORT-015 --> REPORT-PREVIEW-010
  REPORT-011 --> REPORT-PREVIEW-011
  REPORT-PREVIEW-006 --> REPORT-PREVIEW-011
  REPORT-PREVIEW-011 --> REPORT-PREVIEW-012
  REPORT-PREVIEW-012 --> REPORT-PREVIEW-013
  REPORT-SEC-006 --> REPORT-PREVIEW-013
  REPORT-PREVIEW-010 --> REPORT-PREVIEW-014
  REPORT-PREVIEW-012 --> REPORT-PREVIEW-014
  REPORT-020 --> REPORT-PREVIEW-014
```

## Waves topológicas

Estas waves respetan todas las dependencias; dentro de una wave aplicar el límite de agentes y el bloqueo de archivos compartidos. Se pueden iniciar ramas listas sin esperar tareas no relacionadas de la wave anterior.

| Wave | Tareas listas tras las anteriores |
| --- | --- |
| 1 | REPORT-001 |
| 2 | REPORT-002, REPORT-SEC-001 |
| 3 | REPORT-003, REPORT-004, REPORT-008, REPORT-SEC-002, REPORT-SEC-003, REPORT-SEC-004 |
| 4 | REPORT-019, REPORT-SEC-005, REPORT-PREVIEW-001 |
| 5 | REPORT-005, REPORT-SEC-006, REPORT-SEC-007 |
| 6 | REPORT-006, REPORT-SEC-009 |
| 7 | REPORT-007, REPORT-009, REPORT-SEC-008, REPORT-PREVIEW-002 |
| 8 | REPORT-012, REPORT-016, REPORT-020, REPORT-SEC-010, REPORT-SEC-011, REPORT-PREVIEW-003 |
| 9 | REPORT-013, REPORT-PREVIEW-004, REPORT-PREVIEW-005, REPORT-PREVIEW-007 |
| 10 | REPORT-010, REPORT-PREVIEW-006 |
| 11 | REPORT-011, REPORT-017, REPORT-PREVIEW-008 |
| 12 | REPORT-014, REPORT-018, REPORT-PREVIEW-011 |
| 13 | REPORT-PREVIEW-009, REPORT-PREVIEW-012 |
| 14 | REPORT-015, REPORT-PREVIEW-013 |
| 15 | REPORT-021, REPORT-PREVIEW-010 |
| 16 | REPORT-PREVIEW-014 |
| 17 | REPORT-022 |

## Ruta crítica estructural

Sin estimaciones de esfuerzo no hay ruta crítica temporal confirmada. Una cadena máxima de 17 tareas es: REPORT-001 → REPORT-002 → REPORT-003 → REPORT-SEC-005 → REPORT-SEC-007 → REPORT-006 → REPORT-PREVIEW-002 → REPORT-PREVIEW-003 → REPORT-PREVIEW-005 → REPORT-010 → REPORT-011 → REPORT-014 → REPORT-PREVIEW-009 → REPORT-015 → REPORT-PREVIEW-010 → REPORT-PREVIEW-014 → REPORT-022. Es orientativa para desbloqueos, no un calendario. La investigación PDF puede comenzar tras schema en paralelo a permisos/provider. Estimar duración y capacidad al aprobar cada hito.
