# Contraste servidor ↔ Edge — Spec 002 Secciones de cliente

Fecha: 2026-12-22.

Referencias contrastadas:

- **NodeForIA Server**: checkout `/home/diego_wsl_dvelop/github/platformIoTServer`, rama `develop`, revisión `ef8291306` (`0.7.2-DEV`). No se ha modificado.
- **NodeForIA Edge**: revisión `9280e2514a`, rama `001-base-fork-rebranding`. No se ha modificado código de aplicación.
- **Commits relevantes del servidor**:
  - `ab87fe7e8` — rebranding inicial e implementación de secciones (modelo, DAO, REST, UI, scope Edge y pruebas base).
  - `0de51a5bc` — roles funcionales, capacidades, JWT con `sectionIds`, filtrado de consultas, permisos de secciones y endurecimiento del scope Edge.
  - `b1c44a548` — alcance de secciones por customer, inmutabilidad de `customerId`, permisos de gestión y revocación de sesiones al cambiar secciones.
  - `3d628988d` — alineación de tipos `Set<SectionId>` en controladores.
  - `f36c412b0`, `a3cb8cbe7` — rebranding/licencias sin cambios funcionales de secciones.

## 1. Resumen ejecutivo

El servidor tiene la funcionalidad 002 completa para **entidad `Section`**, asignaciones multisección, permisos de visibilidad por subárbol, validación de conflictos y UI de gestión/jerarquía. Edge no tiene nada de 002: no existen `Section`, `SectionId`, tablas, DAO, controlador, servicios de asignación, filtros de consulta, UI ni pruebas.

Hay tres brechas que deben resolverse antes de implementar en Edge:

1. **Permisos/capabilities**: el servidor actual decide la gestión de secciones y las escrituras de entidades con `UserRoleCapability` (`MANAGE_SECTIONS`, `MANAGE_CUSTOMER_ENTITIES`, `MANAGE_DASHBOARDS`, `MANAGE_CUSTOMER_USERS`). Edge no tiene spec 004 implementada: no existen `UserRole`, `UserRoleCapability` ni `UserRolePermissionService`. Portar 002 sin decidir esto deja el comportamiento de cliente a medias o arrastra media spec 004.
2. **Replicación del árbol a Edge**: el servidor **no** sincroniza entidades `Section` ni tiene `EdgeEventType.SECTION`, mensaje protobuf, fetcher ni processor de secciones. Su RF-6 actual es parcial: `Edge.sectionId`, filtrado de scope para autorización de dispositivos/cambios pendientes, propagación entre Edge y filtro de sync general, más selector de sección en el formulario Edge. La aceptación adicional de Edge (dos clientes y dos Edge, altas/cambios de padre/bajas durante desconexión y convergencia del árbol al reconectar) **no se puede cumplir** con el servidor `0.7.2-DEV` tal cual: hace falta un contrato de sincronización de secciones que el servidor debe emitir.
3. **Edge-origen y relaciones**: el servidor no implementa las restricciones de relaciones por sección que aparecen en su documentación black-box (`TC-SEC-24..27`, `SEC-BB-080..083`); no forman parte de RF-1..RF-6 y no tienen código en servidor.

## 2. Inventario de cambios del servidor por capa

### 2.1 Modelo compartido (`common/data`, `common/dao-api`)

