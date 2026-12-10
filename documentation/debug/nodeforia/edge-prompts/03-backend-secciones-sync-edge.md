# Prompt Backend Secciones Y Sync Edge

> Licencia compartida: este contenido se distribuye bajo Apache-2.0 como trabajo derivado de NodeForIA y extendido por NodeForIA.

```text
Quiero que implementes o revises compatibilidad de secciones entre NodeForIA Cloud y Edge.

Contexto obligatorio:
- Edge todavía no tiene necesariamente las mejoras de secciones ya implementadas en servidor.
- Antes de tocar Edge, debes comparar el backend actual del servidor con el backend actual de Edge y listar la brecha exacta.
- La primera fase obligatoria es portar a Edge las reglas y contratos ya cerrados en servidor.

Debes cubrir:
- brecha funcional servidor vs Edge en secciones
- modelo de datos sincronizado
- eventos Edge de alta, actualización y borrado
- fetchers, processors y mensajes RPC/gRPC afectados
- filtros de visibilidad por secciones
- compatibilidad de dashboards, users, devices, assets y entity views

Revisa como mínimo:
- `application/src/main/java/tech/nodeforia/server/service/edge/`
- `application/src/main/java/tech/nodeforia/server/service/edge/rpc/`
- `application/src/main/java/tech/nodeforia/server/service/edge/rpc/fetch/`
- `application/src/main/java/tech/nodeforia/server/service/edge/rpc/processor/`
- `application/src/main/java/tech/nodeforia/server/service/security/permission/`
- `dao/src/main/java/tech/nodeforia/server/dao/section/`
- `common/edge-api/src/main/proto/edge.proto`

Reglas funcionales a preservar:
- una entidad puede pertenecer a varias secciones hermanas
- no puede pertenecer a padre e hija a la vez
- un usuario de una sección hija no ve contenido del padre
- un usuario ve la unión de sus subárboles directos
- dashboards deben respetar `sectionAssignments`
- assets, devices, entity views y users deben respetar `sectionIds`

Entrega:
1. brecha exacta entre servidor y Edge
2. clases backend afectadas
3. cambios concretos en sync Edge
4. cambios en contratos proto o payloads
5. validaciones y permisos necesarios
6. tests unitarios e integración necesarios
7. riesgos de backward compatibility
```
