# Spec 004 — Roles funcionales

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Contrastar los siete roles, capabilities y el claim userRole con las autoridades actuales de Edge.

**Aceptación adicional en Edge.** Validar por API y sesión local un cambio de rol o cliente y su revocación tras sincronizar; un menú oculto no acredita autorización.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).
Estado histórico en NodeForIA: implementada
## Contexto y objetivo
La plataforma necesitaba un modelo de autorización más fino que el par sysadmin/tenant/customer heredado de ThingsBoard. Esta iteración (versión 0.3.1, rama `feature/frontend-roles-funcionales`) introduce 7 roles funcionales con capabilities explícitas en backend, transporte del rol en el JWT, aplicación de capacidades en menús y rutas del frontend y revocación de tokens cuando cambia el ámbito (scope) de un usuario.
## Usuarios / actores
- SYSADMIN: administra la plataforma completa.
- TENANT_ADMIN / TENANT_CONFIGURATOR: gestionan o configuran un tenant.
- CUSTOMER_ADMIN / CUSTOMER_CONFIGURATOR / CUSTOMER_OPERATOR / CUSTOMER_VIEWER: gestionan, configuran, operan o consultan el ámbito de un customer.
## Historias de usuario
- H1: Como SYSADMIN quiero asignar un rol funcional a cada usuario para acotar sus capacidades reales.
- H2: Como CUSTOMER_OPERATOR quiero ver solo los menús y rutas que mi rol permite para trabajar sin riesgo de tocar configuración.
- H3: Como TENANT_ADMIN quiero que al cambiar el rol/ámbito de un usuario sus tokens queden revocados para que no conserve accesos antiguos.
- H4: Como auditor quiero que el JWT transporte el `userRole` para que cada petición sea autorizada con el rol vigente.
## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: CUANDO se crea o edita un usuario, EL SISTEMA permitirá asignarle uno de los 7 roles funcionales (`SYSADMIN`, `TENANT_ADMIN`, `TENANT_CONFIGURATOR`, `CUSTOMER_ADMIN`, `CUSTOMER_CONFIGURATOR`, `CUSTOMER_OPERATOR`, `CUSTOMER_VIEWER`).
- RF-2: CUANDO un usuario se autentica, EL SISTEMA incluirá el claim `userRole` en el JWT emitido.
- RF-3: CUANDO llega una petición con JWT, EL SISTEMA evaluará la capability requerida contra el `userRole` vía `UserRolePermissionService` y rechazará con 403 las no permitidas.
- RF-4: MIENTRAS un usuario navega la UI, EL SISTEMA mostrará únicamente los menús y entradas correspondientes a las capabilities de su rol.
- RF-5: SI un usuario intenta acceder por URL directa a una ruta no autorizada para su rol, ENTONCES EL SISTEMA bloqueará la navegación (guard de rutas) y la API responderá 403.
- RF-6: CUANDO cambia el rol o el ámbito (scope) de un usuario, EL SISTEMA revocará sus tokens activos para forzar reautenticación con el nuevo rol.
- RF-7: SI el rol es CUSTOMER_OPERATOR o CUSTOMER_VIEWER, ENTONCES EL SISTEMA limitará la navegación a los paneles de customer legibles, sin exponer la gestión de secciones.
## Requisitos no funcionales
- Seguridad: autorización efectiva en backend (el filtrado de menús es solo de UX).
- Compatibilidad: usuarios existentes migrados a un rol coherente con su autoridad previa.
- Idioma: etiquetas de roles y menús en `es_ES`/`en_US`.
## Casos límite
- JWT sin claim `userRole` (tokens antiguos): rechazo o degradación controlada a permisos mínimos.
- Cambio de rol con sesiones abiertas en varios dispositivos: revocación de todos los tokens del usuario.
- Rol de customer sin customer asignado: acceso denegado al ámbito customer.
- Combinación de rol funcional con permisos visuales por sección (Spec 002).
## Fuera de alcance
- Roles personalizados definidos por el tenant (los 7 son cerrados en esta iteración).
- Autorización por atributos (ABAC) más allá de las capabilities por rol.
## Criterios de finalización
- `UserRolePermissionServiceTest` y tests de menú/guards en verde.
- Demo manual: login con cada rol, menús correctos, ruta bloqueada por URL directa y revocación al cambiar scope.
- Suite rápida backend y frontend en verde en la rama `feature/frontend-roles-funcionales`.
## Dudas abiertas
- Ninguna.