| Archivo/símbolo | Cambio y contrato | Edge actual |
|---|---|---|
| `common/data/.../section/Section.java` | Nueva entidad `Section extends BaseData<SectionId> implements HasTenantId, HasCustomerId, HasName`; campos `tenantId`, `customerId`, `parentSectionId`, `name` (`@NoXss`, `@Length`), `additionalInfo` (`JsonNode`); constructores vacío, por id y copia. | Ausente. |
| `common/data/.../id/SectionId.java` | Nuevo `SectionId extends UUIDBased` con `@JsonCreator` sobre `"id"` y `fromString(String)`. No añade `EntityType` ni número proto. | Ausente. |
| `common/data/.../permission/SectionPermissionContext.java` | `ThreadLocal<Set<UUID>>` con `setScopedSectionIds`, `getScopedSectionIds`, `clear`; lo usa `DefaultEntityQueryService` y lo lee `DefaultEntityQueryRepository`. | Ausente. |
| `common/data/.../DashboardSectionAssignment.java` | Nuevo DTO `customerId` + `Set<SectionId> sectionIds` (en `3d628988d` queda como `Set`). | Ausente. |
| `Asset.java`, `Device.java`, `EntityView.java`, `User.java` | Campo `Set<SectionId> sectionIds = new LinkedHashSet<>()`; copia en constructores copia/`update*`; getter/setter que normaliza a `LinkedHashSet`; `toString` en `Asset`/`User`. | Ausente en los cuatro modelos. |
| `DashboardInfo.java` | Campo `List<DashboardSectionAssignment> sectionAssignments`; copia profunda en constructor copia; `removeCustomer` elimina la asignación de ese customer; `equals/hashCode/toString`. `Dashboard` hereda el campo. | Ausente. |
| `edge/Edge.java` | Campo `SectionId sectionId` con getter/setter y copia en constructores. | Ausente. |
| `common/dao-api/.../dao/section/SectionService.java` | Interfaz: `saveSection`, `findSectionById`, `deleteSectionById`, `findByTenantIdAndCustomerId(PageLink)`, `findTreeByTenantIdAndCustomerId`. | Ausente. |

**Nota de contrato**: el servidor no añadió `EntityType.SECTION` ni un número proto de entidad. El frontend sí tiene `EntityType.SECTION` propio. Cualquier sincronización de secciones debe definir un contrato nuevo y no asumir que `EntityType`/`SectionId` ya lo cubren.

### 2.2 Esquema SQL y JPA (`dao`)

`dao/src/main/resources/sql/schema-entities.sql` añade:

- Tabla `section`: `id uuid PK`, `created_time bigint`, `tenant_id uuid`, `customer_id uuid`, `parent_section_id uuid`, `name varchar(255)`, `search_text varchar(255)`, `additional_info varchar`; FK `parent_section_id → section(id) ON DELETE CASCADE`; FK `customer_id → customer(id) ON DELETE CASCADE`.
- Tablas de unión:
  - `asset_section(asset_id, section_id)` PK compuesta, FK a `asset` y `section` con `ON DELETE CASCADE`.
  - `device_section(device_id, section_id)` ídem con `device`.
  - `entity_view_section(entity_view_id, section_id)` ídem con `entity_view`.
  - `user_section(user_id, section_id)` ídem con `nf_user` en servidor; **en Edge debe referenciar `tb_user`**.
  - `dashboard_section(dashboard_id, customer_id, section_id)` PK de tres columnas, FK a `dashboard`, `customer` y `section` con `ON DELETE CASCADE`.
- Columna `edge.section_id uuid`.

`dao/src/main/resources/sql/schema-entities-idx.sql` añade índices:

- `idx_asset_section_section_id(asset_section.section_id)`
- `idx_device_section_section_id(device_section.section_id)`
- `idx_entity_view_section_section_id(entity_view_section.section_id)`
- `idx_user_section_section_id(user_section.section_id)`
- `idx_section_tenant_customer_parent(section(tenant_id, customer_id, parent_section_id))`
- `idx_section_tenant_customer_search_text(section(tenant_id, customer_id, search_text))`
- `idx_dashboard_section_customer_section(dashboard_section(customer_id, section_id))`
- `idx_edge_tenant_customer_section(edge(tenant_id, customer_id, section_id))`

JPA y constantes:

- Nuevos `SectionEntity` (`.search_text` se calcula como `name.toLowerCase()`, `additional_info` con `JsonConverter`), `DashboardSectionAssignmentEmbeddable` y `ModelConstants` con `SECTION_TABLE_NAME`, `SECTION_*_PROPERTY`, `*_SECTION_TABLE_NAME`, `SECTION_ID_PROPERTY`, `EDGE_SECTION_ID_PROPERTY`.
- `AbstractAssetEntity`, `AbstractDeviceEntity`, `AbstractEntityViewEntity`, `UserEntity`: `@ElementCollection(fetch = EAGER)` sobre su tabla `*_section` con columna `section_id` mapeada a `Set<UUID>`; se copia en constructor y `toData`.
- `AbstractEdgeEntity`: mapea `section_id` a `UUID` y lo devuelve como `SectionId`.
- `DashboardEntity` y `DashboardInfoEntity`: `@ElementCollection(fetch = EAGER)` sobre `dashboard_section` con `Set<DashboardSectionAssignmentEmbeddable>`; agrupan por customer al convertir a `List<DashboardSectionAssignment>`.
- Edge usa `tb_user` en su esquema actual; el resto de tablas conserva los mismos nombres. Edge también necesitará ruta de actualización para instalaciones existentes, no solo `CREATE TABLE` de instalación limpia.

