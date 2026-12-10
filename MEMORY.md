# Memoria de nodeforia-edge

- SDD se incorporó en la raíz del repositorio existente. La aplicación conserva su estructura Maven y Angular.
- `specs/000-ejemplo/` ilustra cómo documentar y validar un requisito; no representa una funcionalidad entregada.
- Importadas las specs 001–017 del servidor (`0d2340f54`). Está activa 001, T1: reactor de `common/edge-api` en verde y paquete de control upstream `v4.3.1.9` verificado por SHA-256. Es la primera prueba del fork: T1 completada con dump sintético restaurado en PostgreSQL aislado. Ruta, hash y comparación en `specs/001-base-fork-rebranding/tasks.md`.
- [Índice de paridad](docs/paridad-nodeforia.md): planes y tareas locales abiertos, originales del servidor conservados como referencia. El primer paso recomendado es contrastar el handoff de 014 y el arranque 001/003 con ambos checkouts.
- Para retomar: leer `AGENTS.md` y `docs/constitution.md`. Consultar `TEST_FAST.md` al preparar pruebas de integración.
