# Prompt Edge

> Licencia compartida: este contenido se distribuye bajo Apache-2.0 como trabajo derivado de NodeForIA y extendido por NodeForIA.

Esta carpeta reúne prompts reutilizables para planificar y ejecutar cambios en Edge con compatibilidad total con NodeForIA.

## Estado actual obligatorio a considerar

Antes de usar cualquier prompt de esta carpeta, asume lo siguiente salvo que se demuestre lo contrario en el código:
- Edge sigue más cerca del estado original de ThingsBoard que del estado actual del servidor NodeForIA.
- Muchas mejoras ya implementadas en servidor todavía no existen en Edge.
- La primera prioridad no es inventar comportamiento nuevo en Edge, sino portar y alinear en Edge las mejoras ya cerradas en servidor.
- Cualquier tarea de Edge debe empezar comparando `server/cloud actual` vs `edge actual` para detectar la brecha funcional real.

## Cuándo usar esta carpeta

Revisa estos prompts siempre que una tarea pueda afectar alguno de estos puntos:
- sincronización Cloud <-> Edge
- rebranding visible o contractual
- secciones y jerarquía
- permisos y visibilidad por alcance
- dashboards, usuarios, devices, assets o entity views sincronizados al Edge
- validación de tests Edge, black-box o compatibilidad

## Regla operativa

Si una tarea toca backend, frontend, branding, permisos o tests y existe impacto potencial en Edge:
1. lee este índice
2. abre el prompt específico de la carpeta
3. compara primero lo que ya existe en servidor con lo que todavía falta en Edge
4. aplica la checklist de impacto Edge
5. si cambian contratos o reglas, actualiza también estos prompts

## Índice de prompts

- [EDGE_HANDOFF_ES.md](./EDGE_HANDOFF_ES.md)
  Documento de traspaso para abrir el repo Edge con referencia explícita al servidor actual.
- [01-prompt-maestro-edge.md](./01-prompt-maestro-edge.md)
  Prompt general para coordinar cualquier tarea con impacto Edge.
- [02-compatibilidad-y-rebranding-edge.md](./02-compatibilidad-y-rebranding-edge.md)
  Prompt para revisar rebranding, nombres visibles y compatibilidad de fork.
- [03-backend-secciones-sync-edge.md](./03-backend-secciones-sync-edge.md)
  Prompt para cambios backend de secciones, sync, RPC, fetchers y processors.
- [04-frontend-secciones-ui-edge.md](./04-frontend-secciones-ui-edge.md)
  Prompt para pantallas, navegación y UX relacionadas con secciones y Edge.
- [05-permisos-scope-edge.md](./05-permisos-scope-edge.md)
  Prompt para permisos, scope descendente y restricciones de acceso.
- [06-tests-aceptacion-edge.md](./06-tests-aceptacion-edge.md)
  Prompt para cobertura unitaria, integración, black-box y criterios de aceptación.

## Áreas del repo que conviene revisar

- Backend Cloud / sincronización Edge:
  - `application/src/main/java/tech/nodeforia/server/service/edge/`
  - `application/src/main/java/tech/nodeforia/server/service/edge/rpc/`
  - `application/src/main/java/tech/nodeforia/server/service/edge/rpc/fetch/`
  - `application/src/main/java/tech/nodeforia/server/service/edge/rpc/processor/`
  - `common/edge-api/src/main/proto/edge.proto`
- Backend de permisos y secciones:
  - `application/src/main/java/tech/nodeforia/server/service/security/permission/`
  - `dao/src/main/java/tech/nodeforia/server/dao/section/`
  - `application/src/main/java/tech/nodeforia/server/controller/`
- Frontend:
  - `ui-ngx/src/app/modules/home/pages/edge/`
  - `ui-ngx/src/app/core/http/edge.service.ts`
  - `ui-ngx/src/app/modules/home/pages/customer/`
  - `ui-ngx/src/app/modules/home/pages/device/`
  - `ui-ngx/src/app/modules/home/pages/asset/`
  - `ui-ngx/src/app/modules/home/pages/entity-view/`
  - `ui-ngx/src/app/modules/home/pages/dashboard/`
- Tests:
  - `application/src/test/java/tech/nodeforia/server/edge/`
  - `application/src/test/java/tech/nodeforia/server/service/edge/`

## Resultado esperado

Cuando una tarea termina, debe quedar claro:
- qué mejoras del servidor ya se han portado a Edge
- qué brecha funcional sigue existiendo entre servidor y Edge
- si Edge queda compatible o no
- qué parte de Edge requiere cambio
- qué tests lo demuestran
- qué prompt de esta carpeta se revisó o actualizó
