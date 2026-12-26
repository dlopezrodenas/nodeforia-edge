# Plan Edge 002 — Secciones de cliente

Estado: **contrastado con NodeForIA Server y decisiones confirmadas (2026-12-22); listo para implementar**.

- Evidencia del contraste: [contraste-servidor-edge.md](contraste-servidor-edge.md) (servidor `ef8291306` / `0.7.2-DEV` frente a Edge `9280e2514a`).
- Referencia funcional histórica: [spec.md](spec.md) y [plan-servidor.md](plan-servidor.md).
- Tareas y criterios de cierre: [tasks.md](tasks.md).

## 1. Alcance

Se porta a Edge la funcionalidad de secciones jerárquicas por customer del servidor y se cubre la aceptación propia de Edge:

- RF-1: CRUD de secciones por customer con `parentSectionId` opcional.
- RF-2: listado paginado y árbol completo en una llamada.
- RF-3: borrado bloqueado con hijas; validación de padre, mismo customer, ciclos y nombres duplicados en el mismo nivel.
- RF-4: visibilidad filtrada por subárbol de secciones del usuario en UI y backend.
- RF-5: multisección en assets, devices, entity views, dashboards y usuarios con conflicto ancestro/descendiente bloqueado en UI y backend.
- RF-6: scope de secciones en Edge (`edge.sectionId`, filtros de sincronización y propagación) **y** réplica fiable del árbol de secciones hacia cada Edge, con convergencia tras desconexión.
- Aceptación adicional Edge: dos clientes y dos Edge; altas, cambios de padre y bajas durante desconexión; tras reconectar, el árbol converge sin fugas entre clientes, sin duplicados y sin huérfanos.

**Fuera de alcance:** herencia de permisos distinta de la visibilidad jerárquica, secciones a nivel tenant y el resto de la spec 004 (roles/capabilities no necesarias para 002). Las restricciones de relaciones por sección (`TC-SEC-24..27`, `SEC-BB-080..083`) **sí se incluyen** por decisión confirmada D4.

## 2. Decisiones confirmadas (D1–D4, 2026-12-22)

