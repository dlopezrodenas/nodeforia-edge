# Ingenieria de arneses multiagente NodeForIA

> Licencia compartida: este contenido se distribuye bajo Apache-2.0 como trabajo derivado de NodeForIA y extendido por NodeForIA.

## Objetivo

Esta guia define una capa operativa para que Codex trabaje sobre NodeForIA con un agente planificador, subagentes implementadores, memoria persistente y documentacion versionada por tarea. La validacion por suites forma parte del arnes, pero el objetivo principal es coordinar implementacion, handoffs y retoma de tareas entre sesiones.

## Principios

1. Cada arnes debe tener un propietario claro.
2. Cada arnes debe declarar alcance, riesgo, prerequisitos y comando.
3. Los arneses deben reutilizar tests existentes antes de crear suites paralelas.
4. Los cambios de codigo, scripts o documentacion deben quedar reflejados en `documentation/debug/nodeforia/HISTORICO_CAMBIOS_PROYECTO_ES.md`.
5. Las validaciones pesadas con Docker, Testcontainers o black-box deben ejecutarse solo cuando el cambio lo justifique o antes de una integracion relevante.
6. Toda tarea no trivial debe tener un expediente en `documentation/debug/nodeforia/tareas-agentes/`.
7. El planificador debe mantener la memoria persistente en `/home/diego_wsl_dvelop/.codex/memories/nodeforia-prompts-planes.md`.

## Estructura

```text
scripts/nodeforia/harness/
  agent-workflow.yml
  harness-matrix.yml
  new-agent-task.sh
  run-harness.sh

documentation/debug/nodeforia/tareas-agentes/
  README.md
  <fecha>-<slug>/
    README.md

tests/harness/
  README.md
```

`agent-workflow.yml` define el contrato operativo multiagente. La matriz documenta las suites disponibles y el runner ofrece una entrada comun para listarlas, simularlas o ejecutarlas.

## Memoria y retoma de sesiones

Hay dos niveles de memoria:

1. Memoria operativa persistente:
   - Archivo: `/home/diego_wsl_dvelop/.codex/memories/nodeforia-prompts-planes.md`.
   - Uso: registrar prompt, plan, cambios de plan, validaciones, resultado final y pendientes.
   - Naturaleza: bitacora de trabajo del agente, fuera del repo.

2. Documentacion versionada por tarea:
   - Carpeta: `documentation/debug/nodeforia/tareas-agentes/<fecha>-<slug>/README.md`.
   - Uso: dejar evidencia revisable del alcance, agentes, decisiones, archivos, validaciones y cierre.
   - Naturaleza: documentacion del proyecto, versionable.

Crear una tarea nueva:

```bash
bash scripts/nodeforia/harness/new-agent-task.sh --slug mi-tarea --title "Mi tarea"
```

El expediente debe actualizarse al inicio, cuando cambie el plan, al recibir resultados de subagentes y al cerrar.

## Agentes recomendados

### Agente arquitecto de arneses

- Responsabilidad: mantener la matriz, criterios de aceptacion y convenciones comunes.
- Escritura principal: `documentation/debug/nodeforia/ARNESES_VALIDACION_ES.md`, `scripts/nodeforia/harness/harness-matrix.yml`.
- Riesgo: medio, porque define contratos usados por otros agentes.

### Agente backend/API

- Responsabilidad: validar controllers, services, DAO, permisos, auditoria y contratos REST.
- Escritura principal: tests bajo `application/`, `dao/` y fixtures especificos si se anaden.
- Arneses relacionados: `backend-compile`, `backend-api`, `dao`.

### Agente rule engine

- Responsabilidad: validar nodos, transformaciones, TBEL, metadata, alarmas y routing.
- Escritura principal: `rule-engine/**`.
- Arneses relacionados: `rule-engine`.

### Agente transports

- Responsabilidad: validar MQTT, HTTP, CoAP, LwM2M y SNMP.
- Escritura principal: `transport/**` y tests de transporte en `application/` cuando aplique.
- Arneses relacionados: `transports`.

### Agente frontend