### 2.3 DAO, servicios y validadores (`dao`)

- `SectionRepository` (JPA):
  - `findByTenantIdAndCustomerId` con paginación, `textSearch` nulo o `ilike(s.searchText, concat('%', :searchText, '%'))`.
  - `findTreeByTenantIdAndCustomerId` ordenado por `searchText ASC`.
  - `findByTenantIdAndCustomerIdAndNameAndParent` con comparación exacta de `name` y `parentSectionId` (soporta raíz `NULL`).
- `JpaSectionDao`, `SectionDao` y `SectionServiceImpl`:
  - `saveSection`: valida, exige que el padre exista y sea del mismo customer, y rechaza ciclos recorriendo ancestros (`hasAncestor`, tope 64).
  - `deleteSectionById`: rechaza si hay hijas (`"Section has child sections and cannot be deleted"`); si no, `removeById`.
  - `findSectionById`, `findByTenantIdAndCustomerId`, `findTreeByTenantIdAndCustomerId`.
- `SectionDataValidator`: exige `tenantId`, `customerId`, nombre no vacío, rechaza padre de sí misma, y rechaza nombre duplicado en el mismo nivel padre/customer (`"Section with such name already exists at this hierarchy level!"`). `validateUpdate` rechaza actualizar una sección inexistente.
- `SectionAssignmentService`:
  - `hasDirectSections`, `resolveSectionScopeIds` (valida que cada sección exista en el árbol y devuelve unión de subárboles), `hasScopedAccess` (intersección de scope del usuario/Edge con secciones de la entidad), `hasScopedAssignment` (todas las secciones solicitadas dentro del scope), `validateCustomerSections` (exige customer, existe, mismo customer, sin ancestro y descendiente simultáneos con tope de profundidad 256) y `validateNoAncestorOverlap`.
- Validadores modificados:
  - `AssetDataValidator`: `validateCustomerSections(..., "Asset")`.
  - `DeviceDataValidator`: valida secciones si hay customer; si es dispositivo de tenant sin customer y trae secciones, lanza `"Device sections can be specified only for customer devices!"`.
  - `EntityViewDataValidator`: igual que Device con `"Entity view sections can be specified only for customer entity views!"`.
  - `UserDataValidator`: `SYS_ADMIN` y `TENANT_ADMIN` no pueden tener secciones; `CUSTOMER_USER` valida secciones con `validateCustomerSections(..., "User")` (el servidor también valida rol funcional, no portar esa parte sin decisión de roles).
  - `DashboardDataValidator`: cada `DashboardSectionAssignment` exige customer no nulo, que el dashboard esté asignado a ese customer y valida secciones con `"Dashboard"`.
  - `EdgeDataValidator`: si `edge.sectionId != null`, exige que el Edge tenga customer, que la sección exista y que sea del mismo customer.
- Limpieza al cambiar de customer: `BaseAssetService.assign/unassignAssetToCustomer`, `DeviceServiceImpl.assign/unassignDeviceToCustomer` y `EntityViewServiceImpl.assign/unassignEntityViewFromCustomer` hacen `getSectionIds().clear()` antes de guardar. `DashboardInfo.removeCustomer` elimina la asignación de secciones del customer.
- `DefaultEntityQueryRepository.defaultPermissionQuery` usa `SectionPermissionContext.getScopedSectionIds()` para añadir subconsultas `exists` sobre `asset_section`, `device_section`, `entity_view_section`, `user_section` y `dashboard_section` cuando el consultante es customer con scope de secciones. `DefaultEntityQueryService.executeWithSectionScope` fija/limpia el `ThreadLocal`.

