# Plan 008 — Reporting SDD v2 (backend)

## Archivos y responsabilidades
- `common/data/src/main/java/tech/nodeforia/server/common/data/reporting/ReportDefinition.java` — schema v2 (format, settings, period, dataSources, variables, blocks, header, footer). Cubre: RF-1.
- `application/src/main/java/tech/nodeforia/server/service/reporting/ReportJobService.java` — jobs durables, estados y reintentos. Cubre: RF-2, RF-10.
- `application/src/main/java/tech/nodeforia/server/service/reporting/ReportOutputStore.java` — escritura atómica de artefactos + hash SHA-256. Cubre: RF-3.
- `application/src/main/java/tech/nodeforia/server/service/reporting/CsvReportRenderer.java` — CSV LONG en streaming con Commons CSV. Cubre: RF-4.
- `application/src/main/java/tech/nodeforia/server/service/reporting/ReportPreviewService.java` — preview sin guardar, TTL 10 min / 10 MiB, aislamiento por tenant/customer/usuario. Cubre: RF-5.
- `application/src/main/java/tech/nodeforia/server/service/reporting/PdfWorkerClient.java` — invocación del worker PDF aislado (Playwright/Chromium). Cubre: RF-8.
- `application/src/main/java/tech/nodeforia/server/service/security/permission/` (capabilities REPORT_*) — control de acceso. Cubre: RF-6.
- `application/src/main/java/tech/nodeforia/server/service/reporting/legacy/LegacyReportMigrationService.java` — migración v1→v2. Cubre: RF-7.
- `rule-engine/rule-engine-components/src/main/java/tech/nodeforia/rule/engine/report/TbGenerateReportNode.java` — nodo de reglas con automationKey idempotente. Cubre: RF-9.
- `application/src/main/java/tech/nodeforia/server/service/scheduler/` (GENERATE_REPORT) — disparo programado idempotente. Cubre: RF-9.

## Funciones puras
- `resolvePeriod(period, ahora)` → ventana temporal [desde, hasta) del informe ("ahora" siempre como parámetro).
- `sha256Hex(bytes)` → hash del artefacto.
- `migrateV1toV2(jsonLegacy)` → ReportDefinition v2 equivalente.

## Algoritmo (pseudocódigo)
1. Solicitud (API, scheduler o regla) → si automationKey ya existe, devolver job existente (idempotencia).
2. Crear job durable; resolver periodo y dataSources; verificar capability REPORT_*.
3. CSV: streaming fila a fila; PDF: enviar HTML renderizado al worker aislado.
4. Escritura atómica del artefacto (tmp + rename) con su SHA-256; job a DONE o ERROR con causa.
5. Preview: mismo pipeline en almacén temporal con TTL 10 min y límite 10 MiB por usuario.

## Interfaz
- API REST: CRUD de definiciones v2, `POST /api/reporting/preview` (sin guardar), descarga de artefactos y consulta de jobs.

## Decisiones técnicas
- **Worker PDF aislado con Playwright/Chromium**: seguridad y estabilidad del proceso principal. *Alternativa descartada:* renderizar en proceso — riesgo de fuga de memoria y de ejecución de contenido.
- **CSV en streaming desacoplado de Chromium**: cumple la regla de no acoplar y no cargar RAM. *Alternativa descartada:* CSV desde el DOM del navegador — acoplamiento y límite de memoria.
- **automationKey idempotente**: evita duplicados entre scheduler y reglas. *Alternativa descartada:* deduplicación por ventana temporal — frágil.
- **Escritura atómica tmp+rename**: ningún consumidor ve artefactos a medias. *Alternativa descartada:* escritura directa — artefactos parciales visibles.

## Estrategia de tests
- `mvn test -pl application -Dtest='ReportJobServiceTest,ReportPreviewServiceTest,CsvReportRendererTest,LegacyReportMigrationServiceTest'` — jobs, preview, streaming y migración. Cubre: RF-2..RF-7, RF-10.
- `mvn test -pl application -Dtest='ReportSecurityTest'` — capabilities REPORT_*. Cubre: RF-6.
- `mvn test -pl rule-engine -Dtest='TbGenerateReportNodeTest'` — idempotencia del nodo. Cubre: RF-9.

## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| ReportDefinition v2 | RF-1 |
| ReportJobService | RF-2, RF-10 |
| ReportOutputStore | RF-3 |
| CsvReportRenderer | RF-4 |
| ReportPreviewService | RF-5 |
| Capabilities REPORT_* | RF-6 |
| LegacyReportMigrationService | RF-7 |
| PdfWorkerClient | RF-8 |
| Scheduler + TbGenerateReportNode | RF-9 |
