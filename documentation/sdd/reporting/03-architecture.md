# Arquitectura propuesta

## Componentes y límites

La fachada `TbReportingService` se extiende. `ReportCompiler` valida schema, normaliza unidades y periodos, verifica referencias y produce un `CompiledReportPlan` inmutable. `ReportAuthorizationService` recibe un contexto construido en servidor; `ReportDataProvider` adapta EntityQueryService/TimeseriesService/atributos. `ReportRenderer` deja de exigir un `byte[]` completo para usar un output sink acotado. Estos nombres nuevos son contratos propuestos, no APIs existentes.

`common/data`: DTOs y definición. `dao`: persistencia de plantilla/revisión/output y filtros de ownership. `application`: orquestación, autorización, provider, adaptadores render/storage y JobProcessor. `common/message` o módulo común correspondiente: contrato automatización sin dependencia inversa hacia application. `ui-ngx`: editor y cliente de preview. Worker Chromium: proceso/contenedor aislado con protocolo interno, sin acceso directo a DB ni credenciales del usuario.

```mermaid
flowchart TD
  UI[Frontend Reporting] --> API[Reporting API]
  API --> Engine[Report Engine / Compiler]
  Engine --> Auth[AuthorizationContext + referencias]
  Auth --> Data[ReportDataProvider]
  Data --> Existing[EntityQuery / Timeseries / Attributes]
  Data --> Render[Renderer registry]
  Render --> CSV[CSV streaming]
  Render --> PDF[Worker PDF aislado]
  CSV --> Store[ReportOutputStore]
  PDF --> Store
```

## Ejecución

```mermaid
sequenceDiagram
  actor User
  User->>API: Generate(templateId, revision, overrides)
  API->>Compiler: Validar y autorizar
  Compiler-->>API: plan + contexto + hash
  API->>JobManager: submitJob(REPORT)
  API-->>User: 202 jobId
  JobManager->>Worker: ejecución con lease
  Worker->>Authorization: recargar actor y revalidar referencias
  Worker->>DataResolver: consultas por lotes
  DataResolver->>Renderer: filas/modelo acotado
  Renderer->>Storage: output temporal
  Storage-->>Worker: commit atómico del artefacto
  Worker->>JobManager: COMPLETED + outputId
```

Los endpoints legacy mantienen su contrato; los nuevos jobs asíncronos no convierten silenciosamente una respuesta síncrona en otra forma. Ver 06. `GeneratedReportStatus.SUCCESS` legacy se adapta al estado público COMPLETED; no se renombra retrospectivamente sin migración.

## Contratos internos

- Compile(definition, executionOptions, actorContext) → plan con periodo resuelto una vez, referencias, límites efectivos, revisiones y advertencias.
- Resolve(plan, cancellation, consumer) → lotes tipados con backpressure. El consumer no conserva todos los lotes.
- Render(plan, dataset, outputSink, cancellation) → MIME, tamaño, checksum y warnings; CSV independiente de browser.
- Preview y generate difieren en políticas/lifecycle, no en interpretación de bloques, fórmulas ni estilo.
- OutputStore.begin/commit/abort/open/delete: recurso interno opaco, nunca path proporcionado por cliente.

## Decisiones de reutilización

EXTEND: fachada Reporting, registry de renderers, DTOs, DAOs, permisos, jobs existentes. REUSE: consulta autorizada, telemetry, recursos, theme, TinyMCE, widget descriptors. REPLACE mediante adaptador legacy: pipeline en memoria y editor único orientado a secciones. NEW: compiler versionado, adapters de streaming, worker PDF, contexto de ejecución y preview temporal. Inventario detallado en 01.

No abrir transacción de base de datos durante consultas/render largo. Guardar job, actualizar estado y publicar output con transacciones cortas. Persistir revisión y hash de definición para retries; una edición posterior no cambia una ejecución ya encolada. La revocación de permisos sí bloquea la ejecución pendiente.