### 2.4 REST, permisos y seguridad (`application`)

- `SectionController` (`/api`):
  - `POST /api/section` — crea/actualiza; `@PreAuthorize` `TENANT_ADMIN` o `CUSTOMER_USER`; fija tenant del usuario; valida que el customer sea accesible y que el `customerId` no cambie al actualizar.
  - `GET /api/section/{sectionId}` — lectura.
  - `DELETE /api/section/{sectionId}` — borrado; en servidor exige capacidad `MANAGE_SECTIONS` y customer propio a un customer user.
  - `GET /api/customer/{customerId}/sections` — paginado (`pageSize`, `page`, `textSearch`, `sortProperty`, `sortOrder`).
  - `GET /api/customer/{customerId}/sections/tree` — lista plana de todas las secciones del customer (el árbol se construye en UI con `parentSectionId`).
  - `checkSectionMutationCustomer`: `TENANT_ADMIN` pasa por `checkCustomerId(READ)`; `CUSTOMER_USER` requiere `MANAGE_SECTIONS` y `currentUser.customerId == customerId`; usa `READ` para el check de customer porque el permiso de mutación lo da la capacidad.
- `AssetController` y `DeviceController`:
  - Si el usuario es `CUSTOMER_USER`, fuerza `customerId` al del usuario.
  - En `CUSTOMER_ADMIN`, permite secciones solicitadas (o fallback a las existentes/del usuario) solo si `hasScopedAssignment` pasa; si no, error de permiso. Otros roles de customer conservan las secciones existentes o heredan las del usuario.
- `EntityViewController`: para `CUSTOMER_USER` fuerza customer y conserva las secciones existentes al editar o asigna las del usuario al crear.
- `DashboardController`:
  - `saveDashboard` para customer user delega en `prepareCustomerDashboard`: exige `MANAGE_DASHBOARDS`, customer propio, dashboard exclusivamente asignado a su customer si se edita, y `hasScopedAssignment` sobre `sectionAssignments`; fija `assignedCustomers` y `sectionAssignments` del propio customer.
  - `PUT /api/dashboard/{dashboardId}/customer/{customerId}/sections` (solo `TENANT_ADMIN`): exige dashboard asignado al customer; reemplaza la asignación de secciones de ese customer dejando las de otros customers; array vacío significa acceso a todas las secciones del customer.
- `UserController`:
  - `saveUser`: para `CUSTOMER_USER` exige `MANAGE_CUSTOMER_USERS`, fija customer, valida secciones solicitadas frente al scope del usuario y usa como fallback las del usuario existente/actual si no se envían. Para `TENANT_ADMIN` valida customer.
  - `validateCustomerManagedUserSections`: solo aplica a `CUSTOMER_ADMIN` con secciones directas.
  - `hasAuthorizationContextChanged`: publica `UserCredentialsInvalidationEvent` si cambian authority, rol, customer o `sectionIds` (Edge ya tiene el evento; sirve para invalidar tokens JWT al cambiar secciones).
  - `JwtTokenFactory`: añade claim `sectionIds` (lista de UUID) al access token y lo reconstruye en `parseAccessJwtToken`; el refresh token no cambia.
- `CustomerUserPermissions`:
  - `customerAssetPermissionChecker`, `customerDevicePermissionChecker`, `customerEntityViewPermissionChecker` pasan por `hasSectionScopedEntityPermission` (mismo tenant/customer y `hasScopedAccess` si el usuario tiene secciones directas).
  - `customerDashboardPermissionChecker` busca la asignación del customer y exige `hasScopedAccess` (lectura) o `hasScopedAssignment` (gestión).
  - `userPermissionChecker` aplica `hasSectionScopedEntityPermission` para la lectura y permisos de gestión por rol/capacidad.
- `EdgeSectionScopeService.isTargetEdgeInScope`:
  - Si el Edge origen no tiene `sectionId`, permite siempre.
  - Si lo tiene, exige que el Edge destino tenga customer y sección, mismo customer, y que la sección del destino pertenezca al subárbol de la sección del origen (calculado con `findTreeByTenantIdAndCustomerId`).
