# Prompt Frontend Secciones Y UI Edge

> Licencia compartida: este contenido se distribuye bajo Apache-2.0 como trabajo derivado de NodeForIA y extendido por NodeForIA.

```text
Quiero que revises el impacto frontend de un cambio con secciones y Edge en NodeForIA.

Contexto obligatorio:
- El frontend Edge todavía puede seguir el comportamiento original de ThingsBoard y no reflejar mejoras ya aplicadas en servidor.
- Antes de diseñar pantallas nuevas en Edge, debes revisar qué UX y qué campos ya existen en el frontend del servidor y todavía faltan en Edge.
- La primera prioridad es igualar Edge con la UX ya cerrada en servidor.

Debes analizar:
- brecha de UX servidor vs Edge
- formularios de edición
- navegación
- árboles jerárquicos
- listados filtrados por permisos
- apertura de detalle de dashboards, users, devices, assets y entity views
- visibilidad de acciones según autoridad

Revisa como mínimo:
- `ui-ngx/src/app/modules/home/pages/edge/`
- `ui-ngx/src/app/core/http/edge.service.ts`
- `ui-ngx/src/app/modules/home/pages/customer/`
- `ui-ngx/src/app/modules/home/pages/device/`
- `ui-ngx/src/app/modules/home/pages/asset/`
- `ui-ngx/src/app/modules/home/pages/entity-view/`
- `ui-ngx/src/app/modules/home/pages/dashboard/`
- `ui-ngx/src/app/core/services/menu.models.ts`

Comprueba:
- textos y traducciones
- rutas absolutas vs relativas
- filtros de menú para customer user
- reglas de colapsado y expansión si hay árboles
- consistencia entre Cloud UI y Edge UI

Entrega:
1. pantallas afectadas
2. brecha de UX actual entre servidor y Edge
3. cambios necesarios por pantalla
4. estados vacíos, carga y error
5. validación manual mínima
6. riesgos de UX o navegación
```
