# Prompt Tests Y Aceptación Edge

> Licencia compartida: este contenido se distribuye bajo Apache-2.0 como trabajo derivado de NodeForIA y extendido por NodeForIA.

```text
Quiero que prepares la validación completa de un cambio con impacto en Edge para NodeForIA.

Contexto obligatorio:
- No asumas que Edge ya implementa lo mismo que el servidor.
- La primera batería de tests debe demostrar si Edge ya replica o no las mejoras cerradas en servidor.
- Antes de ampliar cobertura, identifica la brecha funcional real entre servidor y Edge.

Debes proponer y, si aplica, implementar:
- tests unitarios
- tests de integración
- tests black-box
- validación manual guiada

Cobertura mínima esperada:
- paridad funcional servidor vs Edge para la mejora analizada
- contratos sincronizados Cloud <-> Edge
- filtros por secciones
- permisos por usuario
- dashboards, users, devices, assets y entity views
- rebranding visible si el cambio toca marca
- rutas y formularios frontend si el cambio toca UI

Revisa especialmente:
- `application/src/test/java/tech/nodeforia/server/edge/`
- `application/src/test/java/tech/nodeforia/server/service/edge/`
- tests de controllers y validadores de secciones

Entrega:
1. lista exacta de tests a crear o adaptar
2. comandos Maven / frontend para ejecutarlos
3. cobertura que queda demostrada
4. brecha funcional que sigue sin cubrir Edge respecto al servidor
5. huecos que siguen sin cubrirse
6. criterios de aceptación para cerrar la tarea
```