- Cambios de sincronización en servidor:
  - `BaseEdgeProcessor.processActionForAllEdgesByTenantId` y `processNotificationToRelatedEdges` filtran edges destino con `edgeSectionScopeService.isTargetEdgeInScope(tenantId, sourceEdge, edge)`.
  - `EdgeGrpcSession.filterGeneralSyncPageEvents`: si el Edge tiene `sectionId`, en sync general mantiene eventos destructivos, de referencia, `allEdgesRelated`/`EDGE` y sin entityType; para el resto comprueba que la entidad siga relacionada al Edge (`findAllRelatedEdgeIds`).
  - `DefaultEdgePendingChangeService.isDeviceAuthorized`: además de pertenencia/relación al Edge, exige mismo customer y `sectionAssignmentService.hasScopedAccess(tenantId, edge.customerId, [edge.sectionId], device.sectionIds)` cuando el Edge tiene sección.
  - `EdgeExpiredChangeNotificationService.findAuthorizedUser`: para destinatario `CUSTOMER_USER` exige `hasScopedAccess` entre sus secciones y la del Edge.
  - `EdgeEventSourcingListener`: cuando un `Device` cambia sin cambiar customer ni secciones, reconstruye `previous` (incluye campos cambiados) en el body del cambio; al cambiar secciones no aplica esa rama de snapshot incremental.
  - **No existe** en servidor: `EdgeEventType.SECTION`, `CloudEventType.SECTION`, `SectionUpdateMsg` en `common/edge-api/src/main/proto/edge.proto`, `SectionEdgeEventFetcher`, `SectionEdgeProcessor`, `SectionCloudProcessor`, ni envío de secciones en `Edge`/`Customer`/`User` update messages.

### 2.5 Frontend (`ui-ngx`)

Contratos y piezas:

- `core/http/section.service.ts`: `getCustomerSections(customerId, pageLink)` (`/api/customer/{id}/sections` + query), `getCustomerSectionsTree(customerId)`, `getSection(id)`, `saveSection(section)`, `deleteSection(id)`.
- `shared/models/section.model.ts`: interfaz `Section`, constantes/utilitarias puras:
  - `SECTION_TREE_ROOT`
  - `buildSectionHierarchyIndex(sections)` → `{sectionMap, childrenMap}` con hijos ordenados por nombre.
  - `collectSectionDescendantIds(sectionId, childrenMap)`
  - `collectSectionAncestorIds(sectionId, sectionMap)`
  - `collectSectionSelectionConflicts(selectedIds, sections)` → ids en conflicto ancestro/descendiente.
  - `buildSectionSelectOptions(sections, excludeSectionId?, rootLabel?)` → opciones indentadas y exclusión de subárbol.
  - `buildSectionPath(section, sectionMap)`
- `shared/models/id/section-id.ts` + `EntityType.SECTION` (frontend); campos `sectionIds` en `asset.models.ts`, `device.models.ts`, `entity-view.models.ts`, `user.models.ts`; `DashboardSectionAssignment` y `sectionAssignments` en `dashboard.models.ts`; `sectionId` en `edge.models.ts`; `AuthUser.sectionIds?: string[]` en `user.model.ts`.
- `core/http/dashboard.service.ts`: `updateDashboardCustomerSections(dashboardId, customerId, sectionIds)` (`PUT /api/dashboard/{id}/customer/{customerId}/sections`).
- Páginas de customer:
  - `customer-sections-manager.component.ts/.html/.scss/.spec.ts`: ruta `:customerId/sections`; árbol lateral con acciones crear raíz/hija, editar, borrar; tabla paginada `SectionsTableConfigResolver`; selección desde query `selectedSectionId`; recarga por broadcast `sectionSaved`; `readonlyMode` según capacidad `MANAGE_SECTIONS`.
  - `customer-section-hierarchy.component.ts/.html/.scss`: ruta `:customerId/hierarchy` y raíz `/hierarchy`; vista de árbol con contenido agrupado de devices/assets/entityViews/dashboards/users; `resolveVisibleSectionIds` limita a secciones directas + descendientes; nodos raíz visibles; expansión/colapso; enlaces a detalle.
  - `section.component.ts/.html/.scss/.spec.ts`, `section-tabs.component.ts/.html/.scss`, `sections-table-config.resolver.ts`: formulario (nombre, padre excluyendo subárbol, descripción), pestaña con padre/hijos/ruta, tabla con nombre de padre y borrado.
  - `customer-routing.module.ts`: rutas `hierarchy`, `:customerId/hierarchy`, `:customerId/sections`; `customer.module.ts` declaraciones; navegación/menú con `MenuId.hierarchy` visible para customer users con capacidad.
