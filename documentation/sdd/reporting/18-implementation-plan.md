# Plan de implementación

Ampliación solicitada el 2026-09-23: [plan de paridad con los 35 componentes PDF y 4 CSV de la referencia](21-reference-parity-plan.md). Ese documento concreta las opciones, fases PAR-00–24 y aceptación completa; el estado histórico de aprobación de este documento se conserva debajo como registro del SDD inicial.

Estado: pendiente aprobación del SDD y Task Plan. No implementar hasta presentar y aprobar ambos, conforme al encargo. Se conserva el runtime actual durante esta fase.

## Épicas y hitos

| Épica | Alcance | Hito |
| --- | --- | --- |
| R0 | Discovery, contratos y aprobación | H0 |
| R1 | Capacidades, scope y pruebas de seguridad | transversal desde H1 |
| R2 | Definición, revisiones, persistencia | H1 |
| R3 | Periodos, compiler, provider y agregación | H1 |
| R4 | CSV LONG y builder | H1 |
| R5 | Spike y renderer PDF | H2 |
| R6 | Preview común por capacidades | H1–H5 |
| R7 | Editor PDF Core | H2 |
| R8 | Tablas básicas, después fórmulas/estilos avanzados | H2–H3 |
| R9 | Widgets auditados | H4 |
| R10 | Dashboard snapshot | H5 |
| R11 | Rule Chain y scheduler | H3–H6 |
| R12 | Jobs/storage/outputs | H1, no posponer |
| R13 | Theme/i18n/UX | H1–H2 y regresión posterior |
| R14 | Migración y rollback | diseño H1, gate H2 |
| R15 | Rendimiento, métricas y hardening | transversal, gates H2/H6 |

H0 termina con aprobación registrada. H1 entrega Core de permisos/modelo/datos/jobs/CSV y preview de datos/CSV; spike PDF se ejecuta en paralelo cuando schema está definido. H2 añade PDF Core, tablas básicas, imágenes/recursos, rich text, header/footer, preview final, editor y gate MVP. H3 añade fórmulas/estilos y su preview; automatización puede avanzar independientemente tras jobs/seguridad. H4 integra widgets soportados y preview. H5 incorpora snapshots. H6 cierra automatización pendiente, pruebas Advanced y capacidad operativa.

Se adelanta jobs/storage frente al orden orientativo del encargo porque CSV grande y preview cancelable necesitan lifecycle acotado desde Core. Se adelanta migración aditiva antes de habilitar editor porque legacy ya tiene version:2 y outputs HTML que deben conservarse.

## Paralelismo y coordinación

El detalle de 47 tareas, 17 waves topológicas y todas las aristas está en [19](19-agent-task-plan.md). Las waves expresan dependencias, no semanas. Con cuatro slots totales se mantienen como máximo tres implementadores junto al orquestador. Dividir waves amplias por ownership y bloquear los archivos comunes: DTOs, ReportingController, registry renderer, permisos y routing.

Cada handoff incluye contrato validado, fixtures, archivos y resultados. El orquestador integra y actualiza expediente/histórico antes de lanzar consumidores. QA puede preparar fixtures en paralelo pero su aceptación espera los productores. Roles reales para toda la planificación: TENANT_ADMIN, TENANT_CONFIGURATOR y CUSTOMER_ADMIN.

## Gates y riesgos

Antes de H1: aprobar ownership/capabilities/API y contrato schema. Antes de H2: spike PDF medido y licencia/versión de editor y fuentes verificadas; inventario legacy en staging y backup restaurable. Antes de H4/H5: catálogo de widgets auditados y protocolo de readiness. Antes de producción: métricas/capacidad, retención/cuotas y despliegue store según topología.

No se fija una fecha sin estimar tareas sobre capacidad disponible. El camino más largo por dependencias es estructural y no demuestra duración real; registrado en 19. Los cambios de alcance se reflejan en SDD y grafo, especialmente si el spike cambia renderer o editor.