- Responsabilidad: validar build Angular, widgets, pantallas y flujos visuales.
- Escritura principal: `ui-ngx/**`.
- Arneses relacionados: `frontend-build`.

### Agente QA/regresion

- Responsabilidad: revisar riesgos, casos borde, flakiness y validacion manual.
- Escritura principal: documentacion de pruebas y reportes.
- Arneses relacionados: `unit-light`, `black-box`.

### Agente documentacion/trazabilidad

- Responsabilidad: mantener historico, README e instrucciones operativas.
- Escritura principal: `documentation/debug/nodeforia/**`.

## Suites iniciales

Las suites iniciales estan declaradas en `scripts/nodeforia/harness/harness-matrix.yml` y expuestas por `scripts/nodeforia/harness/run-harness.sh`.

Comandos utiles:

```bash
bash scripts/nodeforia/harness/run-harness.sh --list
bash scripts/nodeforia/harness/run-harness.sh --dry-run backend-compile
bash scripts/nodeforia/harness/run-harness.sh backend-compile
```

Para ejecutar todas las suites declaradas como ligeras:

```bash
bash scripts/nodeforia/harness/run-harness.sh --all-light
```

Para ver suites pesadas sin ejecutarlas:

```bash
bash scripts/nodeforia/harness/run-harness.sh --dry-run black-box
```

## Clasificacion de riesgo

### Bajo

- Documentacion, scripts auxiliares sin impacto runtime o cambios de estilo aislados.
- Validacion minima: `docs-and-license` o `backend-compile` si hay riesgo de empaquetado.

### Medio

- Cambios frontend, utilidades compartidas o ajustes de tests.
- Validacion minima: suite del dominio afectado y `unit-light` si el cambio toca codigo compartido.

### Alto

- API publica, seguridad, persistencia, rule engine, transports, migraciones o Docker.
- Validacion minima: suite de dominio, suite relacionada aguas abajo y smoke black-box cuando el entorno Docker este disponible.

## Criterio de aceptacion por cambio

Un cambio queda aceptable cuando:

1. La suite del dominio afectado pasa o queda un bloqueo documentado.
2. Se revisan casos borde relacionados con permisos, contratos publicos, persistencia, rule chains o UI.
3. La validacion manual cubre lo que los tests no puedan asegurar.
4. El historico obligatorio queda actualizado.
5. El resultado indica comandos ejecutados y resultado.

## Flujo multiagente recomendado

1. El agente planificador crea o actualiza el expediente de tarea.
2. El planificador identifica dominios afectados, riesgos, ownership y suites de validacion.
3. El planificador delega solo subtareas paralelizables y con rutas asignadas.
4. Cada subagente implementador devuelve archivos tocados, validaciones, riesgos y pendientes.
5. El planificador integra resultados, evita pisar cambios ajenos y actualiza el expediente.
6. El agente QA, si aplica, revisa regresiones probables y recomienda suites adicionales.
7. El planificador ejecuta validaciones o documenta bloqueos.
8. El planificador actualiza historico, memoria persistente y cierre de la tarea.

## Contrato de handoff de subagente

Cada subagente debe recibir:

- objetivo concreto
- rutas de escritura permitidas
- rutas de solo lectura relevantes
- contexto funcional minimo
- validaciones esperadas
- formato de salida

Cada subagente debe devolver:

- resumen de implementacion
- archivos modificados
- comandos ejecutados y resultado
- riesgos o casos no cubiertos
- notas para integracion

## Formato minimo de expediente

Cada expediente de `documentation/debug/nodeforia/tareas-agentes/` debe incluir:

- estado
- prompt o solicitud
- alcance y no alcance
- plan
- ownership multiagente
- decisiones
- cambios realizados
- validaciones
- riesgos y pendientes
- cierre

## Ampliacion futura

- Anadir fixtures versionados bajo `tests/harness/<dominio>/`.
- Emitir resultados en `.harness-results/` y mantener ese directorio ignorado por Git.
- Incorporar Playwright para flujos UI criticos si el frontend queda estabilizado para ejecucion local.
- Anadir perfiles de CI para separar suites ligeras, medias y pesadas.