- Formularios y diálogos:
  - `device.component.ts/.html`, `asset.component.ts/.html`, `entity-view.component.ts/.html`, `user.component.ts/.html`: `mat-select multiple` de secciones, opciones cargadas del árbol del customer, opciones en conflicto deshabilitadas con `collectSectionSelectionConflicts`; control habilitado según edición y capacidad; integración en `entityFormValue` como `{id}`.
  - `dashboard-form.component.ts/.html/.spec.ts`: selección de secciones por customer asignado; edición de `sectionAssignments`; para dashboard de customer usa `sectionIds` del formulario y conserva otras asignaciones; para tenant rellena por customer.
  - `manage-dashboard-customers-dialog.component.ts/.html/.spec.ts`: carga árboles por customer, guarda cambios de secciones por `PUT .../sections` serializados y solo de customers modificados; `supportsSectionAssignments`.
  - `edge.component.ts/.html`: selector simple `sectionId` (sección raíz opcional), recarga al cambiar customer, habilitado si está asignado a customer no público.
  - `dashboards-table-config.resolver.ts`: pasa `sectionAssignments` al diálogo de customers y al guardar dashboard.
- i18n: claves `section.*` e `entity.type-section` en todos los recursos de `ui-ngx/src/assets/locale/` (servidor incluye `es_ES`, `en_US` y el resto de idiomas; Edge debe mantener todos y textos accesibles).
- Tests frontend del servidor: `section.model.spec.ts`, `section.service.spec.ts`, `section.component.spec.ts`, `customer-sections-manager.component.spec.ts`, `dashboard-form.component.spec.ts`, `manage-dashboard-customers-dialog.component.spec.ts` (no hay spec de `customer-section-hierarchy`).

### 2.6 Pruebas del servidor

Backend:

- `dao/.../section/SectionAssignmentServiceTest`: subárboles, acceso directo/descendiente, `hasScopedAssignment`, validación de customer y ancestro/descendiente, sección ajena.
- `dao/.../section/SectionServiceImplTest`: padre inexistente, padre de otro customer, ciclo, guardado válido, borrado vacío, rechazo de borrado con hijas, cambio de padre válido.
- `dao/.../validator/SectionDataValidatorTest`: nombre, padre de sí misma, duplicado en mismo nivel, update inexistente.
- Validadores `Asset/Device/EntityView/User/DashboardDataValidatorTest`: delegación de validación de secciones, ausencia de customer, roles no asignables a secciones (servidor).
- `application/.../controller/SectionControllerUnitTest`: alta tenant/customer, cambio de customer prohibido, customer ajeno, delete con capacidad/permiso, paginación y árbol, permisos de mutación.
- `SectionBlackBoxTest` (Spring/PostgreSQL): CRUD, subsección, renombrado, movimiento de padre, rechazo de ciclo, borrado vacío/con hijas.
- `SectionScopedAccessBlackBoxTest`: usuario de hija no lee padre ni atributos, listados filtrados de assets/devices/entity views/dashboards/users, padre lee descendientes, multisección ve unión de ramas sin padre, entidad en dos hermanas visible desde ambas.
- `EdgeSectionScopeServiceTest`, `EdgeGrpcSessionSectionFilterTest`, casos de sección en `DeviceEdgeTest` (cambio de sección invalida cambio pendiente, sync general, etc.).

Comandos de referencia del servidor (no aplican directamente a Edge): `mvn test -pl dao ...`, tests de controller en `application`, `yarn test` en UI y black-box MSA. En Edge se adaptarán a `TEST_FAST.md` y a la infraestructura de Edge (sección 4).

## 3. Brecha exacta Edge ↔ servidor

