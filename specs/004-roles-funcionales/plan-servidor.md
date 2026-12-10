# Plan 004 — Roles funcionales
## Archivos y responsabilidades
- `common/data/src/main/java/tech/nodeforia/server/common/data/security/UserRole.java` — enumerado de los 7 roles funcionales. Cubre: RF-1.
- `application/src/main/java/tech/nodeforia/server/service/security/permission/UserRolePermissionService.java` — resolución rol → capabilities y comprobación de permisos en backend. Cubre: RF-3.
- `application/src/main/java/tech/nodeforia/server/service/security/` (emisión/validación JWT) — claim `userRole` en el token y revocación al cambiar scope. Cubre: RF-2, RF-6.
- `application/src/main/java/tech/nodeforia/server/controller/` — aplicación de capabilities en endpoints sensibles. Cubre: RF-3, RF-5.
- `ui-ngx/src/app/core/services/menu.service.ts` y `menu.models.ts` — construcción de menús filtrada por capabilities del rol. Cubre: RF-4, RF-7.
- `ui-ngx/src/app/core/guards/` (guards de rutas) — bloqueo de rutas no autorizadas aunque se acceda por URL. Cubre: RF-5.
- `ui-ngx/src/app/modules/home/pages/user/` — selector de rol funcional en el formulario de usuario. Cubre: RF-1.
- `application/src/test/java/tech/nodeforia/server/service/security/permission/UserRolePermissionServiceTest.java` — tests del servicio de permisos. Cubre: RF-3.
- `ui-ngx/src/app/core/services/menu.models.spec.ts` — tests de navegación por rol (operator/viewer sin secciones). Cubre: RF-4, RF-7.
## Decisiones técnicas
- **Conjunto cerrado de 7 roles con capabilities explícitas.** *Alternativa descartada:* roles configurables por tenant; complejidad y riesgo de configuraciones inseguras.
- **`userRole` como claim del JWT.** *Alternativa descartada:* consultar el rol en BD por petición; coste y acoplamiento innecesarios.
- **Revocación de tokens al cambiar scope/rol.** *Alternativa descartada:* esperar a expiración natural; dejaría accesos antiguos vigentes.
- **Doble barrera frontend/backend**: menús y guards en UI, autorización real en API. *Alternativa descartada:* solo UI; inseguro.
## Estrategia de tests
- `mvn -pl application -am -Dtest='UserRolePermissionServiceTest' test` — matriz rol × capability y rechazos 403. Cubre: RF-3.
- `cd ui-ngx && yarn test` sobre `menu.models.spec.ts` y specs de guards. Cubre: RF-4, RF-5, RF-7.
- Tests de seguridad en `application` para emisión de `userRole` y revocación al cambiar scope. Cubre: RF-2, RF-6.
- Suite rápida de regresión: `mvn test -pl='!application,!dao,!ui-ngx,!msa/js-executor,!msa/web-ui' -T4`. Cubre: RF-1.
## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| `UserRole` + formulario de usuario | RF-1 |
| Emisión/validación JWT con `userRole` | RF-2, RF-6 |
| `UserRolePermissionService` + controllers | RF-3, RF-5 |
| `menu.service` / `menu.models` + guards | RF-4, RF-5, RF-7 |
