# Spec 002 — Secciones jerárquicas de cliente

Estado Edge: **RF-1 a RF-6 validados el 2026-12-26**. La aceptación con dos clientes y dos Edge pasó dos ciclos de desconexión, con cambios en ambos sentidos, aislamiento, permisos y borrados persistentes. Requiere el contrato `SectionUpdateMsg` del Server coordinado sobre `ef8291306`. Pareja exacta y reproducción en [T9](tasks.md). Ver [contraste](contraste-servidor-edge.md) y [plan](plan.md).

**Aplicación a Edge.** Contrastar árbol, multisección y asignaciones por cliente con el modelo y los eventos locales.

**Aceptación adicional en Edge.** Con dos clientes y dos Edge, comprobar altas, cambios de padre y bajas durante desconexión; tras reconectar, el árbol converge sin fugas ni duplicados.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).
Estado histórico en NodeForIA: implementada
## Contexto y objetivo
Los clientes (customers) necesitan organizar sus dispositivos, assets, vistas de entidad, dashboards y usuarios en una estructura de secciones jerárquicas (árbol) propia de cada customer, con permisos visuales por sección y soporte de scope Edge. Esta iteración añade el modelo de secciones, la API REST bajo `/api/customer/{customerId}/sections`, la gestión UI completa y su endurecimiento para Edge, validado con pruebas black-box.
## Usuarios / actores
- Administrador de tenant: crea y organiza secciones de sus customers.
- Administrador/configurador de customer: gestiona el árbol de secciones y asigna entidades.
- Operador/viewer de customer: navega solo las secciones visibles según sus permisos.
## Historias de usuario
- H1: Como administrador de customer quiero crear secciones anidadas (padre/hijas) para organizar mis entidades por área o planta.
- H2: Como configurador quiero asignar dispositivos, assets, vistas, dashboards y usuarios a secciones para acotar qué ve cada colectivo.
- H3: Como operador quiero ver en el árbol solo las secciones permitidas para mi usuario para no acceder a información fuera de mi ámbito.
- H4: Como administrador quiero que las secciones funcionen en despliegues Edge para mantener la jerarquía sincronizada.
## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: CUANDO un usuario autorizado crea una sección bajo `/customers/:customerId/sections`, EL SISTEMA la persistirá con `parentSectionId` opcional y la devolverá en el árbol del customer.
- RF-2: CUANDO se consulta `/api/customer/{customerId}/sections/tree`, EL SISTEMA devolverá todas las secciones del customer con su jerarquía para construir el índice padre→hijos.
- RF-3: SI una sección tiene hijas, ENTONCES EL SISTEMA impedirá su borrado directo o exigirá resolver primero la jerarquía, evitando árboles huérfanos.
- RF-4: MIENTRAS un usuario de customer navega el árbol, EL SISTEMA mostrará únicamente las secciones visibles según sus permisos asignados.
- RF-5: CUANDO una entidad (device, asset, entity view, dashboard, usuario) se asigna a secciones con conflicto de jerarquía, EL SISTEMA detectará y bloqueará selecciones incompatibles (ancestro y descendiente a la vez).
- RF-6: EL SISTEMA expondrá scope Edge en secciones, replicando la jerarquía y sus asignaciones hacia instancias edge.
## Requisitos no funcionales
- UI: árbol con paginación y búsqueda en tabla (`pageSize`, `textSearch`, ordenación), textos en `es_ES`/`en_US`.
- Rendimiento: carga del árbol en una sola llamada (`sections/tree`) sin N+1.
- Seguridad: validación de permisos en backend además del filtrado visual en frontend.
## Casos límite
- Customer sin secciones: árbol vacío y tabla con texto "sin secciones".
- Borrado de customer: cascada sobre sus secciones y asignaciones.
- Ciclos o `parentSectionId` inválido: rechazado por validación.
- Selección múltiple de secciones con relación ancestro-descendiente: conflicto detectado en UI y backend.
- Entorno Edge sin conectividad: endurecimiento de sincronización (entradas histórico 41-50).
## Fuera de alcance
- Herencia de permisos entre secciones distintas de la visibilidad jerárquica.
- Secciones a nivel de tenant (solo por customer en esta iteración).
## Criterios de finalización
- RF-1..RF-6 con tests backend y frontend en verde (`section.service.spec.ts`, `section.component.spec.ts`, `customer-sections-manager.component.spec.ts`).
- Pruebas black-box de secciones jerárquicas en verde sobre stack dockerizado.
- Demo manual: crear árbol, asignar entidades y verificar visibilidad por usuario.
## Dudas abiertas
- Ninguna.
