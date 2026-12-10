# Plan 014 — Documentación Edge y arneses multiagente

## Archivos y responsabilidades

- `documentation/debug/nodeforia/edge-prompts/01-prompt-maestro-edge.md` … `06-tests-aceptacion-edge.md` — base operativa Edge. Cubre: RF-2.
- `documentation/debug/nodeforia/edge-prompts/EDGE_HANDOFF_ES.md` y `README.md` — handoff e índice de prompts. Cubre: RF-2.
- `documentation/debug/nodeforia/RESUMEN_ACTUALIZACION_EDGE_ES.md` — consolidado de tareas Edge realizadas/parciales/riesgos/recomendaciones. Cubre: RF-1.
- `documentation/debug/nodeforia/README.md` — enlace al resumen desde el índice documental. Cubre: RF-1.
- `documentation/debug/nodeforia/ARNESES_VALIDACION_ES.md` — ingeniería de arneses: principios, estructura, memoria y retoma. Cubre: RF-3.
- `scripts/nodeforia/harness/agent-workflow.yml` — contrato operativo multiagente (planificador/subagentes/ownership). Cubre: RF-3, RF-4.
- `scripts/nodeforia/harness/harness-matrix.yml` — matriz de suites con alcance, riesgo y prerequisitos. Cubre: RF-3.
- `scripts/nodeforia/harness/run-harness.sh` y `new-agent-task.sh` — runner común (listar/simular/ejecutar) y alta de expedientes. Cubre: RF-3.
- `documentation/debug/nodeforia/AUDITORIA_UI_UX_ES.md` — auditoría y mejoras acotadas de UI. Cubre: RF-4.
- `documentation/debug/nodeforia/HISTORICO_CAMBIOS_PROYECTO_ES.md` y `tareas-agentes/2026-07-19-documentacion-edge-realizada/README.md` — histórico y expediente. Cubre: RF-1, RF-4.

## Funciones puras

- `run-harness.sh --dry-run --all-light` → lista de suites aplicables sin ejecutarlas (salida determinista según la matriz).

## Algoritmo (pseudocódigo)

1. Crear expediente y memoria inicial de la tarea documental.
2. Delegar exploración de solo lectura (histórico Edge; prompts y docs Edge).
3. Integrar hallazgos sin inventar tareas no documentadas; marcar inferencias.
4. Redactar resumen consolidado, enlazar índice y registrar histórico.
5. Validar ligero: sintaxis Bash, dry-run del arnes, `license:check`, `git diff --check`.
6. Cerrar expediente con riesgos y pendientes.

## Interfaz

Documentación navegable desde `documentation/debug/nodeforia/README.md`; CLI del arnes con `--dry-run` y matriz declarativa; expedientes por tarea con ownership y validaciones tabuladas.

## Decisiones técnicas

- **Exploradores de solo lectura**: cruzar histórico/documentos en paralelo sin riesgo de escritura. *Alternativa descartada:* revisión secuencial del planificador, más lenta y sin contraste.
- **Restricción «sin código funcional» explícita en alcance**: la tarea es documental. *Alternativa descartada:* mezclar arreglos menores de código, que invalidaría las validaciones ligeras.
- **Marcar inferencias de impacto indirecto**: evita inflar el estado real de Edge. *Alternativa descartada:* contar estabilizaciones de entorno como cambios directos de Edge.

## Estrategia de tests

- Sin tests de código (tarea documental). Validaciones: `bash -n` en scripts del arnes, `run-harness.sh --dry-run --all-light`, `mvn -DskipTests license:check` (59 módulos), `git diff --check`. Cubre: RF-3, RF-4.

## Cobertura de RF

| Parte del plan | RF que cubre |
|---|---|
| `edge-prompts/` 01–06 + handoff | RF-2 |
| Resumen consolidado + índice + histórico | RF-1 |
| `ARNESES_VALIDACION_ES.md` + `scripts/nodeforia/harness/` | RF-3 |
| Expediente con restricciones y auditoría UI acotada | RF-4 |
