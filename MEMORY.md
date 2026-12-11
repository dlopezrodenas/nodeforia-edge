# Memoria de nodeforia-edge

- SDD se incorporó en la raíz del repositorio existente. La aplicación conserva su estructura Maven y Angular.
- `specs/000-ejemplo/` ilustra cómo documentar y validar un requisito; no representa una funcionalidad entregada.
- Importadas las specs 001–017 del servidor (`0d2340f54`). Línea base 001 T1: reactor de `common/edge-api` en verde, paquete de control upstream `v4.3.1.9` verificado por SHA-256 y dump sintético restaurado en PostgreSQL aislado. Ruta, hash y comparación en `specs/001-base-fork-rebranding/tasks.md`.
- [Índice de paridad](docs/paridad-nodeforia.md): planes y tareas locales abiertos, originales del servidor conservados como referencia. El primer paso recomendado es contrastar el handoff de 014 y el arranque 001/003 con ambos checkouts.
- 001 T1–T4: línea base (edge-api 12/12), documentación sin la marca retirada, licencias idempotentes y renombrado a `tech.nodeforia` (4.732 clases, 0 paquetes antiguos). Puerta `common/edge-api,dao,rest-client` en verde (dao 938, 7 omitidas).
- 001 T5 completada: nombres anteriores de nodos de regla compatibles, scripts de instalación verificados y grupos Edge (54 ejecutadas, 95 omitidas) y service (1.816 ejecutadas, 3 omitidas) en verde. Evidencia en `specs/001-base-fork-rebranding/tasks.md`. Primera tarea pendiente: T6.
- Para retomar: leer `AGENTS.md` y `docs/constitution.md`. Consultar `TEST_FAST.md` al preparar pruebas de integración.