Registradas en [contraste-servidor-edge.md §4](contraste-servidor-edge.md#4-decisiones-antes-de-implementar):

1. **D1 · Capabilities mínimas ahora.** Se porta el subconjunto mínimo de roles/capacidades del servidor:
   - `UserRole` y `UserRoleCapability` con `MANAGE_SECTIONS`, `MANAGE_CUSTOMER_ENTITIES`, `MANAGE_DASHBOARDS`, `MANAGE_CUSTOMER_USERS` y las capabilities de lectura/escritura que consumen `CustomerUserPermissions`/`DefaultEntityQueryService` (lectura de telemetría/atributos, escritura, RPC, etc.).
   - `UserRolePermissionService` con los mapeos por rol (al menos los mismos roles de customer/tenant del servidor: `TENANT_ADMIN`, `CUSTOMER_ADMIN`, `CUSTOMER_CONFIGURATOR`, `CUSTOMER_OPERATOR`, `CUSTOMER_VIEWER`; `resolveUserRole` mantiene el fallback del servidor a `CUSTOMER_ADMIN` cuando `userRole` es nulo).
   - Campo `userRole` en `User`/`UserEntity`/JWT/UI (`AuthUser.userRole`) y comprobaciones de UI/rutas/menú equivalentes a las del servidor para las capabilities incluidas. No se implementa el resto de la spec 004 (gestión completa de roles, personalización de menú, reporting, etc.) ni se declara 004 validada.
   - Reglas de gestión: `TENANT_ADMIN` con `MANAGE_SECTIONS` gestiona cualquier customer de su tenant; `CUSTOMER_USER` requiere `MANAGE_SECTIONS` y customer propio; escritores de entidades/dashboards/usuarios se validan con `hasScopedAssignment` igual que en el servidor.
2. **D2 · Contrato nuevo bidireccional en ambos repositorios.** El servidor `0.7.2-DEV` no sincroniza `Section`, por lo que se autoriza un cambio coordinado en NodeForIA Server y Edge:
   - `common/edge-api/src/main/proto/edge.proto`: nuevo `SectionUpdateMsg` (`msgType`, `idMSB`, `idLSB`, `entity` con `id`, `tenantId`, `customerId`, `parentSectionId`, `name`, `additionalInfo`, `version`, `createdTime`, `deleted`), añadido como campo repetido nuevo en `DownlinkMsg` y `UplinkMsg`.
   - Servidor (repo Server, sin tocar su Compose ni datos): `EdgeEventType.SECTION`/`CloudEventType.SECTION`, `SectionEdgeEventFetcher`/snapshot, `EdgeEventSourcingListener` para altas/ediciones/borrados, `SectionEdgeProcessor` para uplink, `BaseEdgeProcessor` con `SECTION` en cola offline y filtro por customer del Edge; `EdgeEventType.SECTION` en los Edge asignados al customer de la sección (nunca a otro customer).
   - Edge (este repo): `CloudEventType.SECTION`/`EdgeEventType.SECTION`, ruteo en `DefaultDownlinkMessageService`/`CloudContextComponent`, `SectionCloudProcessor` (downlink idempotente por UUID+versión, borrado local), `SectionEdgeProcessor`/`CloudEventSourcingListener` para uplink desde Edge, y soporte de sync completo (barrido de secciones del customer para eliminar obsoletas/huérfanas).
   - Contrato de convergencia: todas las secciones del customer viajan a sus Edge; `version` monotónica por sección (se incrementa en cada mutación local/Cloud); conflicto concurrente sobre la misma sección resuelto por LWW determinista (mayor `version`; empate por timestamp y UUID, aplicado igual en ambos extremos) y borrado representado por tombstone/evento de borrado para que eventos repetidos o tardíos no resuciten la sección; el sync completo reconcilia el árbol y elimina duplicados.
   - **Dependencia registrada:** la aceptación real Edge usará una imagen/revisión de Server con este contrato; si no está disponible, T6/T9 quedan bloqueadas y no se marcan cumplidas. No se modifica el servidor de referencia ni su Compose durante el desarrollo de Edge.
3. **D3 · Bidireccional con CRUD local en Edge.** La UI/API local de Edge permite CRUD de secciones incluso desconectada; los cambios locales se encolan como `CloudEventType.SECTION` y se envían por uplink al reconectar, se aplican en Cloud y se propagan al resto de Edge del customer. Las altas/cambios de padre/bajas locales durante desconexión convergen sin pérdida.
4. **D4 · Relaciones por sección incluidas.** Se implementará en Edge la validación de relaciones entre entidades con secciones: permitida en la misma sección y de ancestro a descendiente; rechazada de descendiente a ancestro y entre ramas hermanas; entidades sin sección mantienen el comportamiento actual. Se validará en backend (servicio/controlador de relaciones) y se mostrará el rechazo en UI; las entidades de otro customer ya quedan cubiertas por las reglas de sección/tenant.

## 3. Diseño por capas

### 3.1 Datos (`common/data`, `common/dao-api`, `dao`)

- Nuevos en `common/data`:
  - `section/Section.java` (`tenantId`, `customerId`, `parentSectionId`, `name`, `additionalInfo`).
  - `id/SectionId.java` (`UUIDBased`, JSON `{"id": ...}`).
  - `permission/SectionPermissionContext.java` (`ThreadLocal<Set<UUID>>`).
  - `DashboardSectionAssignment.java` (`customerId`, `Set<SectionId>`).
- Campos nuevos en modelos existentes:
  - `Asset`, `Device`, `EntityView`, `User`: `Set<SectionId> sectionIds`, copia en constructores y normalización.
  - `DashboardInfo`/`Dashboard`: `List<DashboardSectionAssignment> sectionAssignments`; `removeCustomer` elimina la asignación del customer.
  - `Edge`: `SectionId sectionId`.
- `common/dao-api`: `dao/section/SectionService.java`.
- Roles/capabilities mínimas (D1): `common/data/.../security/UserRole.java`, `User.userRole` (y `UserRole` en `UserEntity`/DDL `tb_user.user_role`), `application/.../service/security/permission/UserRoleCapability.java`, `UserRolePermissionService.java`, `JwtTokenFactory` (claim `userRole`), UI `user-role-permission.service.ts`, `user-role-capability.enum.ts`, `user-role.enum.ts` y `user-role-permissions.ts`.
- DDL en `dao/src/main/resources/sql/schema-entities.sql`:
  - `section` (PK `id`, `tenant_id`, `customer_id`, `parent_section_id`, `name`, `search_text`, `additional_info`, `created_time`; FK padre y customer con `ON DELETE CASCADE`).
  - `asset_section`, `device_section`, `entity_view_section`, `user_section` (FK a **`tb_user`** en Edge), `dashboard_section(dashboard_id, customer_id, section_id)`.
  - `edge.section_id uuid`.
- Índices en `schema-entities-idx.sql` equivalentes a los del servidor (`idx_*_section_section_id`, `idx_section_tenant_customer_parent`, `idx_section_tenant_customer_search_text`, `idx_dashboard_section_customer_section`, `idx_edge_tenant_customer_section`).
- Ruta de actualización para bases Edge existentes: añadir DDL idempotente (`CREATE TABLE IF NOT EXISTS`, `ALTER TABLE edge ADD COLUMN IF NOT EXISTS section_id uuid`, índices `IF NOT EXISTS`) en `application/src/main/data/upgrade/basic/schema_update.sql`, ya que `schema-entities.sql` solo se ejecuta en instalación limpia y `upgrade/lts` no cubre bases ya en `4.3.1.9`. Verificar tanto instalación limpia como upgrade desde el esquema base de 001.
- JPA y constantes: `SectionEntity`, `SectionRepository`, `JpaSectionDao`, `SectionDao`, `SectionServiceImpl`, `SectionDataValidator`, `SectionAssignmentService`, `DashboardSectionAssignmentEmbeddable`, `ModelConstants`; `@ElementCollection(fetch = EAGER)` en `AbstractAssetEntity`, `AbstractDeviceEntity`, `AbstractEntityViewEntity`, `UserEntity`, `Edge` (`section_id`), `DashboardEntity` y `DashboardInfoEntity`.
- Validadores: `AssetDataValidator`, `DeviceDataValidator`, `EntityViewDataValidator`, `UserDataValidator`, `DashboardDataValidator`, `EdgeDataValidator`, con las reglas del servidor:
  - secciones exigen customer del mismo tenant; device/entity view sin customer no admiten secciones;
  - usuario `SYS_ADMIN`/`TENANT_ADMIN` sin secciones; customer user valida customer/secciones;
  - dashboard solo asigna secciones a customers ya asignados al dashboard;
  - Edge con `sectionId` exige customer propio y sección existente del mismo customer;
  - sin ancestro+descendiente simultáneos; nombre único por customer+padre; sin ciclos; borrado con hijas rechazado.
- Limpieza al reasignar customer: limpiar `sectionIds` en `BaseAssetService`, `DeviceServiceImpl`, `EntityViewServiceImpl` y eliminar `sectionAssignments` del customer en `DashboardInfo.removeCustomer`; limpiar `Edge.sectionId` al desasignar Edge de customer si la validación lo exige (comprobar `EdgeServiceImpl` en Edge).

### 3.2 API REST, permisos y consultas (`application`)

- `SectionController` con las cinco rutas del servidor:
  - `POST /api/section`, `GET /api/section/{id}`, `DELETE /api/section/{id}`,
  - `GET /api/customer/{customerId}/sections` (paginado con `pageSize/page/textSearch/sortProperty/sortOrder`),
  - `GET /api/customer/{customerId}/sections/tree`.
  - `customerId` inmutable en actualización; `TENANT_ADMIN` valida customer por tenant; `CUSTOMER_USER` requiere `MANAGE_SECTIONS` y su propio customer (D1).
- Controladores de entidades:
  - `AssetController`, `DeviceController`, `EntityViewController`: customer user fuerza su customer; conserva secciones al editar o hereda las del usuario al crear; `CUSTOMER_ADMIN` valida secciones con `hasScopedAssignment`; roles de customer no administradores conservan secciones existentes/heredan las del usuario; usar `MANAGE_CUSTOMER_ENTITIES` donde el servidor lo exige (D1).
  - `DashboardController`: `saveDashboard` para customer user exige `MANAGE_DASHBOARDS`, dashboard propio/exclusivo y `hasScopedAssignment` sobre `sectionAssignments`; nuevo `PUT /api/dashboard/{dashboardId}/customer/{customerId}/sections` solo `TENANT_ADMIN`, exige dashboard asignado al customer y reemplaza solo la asignación de ese customer (array vacío = todas las secciones del customer).
  - `UserController`: customer user exige `MANAGE_CUSTOMER_USERS`, gestiona usuarios de su customer y limita secciones al subárbol propio con `hasScopedAssignment` (fallback a las secciones existentes/del usuario si no se envían); `hasAuthorizationContextChanged` publica `UserCredentialsInvalidationEvent` si cambian authority, rol, customer o `sectionIds` (Edge ya dispone del evento).
- `CustomerUserPermissions`: portar la versión del servidor con `hasSectionScopedEntityPermission` para assets/devices/entity views/users, `sectionAssignments` para dashboards y las capabilities de `UserRolePermissionService` incluidas en D1; `TenantAdminPermissions` con las mismas capabilities necesarias.
- `JwtTokenFactory`: claims `sectionIds` y `userRole` en access token y parseo; `AuthUser.sectionIds`/`userRole` en UI.
- `DefaultEntityQueryService` (`executeWithSectionScope`) y `DefaultEntityQueryRepository.defaultPermissionQuery` con subconsultas a las cinco tablas de asignación para listados/consultas del customer con `sectionIds`.
- Relaciones por sección (D4): nuevo método en `SectionAssignmentService` (p. ej. `validateRelationSections`) invocado desde el servicio/controlador de relaciones (`RelationService`/`EntityRelationController` o equivalente Edge) al crear/actualizar relaciones entre entidades con secciones asignadas; reglas: misma sección y ancestro→descendiente permitidas, descendiente→ancestro y ramas hermanas rechazadas con `DataValidationException`/error de permiso; entidades sin sección sin cambio de comportamiento.

### 3.3 Scope de secciones en Edge y sincronización (RF-6)

**Parte existente en servidor que se porta a Edge:**

- `EdgeSectionScopeService.isTargetEdgeInScope`: sin sección en Edge origen permite; con sección exige mismo customer y que la sección destino esté en el subárbol de la origen.
- `BaseEdgeProcessor`: aplicar el filtro a edges destino en propagación por tenant y a edges relacionados.
- `EdgeGrpcSession`: filtro de eventos en sync general según sección (destructivos/referencia/all-edges siempre pasan; resto solo si la entidad sigue relacionada al Edge).
- `DefaultEdgePendingChangeService` / `EdgeExpiredChangeNotificationService`: si existen/equivalentes en Edge repo, aplicar scope de sección en autorización de dispositivo y destinatarios; si no existen (spec 021 solo en servidor), documentar que la autorización efectiva la hace Server y añadir pruebas de contrato en Edge cuando aplique.
- `EdgeEventSourcingListener`: conservar la rama de snapshot incremental de `Device` cuando no cambian secciones.
- Modelo `Edge.sectionId` y validación; UI selector simple en `edge.component`.
- Campo `EdgeConfiguration`/proto: si se decide exponer `sectionId` al Edge local para filtrado local, añadirlo de forma aditiva (hoy `EdgeConfiguration` no lo lleva en servidor).

**Parte nueva para la aceptación Edge (D2/D3, bidireccional):**

- Añadir `SectionUpdateMsg` y campos repetidos nuevos en `DownlinkMsg` y `UplinkMsg` en `common/edge-api/src/main/proto/edge.proto` (y regenerar código). El mensaje transporta `id`, `tenantId`, `customerId`, `parentSectionId`, `name`, `additionalInfo`, `version`, `createdTime`, `deleted` (o equivalente en `entity` JSON + `msgType`).
- Modelo de sincronización: añadir `version` monotónica a `Section` (se incrementa en cada guardado local/Cloud y se persiste; la API REST la expone o la gestiona el servidor) y campos de tombstone/borrado en la capa de sync si hacen falta para idempotencia. Edge conserva una copia local de las secciones recibidas y escribe las mutaciones locales en la cola de cloud events.
- Edge local:
  - `CloudEventType.SECTION` y `EdgeEventType.SECTION` (adaptar enum de Edge).
  - `SectionCloudProcessor` en `service/cloud/rpc/processor`: upsert por UUID con regla de versión (aplica si `incoming.version >= local.version`, empate resuelto de forma determinista), borrado por id con tombstone para no resucitar por eventos repetidos/tardíos, validación de `tenantId`/`customerId` del Edge antes de aplicar.
  - `SectionEdgeProcessor`/listener de uplink: al crear/editar/borrar una sección en Edge (incluido desconectado) se guarda un `CloudEventType.SECTION` con la versión y el `entity` JSON; al reconectar se envía por `UplinkMsg`; el servidor aplica, versiona y reenvía a los Edge del customer. El Edge evita reenviarse sus propios eventos.
  - `DefaultDownlinkMessageService`, `CloudContextComponent`, `CloudEventSourcingListener` y ruteo de uplink para el nuevo mensaje.
- Servidor (dependencia coordinada, sin tocar Compose/datos): `EdgeEventType.SECTION`/`CloudEventType.SECTION`, `SectionEdgeEventFetcher`/snapshot de todas las secciones del customer del Edge, `EdgeEventSourcingListener` para `Section`, `SectionEdgeProcessor` para uplink, `BaseEdgeProcessor` con `SECTION` en `doSaveIfEdgeIsOffline` y filtro por customer del Edge.
- Reglas de convergencia:
  - altas/ediciones reemplazan por UUID y versión; un borrado elimina la sección local y deja tombstone; el servidor sigue rechazando borrar secciones con hijas;
  - cambio de padre actualiza `parentSectionId` y la UI recalcula el árbol;
  - conflicto concurrente sobre la misma sección: LWW determinista por `version`; si empatan, timestamp + UUID estable; si un Edge offline edita una sección borrada en Cloud, gana el borrado (tombstone) y se notifica/descarta la edición; si ambos editan, converge al valor de mayor versión y el otro extremo recibe el resultado;
  - sync completo envía todas las secciones del customer del Edge y reconcilia/elimina secciones locales obsoletas del mismo customer, sin tocar secciones de otro customer;
  - aislamiento estricto por customer: un Edge nunca recibe ni aplica secciones de otro customer;
  - sin duplicados por UUID; eventos repetidos/reatrasados son idempotentes; tras reconexión ambos extremos y ambos Edge convergen al mismo árbol.

### 3.4 Frontend (`ui-ngx`)

- Modelos/servicios: `section-id.ts`, `section.model.ts` (funciones puras del servidor), `section.service.ts`, `EntityType.SECTION`, campos de sección en modelos de asset/device/entity-view/user/dashboard/edge, `dashboard.service.updateDashboardCustomerSections`; modelos/helpers de roles mínimos (`user-role.enum.ts`, `user-role-capability.enum.ts`, `user-role-permissions.ts`, `user-role-permission.service.ts`, `User.userRole`/`AuthUser.userRole` y `sectionIds`).
- Páginas de customer:
  - `sections-table-config.resolver.ts`, `section.component`, `section-tabs.component`, `customer-sections-manager.component` y estilos/plantillas.
  - `customer-section-hierarchy.component` con `resolveVisibleSectionIds`, agrupación por tipo de entidad, rutas de detalle y expansión/colapso.
  - rutas `:customerId/sections` y `:customerId/hierarchy` (y `/hierarchy` para el menú de customer user), declaraciones en `customer.module.ts`, entrada de menú `MenuId.hierarchy` filtrada por autoridad/sección y textos accesibles.
- Formularios: selectores multisección con `buildSectionSelectOptions`/`collectSectionSelectionConflicts` en device, asset, entity-view, user y dashboard; diálogo `manage-dashboard-customers-dialog` con guardado serializado por `PUT .../sections`; selector simple `sectionId` en edge; tabla de dashboards pasando `sectionAssignments`.
- UI con `UserRolePermissionService` mínimo (D1): portar helpers/modelos de roles del servidor y usarlos en `canManageSections`, rutas, menú y acciones de entidad/dashboard/usuario; no portar el resto de la spec 004.
- i18n: claves `section.*`, `entity.type-section` y textos accesibles en **todos** los ficheros de `ui-ngx/src/assets/locale/`.

### 3.5 Compatibilidad

- Cambios aditivos: nuevas tablas/columnas anulables y campos JSON opcionales; datos existentes sin secciones siguen funcionando (árbol vacío, entidades sin secciones y visibilidad total para usuarios sin `sectionIds`).
- Protobuf: campo nuevo en `DownlinkMsg`; un servidor sin el campo no envía secciones y un Edge viejo ignora el campo desconocido (no rompe el handshake). La pareja debe documentar versión servidor/Edge y no declarar RF-6 completo si el servidor no emite secciones.
- JWT: claims adicionales `sectionIds` y `userRole`; tokens anteriores sin claims se interpretan como sin secciones y con el fallback de rol del servidor (`CUSTOMER_ADMIN`), compatible.
- Sin cambios de marca pública; conservar cabeceras SPDX y `license:check`.

## 4. Estrategia de pruebas y validación

### 4.1 Backend

- Unitarias DAO: `SectionAssignmentServiceTest`, `SectionServiceImplTest`, `SectionDataValidatorTest` y tests de sección en validadores de asset/device/entity-view/user/dashboard/edge.
- Controlador/servicio: `SectionControllerUnitTest` (permisos tenant/customer, inmutabilidad de customer, paginación, árbol), tests de `UserRolePermissionService`/`CustomerUserPermissions`/query/JWT con `sectionIds` y `userRole` (capabilities mínimas D1), y tests de relaciones por sección (D4: misma sección, ancestro→descendiente, descendiente→ancestro, hermanas).
- Integración Spring/PostgreSQL: `SectionBlackBoxTest` (CRUD, subsección, mover padre, ciclo, borrado hoja/con hijas), `SectionScopedAccessBlackBoxTest` (padre/hija/hermanas/multisección, listados y detalle, dashboards, usuarios), `EdgeSectionScopeServiceTest`, test de filtro de sync y pruebas de relaciones `TC-SEC-24..27`/`SEC-BB-080..083`.
- Comandos base Edge:
  - `mvn -B -ntp clean install -DskipTests -Dpkg.skip=true`
  - `mvn -B -ntp -pl dao -am test -Dtest='Section*,AssetDataValidatorTest,DeviceDataValidatorTest,EntityViewDataValidatorTest,UserDataValidatorTest,DashboardDataValidatorTest,EdgeDataValidatorTest'`
  - `mvn -B -ntp -pl application -am test -Dskip.ui.build=true -Dedges.rpc.port=0 -Dtest='Section*,EdgeSectionScopeServiceTest,EdgeGrpcSessionSectionFilterTest,...'`
  - ajustar los selectores según los nombres reales de clases en Edge y la disponibilidad de PostgreSQL de test; registrar en `tasks.md` comandos, recuentos y omisiones.
- Instalación/upgrade SQL: prueba de esquema limpio (`schema-entities.sql` + `schema-entities-idx.sql`) y actualización de una base con esquema base de 001 (`upgrade/basic/schema_update.sql`) con `edge` existente y datos ficticios; verificar tablas/columnas/índices y arranque.

### 4.2 Frontend

Edge no tiene runner Angular (`*.spec.ts`) configurado en `ui-ngx`; las specs Jasmine del servidor no se ejecutan tal cual. Estrategia:

- `tsc --noEmit -p ui-ngx/src/tsconfig.app.json` (o `ui-ngx/tsconfig.json`), `yarn lint` y `yarn build:prod` desde `ui-ngx/`.
- Pruebas Node para funciones puras de `section.model.ts` (como `ui-ngx/test/branding.test.mjs`/`scada-symbol.browser.mjs`): portar los casos de `section.model.spec.ts` y de conflicto de selección a un test `.mjs` con `node --test --experimental-strip-types` o un módulo JS equivalente.
- Arnés Playwright sobre bundle de producción con API simulada (patrón de `branding.browser.mjs`) para verificar: gestor de secciones (árbol, alta hija, cambio de padre excluyendo descendientes, borrado bloqueado con hijas), jerarquía filtrada para customer user, selectores de entidades con opciones en conflicto deshabilitadas, diálogo de secciones de dashboard, textos i18n accesibles y ausencia de errores de consola.
- Si se decide portar las specs Angular, añadir primero runner de tests al proyecto como tarea separada y documentar la decisión; no declarar `yarn test` como existente.

### 4.3 Aceptación Edge (dos clientes y dos Edge, desconexión y convergencia)

Procedimiento reproducible sobre instancias y datos ficticios, sin modificar el Compose ni datos del servidor de referencia:

1. Partir de una pareja versionada explícita: Server con el contrato de secciones D2 (revisión/imagen registrada) y Edge con el DEB de la revisión bajo prueba (SHA-256 registrado).
2. Crear dos clientes (`C1`, `C2`), un Edge por cliente (`E1`→`C1`, `E2`→`C2`) y, si aplica, Edge con `sectionId` en secciones distintas; registrar UUIDs ficticios.
3. Con ambos Edge desconectados (cortar RPC sin borrar datos):
   - en `C1` (Cloud): crear secciones raíz/hijas/nietas, cambiar el padre de una sección, borrar una hoja y añadir entidades en secciones distintas;
   - en `E2` (Edge local desconectado): crear secciones propias, cambiar un padre y borrar una hoja; en `C2` crear un árbol distinto con nombres/IDs propios y verificar que `E1` no recibe nada de `C2`;
   - intentar en ambos extremos un borrado con hijas (debe rechazarse) y relaciones no válidas (descendiente→ancestro, hermanas) frente a las permitidas (misma sección, ancestro→descendiente);
   - opcionalmente forzar un conflicto sobre la misma sección en Cloud y Edge y comprobar la política LWW/tombstone acordada.
4. Reconectar ambos Edge y esperar sync completa + eventos pendientes en ambos sentidos:
   - `E1` muestra exactamente el árbol vigente de `C1` y ninguna sección de `C2`; `E2` y `C2` convergen con los cambios locales de `E2` y los de Cloud; el segundo Edge del mismo customer converge al mismo árbol (si se configura así);
   - sin duplicados por UUID, sin secciones huérfanas, con el nuevo padre aplicado y la hoja borrada ausente tanto en Cloud como en los Edge;
   - los listados/detalle de entidades en cada Edge respetan el scope de `sectionId`/secciones y los usuarios de sección ven su subárbol;
   - repetir la reconexión/eventos duplicados/tardíos y comprobar idempotencia y que un borrado no resucita.
5. Registrar en `tasks.md`: revisión/imagen Server, revisión/DEB Edge y SHA-256, datos ficticios, comandos/consultas de comprobación, resultado por RF y cualquier exclusión aprobada.

## 5. Cobertura de RF

| Parte del plan | RF que cubre |
|---|---|
| Modelo, DDL, repositorio y validadores de secciones | RF-1, RF-2, RF-3, RF-5 |
| `SectionController` + controladores de entidades/dashboards/usuarios | RF-1, RF-2, RF-3, RF-5 |
| `SectionAssignmentService`, `CustomerUserPermissions`, `DefaultEntityQuery*`, JWT y capabilities mínimas | RF-4, RF-5 |
| Validación de relaciones por sección (D4) | RF-5 (alcance adicional confirmado) |
| `EdgeSectionScopeService`, filtros de sync y `edge.sectionId` | RF-6 |
| Contrato `SectionUpdateMsg`, `SectionCloudProcessor` y `SectionEdgeProcessor` bidireccional | RF-6, aceptación Edge |
| UI gestor/jerarquía/formularios/i18n | RF-1, RF-2, RF-3, RF-4, RF-5 |
| Pruebas backend/frontend e instalación/upgrade | RF-1..RF-6 |
| Aceptación dos clientes/dos Edge offline | RF-6 y aceptación adicional Edge |

## 6. Riesgos

- **D2/D3 (bidireccional)**: exige cambios coordinados en Server y una política de conflicto/tombstone robusta; sin la imagen de Server con el contrato no se puede cerrar la aceptación real y no debe simularse solo con pruebas unitarias.
- **D1 (capabilities mínimas)**: el subconjunto portado debe ser coherente con los checks de backend/UI sin arrastrar reporting/scheduler de 004; cubrir con tests negativos los roles no administradores y no afirmar que 004 queda validada.
- **Esquema Edge**: la FK de `user_section` a `nf_user` del servidor no es válida en Edge (`tb_user`); el upgrade de bases existentes no ejecuta `schema-entities.sql`.
- **Eventos y duplicados**: reenvío de altas/ediciones durante reconexión debe ser idempotente por UUID; borrados con hijas ya bloqueados en Cloud pero el Edge debe converger sin dejar huérfanos.
- **Fugas de ámbito**: un Edge nunca debe recibir secciones de otro customer; un usuario de sección no debe ver padre/hermanas; validar también por API directa, no solo UI.
- **Instrumentación frontend**: Edge no tiene runner Angular; no presentar `tsc`/`lint` como pruebas de comportamiento, usar arnés Node/Playwright real.
- **Compatibilidad de despliegue**: mantener intactos el Compose y el servidor de referencia; toda prueba real debe usar contenedores/bases desechables y datos ficticios, sin publicar puertos fuera de la red de prueba.