| Área | Servidor | Edge actual | Acción en Edge |
|---|---|---|---|
| Modelo `Section`/`SectionId` y campos de asignación | Implementado | Ausente | Portar a `common/data` y `common/dao-api`. |
| DDL/JPA y migración de esquema | Implementado (con `nf_user`) | Ausente | Portar adaptando `tb_user` y ruta de upgrade; pruebas de instalación/actualización. |
| DAO/servicio/validadores/asignaciones | Implementado | Ausente | Portar; ajustar validadores de usuario a la ausencia de roles o a la decisión D1. |
| API `/api/section*` y `/customer/{id}/sections*` | Implementado | Ausente | Portar `SectionController`; adaptar permisos según D1. |
| Controladores de entidades y dashboard | Implementado con capacidades | Sin secciones | Portar lógica de secciones y adaptar capacidades; añadir endpoint `PUT .../sections`. |
| Permisos `CustomerUserPermissions` y consultas | Implementado con `UserRolePermissionService` + `SectionAssignmentService` | Sin secciones ni roles | Portar parte de secciones; decidir D1 para las llamadas a capacidades. |
| JWT `sectionIds` y revocación | Implementado | Sin claim ni secciones | Portar claim/parse y evento de invalidación si procede. |
| Scope Edge (`edge.sectionId`, propagación, sync, pendientes) | Implementado/parcial según servicios del servidor | Modelo `Edge` sin `sectionId`; sin filtros | Portar `EdgeSectionScopeService` y filtros adaptados al Edge repo; validar con servidor. |
| Replicación del árbol de secciones a Edge | **No implementada** | No aplica | Define contrato nuevo (D2). Bloqueante para aceptación Edge. |
| Gestión UI, jerarquía, formularios y traducciones | Implementado (con capability UI) | Ausente | Portar componentes/modelos/servicios; adaptar `canManageSections` a D1. |
| Restricciones de relaciones por sección (TC-SEC-24..27) | No implementado | No aplica | Excluir de 002 salvo petición expresa (D4). |

## 4. Decisiones antes de implementar

**Decisiones confirmadas con el usuario el 2026-12-22:** D1 = portar el subconjunto mínimo de roles/capabilities ahora; D2 = contrato `SectionUpdateMsg` nuevo y coordinado en ambos repositorios; D3 = sincronización bidireccional con CRUD local en Edge; D4 = incluir las restricciones de relaciones por sección en 002.

### D1. Permisos y roles en Edge 002

El servidor exige capacidades funcionales en:
- `SectionController`: `MANAGE_SECTIONS` para customer user.
- `AssetController`/`DeviceController`: `CUSTOMER_ADMIN` para editar secciones; `MANAGE_CUSTOMER_ENTITIES` en guardas de dispositivo.
- `DashboardController`: `MANAGE_DASHBOARDS`.
- `UserController`: `MANAGE_CUSTOMER_USERS`.
- `CustomerUserPermissions`/`DefaultEntityQueryService`: `READ_TELEMETRY`/`MANAGE_*` según operación.
- UI: `UserRolePermissionService`/`UserRoleCapability` para `canManageSections`, rutas y menú.

Edge no tiene `UserRole`/`UserRoleCapability`/`UserRolePermissionService` (spec 004 pendiente). Opciones:

- **A**: usar `Authority` existente. `TENANT_ADMIN` gestiona secciones de cualquier customer de su tenant; `CUSTOMER_USER` solo las de su propio customer; la separación operador/viewer/configurador se aplaza a 004.
- **B (elegida)**: portar ya el subconjunto mínimo de roles/capacidades del servidor (`UserRole`, `UserRoleCapability`, `UserRolePermissionService`, `UserRole` en Usuario/JWT/UI) como parte de 002, cubriendo `MANAGE_SECTIONS`, `MANAGE_CUSTOMER_ENTITIES`, `MANAGE_DASHBOARDS`, `MANAGE_CUSTOMER_USERS` y las capabilities de lectura/escritura que consumen `CustomerUserPermissions`/`DefaultEntityQueryService`. El resto de roles/capacidades de 004 no se afirma implementado.
- **C**: permitir secciones a todo `CUSTOMER_USER` en su customer y no restringir lecturas de entidades por `sectionIds` (solo ocultar en UI). Incumple RF-4 en backend.

