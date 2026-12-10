# Spec 014 — Documentación Edge y arneses multiagente

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Contrastar el handoff histórico con esta rama; distinguir suites disponibles, suites de servidor y pruebas que faltan.

**Aceptación adicional en Edge.** Comprobar rutas y prerrequisitos desde la raíz Edge; cada suite debe indicar qué demuestra, cómo se lanza y dónde queda su evidencia.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

Estado histórico en NodeForIA: implementada (2026-07-19, entradas 107–108 del histórico). Reconstruida a posteriori.

## Contexto y objetivo

La actualización del proyecto Edge estaba dispersa entre el histórico, los prompts operativos y decisiones sueltas; además, el trabajo multiagente necesitaba una capa operativa estable (ownership, memoria, expedientes y suites de validación). Esta feature consolida la documentación Edge (prompts 01–06), define la ingeniería de arneses de validación multiagente (`ARNESES_VALIDACION_ES.md` + `scripts/nodeforia/harness/`) y acota auditorías/mejoras de UI, sin tocar código funcional.

## Usuarios / actores

- Agente planificador: coordina tareas, integra hallazgos y mantiene memoria/histórico.
- Subagentes explorer/implementadores: ejecutan exploraciones de solo lectura o cambios acotados.
- Equipo humano: consulta el estado real de Edge y las guías operativas.

## Historias de usuario

- H1: Como planificador quiero una base operativa de prompts Edge (01–06) para abrir tareas sin reinterpretar decisiones.
- H2: Como planificador quiero un resumen consolidado de tareas Edge (realizadas, parciales, pendientes y riesgos) para priorizar el portado.
- H3: Como planificador quiero arneses declarativos de validación para lanzar suites ligeras/pesadas de forma reproducible.
- H4: Como equipo quiero una auditoría UI con mejoras acotadas para elevar la calidad sin rediseños abiertos.

## Requisitos funcionales (criterios de aceptación en EARS)

- RF-1: CUANDO se consulte el estado Edge, EL SISTEMA documental ofrece un resumen consolidado (`RESUMEN_ACTUALIZACION_EDGE_ES.md`) enlazado desde el índice y el histórico.
- RF-2: CUANDO se inicie una tarea Edge, EL SISTEMA dispone de los prompts 01–06 en `edge-prompts/` como base operativa estable (maestro, branding, backend/sync, frontend, permisos/scope, tests/aceptación).
- RF-3: CUANDO se ejecute el arnes, EL SISTEMA lista y simula suites (`run-harness.sh --dry-run --all-light`) y valida sintaxis de los scripts sin lanzar suites pesadas.
- RF-4: SI una tarea es documental, ENTONCES EL SISTEMA prohíbe modificar código funcional y registra inferencias de impacto indirecto explícitamente.
- RF-5: CUANDO se abre y guarda un SVG existente, EL SISTEMA conserva sin cambios el prefijo y la URI de namespace declarados en el documento.

## Requisitos no funcionales

- Documentación en castellano; cabeceras de licencia preservadas; `license:check` en verde.
- Validaciones ligeras por defecto; suites pesadas (Docker/Testcontainers/black-box) solo justificadas.
- Toda tarea no trivial deja expediente en `tareas-agentes/` y entrada en el histórico.

## Casos límite

- Entradas del histórico con «resultado esperado» sin validación verde explícita: se marcan como riesgo, no como hecho.
- Inferencias de impacto indirecto (p. ej. black-box que estabiliza el entorno Edge): se etiquetan como tales.
- Desalineación servidor/Edge, exposición fuera de scope y branding parcial: pendientes registrados, no inventados como cerrados.

## Fuera de alcance

- Portado real al repositorio Edge externo (tarea separada con comparación servidor actual vs Edge actual).
- Modificación de código funcional, builds completos, frontend productivo o black-box.
- Borrado o traslado de documentación existente.

## Criterios de finalización

- Resumen Edge consolidado y enlazado; prompts 01–06 verificados; arneses con sintaxis válida y dry-run correcto; `license:check` en 59 módulos; expediente cerrado con riesgos y pendientes.

## Dudas abiertas

- Ninguna; tarea cerrada. El portado al repo Edge queda como pendiente documentado.