### D2. Contrato de sincronización de secciones hacia Edge

La aceptación de Edge exige que el árbol converja tras desconexión. El servidor `0.7.2-DEV` no emite eventos de secciones. Opciones:

- **A (elegida)**: contrato aditivo **bidireccional** Cloud↔Edge. Definir en `common/edge-api/src/main/proto/edge.proto` un `SectionUpdateMsg` (`UpdateMsgType`, `idMSB`, `idLSB`, `entity` JSON con `tenantId`, `customerId`, `parentSectionId`, `name`, `additionalInfo`, `version`, `createdTime` y marca/acción de borrado), añadirlo a `DownlinkMsg` y `UplinkMsg` con índices nuevos, y en servidor/Edge:
  - servidor: `EdgeEventType.SECTION`/`CloudEventType.SECTION`, `EdgeEventSourcingListener` para `Section` (alta/modificación/borrado), fetcher de snapshot completo, processor que reenvía a los Edge del customer de la sección (nunca a otro customer), cola offline con los eventos existentes y recepción uplink para secciones creadas/editadas/borradas en Edge; borrado condicionado a hoja;
  - Edge: `CloudEventType.SECTION`/procesador `SectionCloudProcessor` que hace upsert idempotente por UUID/versión y borrado local; `DefaultDownlinkMessageService`/`CloudContextComponent` enrutan el nuevo mensaje; `EdgeEventType.SECTION` para el resto del código compartido; emisión uplink local mediante `CloudEventSourcingListener`/`SectionEdgeProcessor` cuando se modifica una sección en Edge; el sync completo reconstruye el árbol y la reconexión reaplica eventos pendientes sin duplicar (clave UUID/versión);
  - **Dependencia**: requiere cambio coordinado en el repositorio NodeForIA Server (hoy no tiene `EdgeEventType.SECTION` ni `SectionUpdateMsg`). No se toca su Compose ni datos; la aceptación con dos Edge se valida con una revisión/imagen construida con el contrato nuevo y registrada en `tasks.md`.
- **B**: solo Edge local (sin replicación). No cumple RF-6 ni la aceptación de convergencia.

El Edge recibe **todas** las secciones de su customer (el árbol siempre es coherente y el filtrado local de visibilidad se hace por `edge.sectionId`); un cambio de padre no deja referencias colgantes. La sincronización es **bidireccional** y admite altas/cambios de padre/bajas locales durante desconexión; el protocolo necesita versión/orden monotónico y una política LWW determinista para conflictos (documentada en el plan y validada en T6), además de tombstones/barrido completo para que un borrado no resucite por eventos repetidos.

### D3. Alcance de escritura en Edge

**Elegida: bidireccional.** La UI/API local de Edge permite CRUD de secciones incluso sin conexión; los cambios locales se encolan como `CloudEventType.SECTION` y se envían por uplink al reconectar, se aplican en Cloud y desde allí se propagan a los demás Edge del customer. El CRUD local sin propagación queda descartado por divergencia.

### D4. Relaciones por sección

`SECTIONS_BLACKBOX_TESTS.md` y `PLAN_PRUEBAS_BLACKBOX_SECCIONES_JERARQUICAS_ES.md` describen reglas de relaciones entre entidades de secciones (`TC-SEC-24..27`, `SEC-BB-080..083`). El código del servidor no las implementa y no están en RF-1..RF-6. **Decisión confirmada: incluirlas en 002**. Edge deberá implementar y probar la validación de relaciones por sección (misma sección y descendiente permitidas; ascendente y ramas hermanas rechazadas; entidades sin sección mantienen el comportamiento existente) en backend y, si aplica, mostrar el error en UI; el contrato exacto se detalla en el plan (T4b).

## 5. Conclusión

La mayor parte de 002 es un portado directo de modelo, DDL, DAO, validadores, REST, permisos de scope, UI y pruebas, con dos adaptaciones obligatorias: `tb_user` en el esquema Edge y la ausencia de roles/capacidades. La parte que no existe en el servidor es la replicación real del árbol de secciones hacia Edge; sin definir y ejecutar ese contrato (D2), la aceptación Edge de dos clientes/dos Edge con cambios durante desconexión y convergencia no es verificable.
