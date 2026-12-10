# Resumen de actualizacion Edge

> Licencia compartida: este contenido se distribuye bajo Apache-2.0 como trabajo derivado de NodeForIA y extendido por NodeForIA.

## Objetivo

Consolidar las tareas realizadas hasta el momento en el servidor NodeForIA que afectan a la actualizacion del proyecto Edge, y dejar claro que trabajo esta completado, que queda parcial, que riesgos siguen abiertos y cual deberia ser la siguiente fase.

Este documento no sustituye el historico cronologico. Resume la informacion ya registrada en `documentation/debug/nodeforia/HISTORICO_CAMBIOS_PROYECTO_ES.md`, `documentation/debug/nodeforia/edge-prompts/`, los planes black-box de secciones y la documentacion NodeForIA relacionada.

## Fuentes revisadas

- `documentation/debug/nodeforia/HISTORICO_CAMBIOS_PROYECTO_ES.md`
- `documentation/debug/nodeforia/edge-prompts/README.md`
- `documentation/debug/nodeforia/edge-prompts/EDGE_HANDOFF_ES.md`
- `documentation/debug/nodeforia/edge-prompts/01-prompt-maestro-edge.md`
- `documentation/debug/nodeforia/edge-prompts/02-compatibilidad-y-rebranding-edge.md`
- `documentation/debug/nodeforia/edge-prompts/03-backend-secciones-sync-edge.md`
- `documentation/debug/nodeforia/edge-prompts/04-frontend-secciones-ui-edge.md`
- `documentation/debug/nodeforia/edge-prompts/05-permisos-scope-edge.md`
- `documentation/debug/nodeforia/edge-prompts/06-tests-aceptacion-edge.md`
- `documentation/debug/nodeforia/PLAN_PRUEBAS_BLACKBOX_SECCIONES_JERARQUICAS_ES.md`
- `documentation/debug/nodeforia/SECTIONS_BLACKBOX_TESTS.md`
- `documentation/debug/nodeforia/AUDITORIA_ESTRUCTURA_LIMPIEZA_ES.md`
- `documentation/debug/nodeforia/ARTEFACTOS_GENERADOS_LIMPIEZA_ES.md`
- `documentation/debug/nodeforia/AGENT_SKILLS_ES.md`

## Estado ejecutivo

El servidor NodeForIA ya contiene trabajo relevante para que Edge pueda alinearse con las mejoras del fork, especialmente en secciones jerarquicas, permisos por alcance, sincronizacion Edge y estabilidad de pruebas.

La conclusion principal de la documentacion Edge existente es estable: no se debe asumir que el repo Edge ya implementa lo mismo que el servidor. La primera fase en Edge debe ser comparar servidor actual contra Edge actual y portar las mejoras ya cerradas en servidor antes de disenar comportamiento nuevo.

## Tareas completadas

### 1) Base backend de secciones jerarquicas

Estado: completado en servidor.

Entradas relacionadas:

- `41) Inicio de implementacion de jerarquias Section (DB + backend base) (2026-03-13)`
- `49) Correccion de ruta de paquete en prueba de SectionServiceImpl (2026-03-13)`
- `50) Pruebas blackbox para gestion de secciones jerarquicas (2026-03-14)`

Trabajo realizado:

- Nuevo modelo `Section` y `SectionId`.
- Nueva tabla SQL `section` con `parent_section_id` y relacion con `customer`.
- DAO, repository JPA, servicio y validadores de secciones.
- API REST para crear, editar, leer, listar, consultar arbol y eliminar secciones.
- Pruebas black-box de API real para creacion, edicion, reubicacion, borrado y prevencion de ciclos.

Archivos representativos:

- `common/data/src/main/java/tech/nodeforia/server/common/data/id/SectionId.java`
- `common/data/src/main/java/tech/nodeforia/server/common/data/section/Section.java`
- `dao/src/main/java/tech/nodeforia/server/dao/section/SectionAssignmentService.java`
- `application/src/main/java/tech/nodeforia/server/controller/SectionController.java`
- `application/src/test/java/tech/nodeforia/server/controller/SectionBlackBoxTest.java`

Impacto para Edge:

- Edge debe portar o consumir este modelo si necesita sincronizar entidades bajo secciones.
- La jerarquia por customer es la base para calcular scope de sync y permisos.

### 2) Scope Edge por secciones

Estado: completado en servidor.

Entradas relacionadas:

- `43) Endurecimiento incremental Edge por scope de secciones (2026-03-13)`
- `44) Filtro de sync inicial Edge para backlog migrado (2026-03-13)`
- `46) Cobertura unitaria para scope Edge y controlador de secciones (2026-03-13)`
- `47) Plan blackbox E2E y ampliacion de pruebas automaticas para secciones jerarquicas (2026-03-13)`

Trabajo realizado:

- Se agrego `EdgeSectionScopeService` para resolver alcance jerarquico de secciones de un Edge origen.
- Se filtro la propagacion incremental en `BaseEdgeProcessor`.
- Se filtro el backlog inicial durante `GeneralEdgeEventFetcher` dentro de `EdgeGrpcSession`.
- Se preservo compatibilidad: edges sin `sectionId` mantienen el comportamiento historico.
- Se preservaron eventos destructivos para convergencia de estado aunque el recurso ya no este dentro del alcance.
- Se agregaron tests unitarios y de filtrado para scope Edge.

Archivos representativos:

- `application/src/main/java/tech/nodeforia/server/service/edge/EdgeSectionScopeService.java`
- `application/src/main/java/tech/nodeforia/server/service/edge/rpc/processor/BaseEdgeProcessor.java`
- `application/src/main/java/tech/nodeforia/server/service/edge/rpc/EdgeGrpcSession.java`
- `application/src/test/java/tech/nodeforia/server/service/edge/EdgeSectionScopeServiceTest.java`
- `application/src/test/java/tech/nodeforia/server/service/edge/rpc/EdgeGrpcSessionSectionFilterTest.java`

Impacto para Edge:

- Edge debe alinearse con el filtro de alcance por subtree.
- La sincronizacion no debe exponer entidades fuera de scope.
- Los eventos destructivos deben seguir procesandose para evitar estado obsoleto.

### 3) UI de secciones y permisos visuales

Estado: completado en servidor.

Entradas relacionadas:

- `41) Ajuste de navegacion y gestor UI de secciones (2026-03-13)`
- `42) Endurecimiento de permisos visuales en secciones del customer (2026-03-13)`
- `45) Correccion de headers de licencia SCSS para build UI (2026-03-13)`
- `47) Plan blackbox E2E y ampliacion de pruebas automaticas para secciones jerarquicas (2026-03-13)`

Trabajo realizado:

- Ruta Angular `customers/:customerId/sections` corregida.
- Gestor de secciones reforzado para limpiar seleccion huerfana tras recargas.
- Acciones de edicion ocultas para `CUSTOMER_USER` en modo solo lectura.
- Guardas defensivas para evitar mutaciones desde UI fuera del flujo normal.
- Specs Angular para servicio y componentes de secciones.

Archivos representativos:

- `ui-ngx/src/app/modules/home/pages/customer/customer-routing.module.ts`
- `ui-ngx/src/app/modules/home/pages/customer/customer-sections-manager.component.ts`
- `ui-ngx/src/app/modules/home/pages/customer/customer-sections-manager.component.html`
- `ui-ngx/src/app/modules/home/pages/customer/section.component.ts`
- `ui-ngx/src/app/modules/home/pages/customer/section.component.html`

Impacto para Edge:

- La UI Edge debe comparar formularios, rutas, listados, menus, acciones y estados de permisos contra la UX del servidor.
- El prompt `04-frontend-secciones-ui-edge.md` establece que la prioridad es igualar Edge con la UX ya cerrada en servidor.

### 4) Permisos, roles y acceso por secciones

Estado: completado en servidor para las correcciones documentadas; requiere comparacion explicita contra Edge.

Entradas relacionadas:

- `71) Base del nuevo modelo de roles funcionales y rule chains de sistema (2026-04-11)`
- `78) Correccion de validaciones backend tras la primera ejecucion completa de tests de application (2026-04-11)`
- `79) Normalizacion del tenant efectivo en validacion de usuarios (2026-04-11)`
- `80) Resolucion explicita del customer al crear customer users desde Tenant Admin (2026-04-11)`
- `81) Correccion del tenant admin usado por SectionScopedAccessBlackBoxTest (2026-04-12)`
- `82) Ajuste async del test de atributos en SectionScopedAccessBlackBoxTest (2026-04-12)`
- `83) Restauracion de la validacion explicita para usuarios sin tenant en DAO (2026-04-12)`
- `103) Cobertura black-box para roles funcionales de usuario`

Trabajo realizado:

- Nuevo modelo de roles funcionales y capacidades por rol.
- Ajustes en permisos para separar `Authority` de permisos funcionales.
- Correcciones de validacion al crear usuarios customer desde tenant admin.
- Endurecimiento de `SectionScopedAccessBlackBoxTest`.
- Cobertura black-box para roles funcionales y roles base.

Archivos representativos:

- `application/src/main/java/tech/nodeforia/server/service/security/permission/CustomerUserPermissions.java`
- `application/src/main/java/tech/nodeforia/server/service/security/permission/TenantAdminPermissions.java`
- `application/src/main/java/tech/nodeforia/server/controller/UserController.java`
- `dao/src/main/java/tech/nodeforia/server/dao/service/validator/UserDataValidator.java`
- `application/src/test/java/tech/nodeforia/server/controller/SectionScopedAccessBlackBoxTest.java`
- `msa/black-box-tests/src/test/java/tech/nodeforia/server/msa/connectivity/UserRolesBlackBoxTest.java`

Impacto para Edge:

- Edge debe validar que sus endpoints y sync respetan las mismas reglas de scope.
- El prompt `05-permisos-scope-edge.md` define casos obligatorios: padre ve hijos, hija no ve padre, hermanas aisladas, union de subarboles directos, entidades multiseccion y dashboards con asignaciones correctas.

### 5) Estabilidad de tests Edge y sync

Estado: completado en servidor para las incidencias registradas.

Entradas relacionadas:

- `8) Ajuste de robustez en Edge tests (2026-03-09)`
- `46) Reparacion de fallos edge y alineacion de tests con el comportamiento real de sincronizacion (2026-03-21)`
- `47) Reparacion de tests dirigidos edge, websocket y proto-timeseries SQL/NoSQL (2026-03-22)`
- `87) Aislamiento del datasource de AssetProfileEdgeTest para evitar puerto JDBC stale en contexto edge (2026-04-14)`
- `94) Estabilizacion de EdgeTest frente al update inicial syncInProgress=false en websocket (2026-04-15)`
- `96) Flexibilizacion del conteo de notificaciones edge en recursos y datasource dedicado para tests CoAP de application (2026-04-15)`
- `97) Correccion del query string en URLs jdbc:tc de tests de application`

Trabajo realizado:

- Se corrigio `edge_active_attribute_view` para incluir `section_id`.
- Tests Edge alineados con sincronizacion real por fetch durante `sync`.
- Esperas y latches endurecidos para evitar falsos negativos por timing.
- Datasources `jdbc:tc` aislados para contextos Edge/web.
- Conteo de notificaciones Edge flexibilizado cuando el minimo funcional se cumple.

Validaciones documentadas:

- `EdgeGrpcSessionSectionFilterTest` en verde.
- `NotificationEdgeTest` en verde.
- `OAuth2EdgeTest` en verde.
- `QueueEdgeTest` en verde.
- `TenantProfileEdgeTest` en verde.
- `AdminSettingsEdgeTest` en verde via `sync`.
- `EdgeTest.testSyncEdge_attributeUpdated` deja de depender del primer update websocket.

Impacto para Edge:

- El repo Edge debe usar estas correcciones como referencia al portar tests y comportamiento.
- Las pruebas deben validar transiciones y estado final, no orden exacto de eventos asincronos.

### 6) Infraestructura black-box y Docker necesaria para validar Edge

Estado: completado en servidor para varias capas de infraestructura; hay un pendiente de naming heredado.

Entradas relacionadas:

- `61) Compatibilidad WSL con docker compose en black-box tests (2026-03-25)`
- `62) Sustitucion del balanceador privado en black-box tests por HAProxy publico (2026-03-25)`
- `63) Correccion del arranque de EDQS en black-box tests y microservicio Docker (2026-03-25)`
- `64) Alivio del arranque del stack black-box para recuperar la API antes del timeout (2026-03-25)`
- `65) Arranque de nf-node con classpath explotado (2026-03-25)`
- `66) Black-box local con una sola replica por servicio duplicado (2026-03-25)`
- `67) Aumento de heap para nf-core1 y nf-rule-engine1 en black-box local (2026-03-25)`
- `68) Black-box tests sin publicar el puerto local de Valkey`
- `69) Reintento idempotente al borrar tenants en JavaRestClientTest`
- `70) Reparacion del arranque de microservicios black-box y estabilizacion de MqttNodeTest (2026-03-26)`
- `104) Eliminacion de dependencias docker-info rotas en black-box-tests`
- `105) Retirada de la suite black-box provisional sobre borrado de usuarios`

Trabajo realizado:

- Compatibilidad WSL con `docker compose`.
- Duplicacion temporal de recursos Docker `tb-*` hacia rutas `nf-*`.
- Sustitucion de HAProxy privado por imagen publica.
- Correcciones de arranque de EDQS, transportes y `vc-executor`.
- Reduccion de replicas y ajuste de memoria para estabilizar readiness.
- Eliminacion de dependencias `docker-info` rotas en `msa/black-box-tests`.
- Suite black-box validada en verde en una fase con `58` tests, `0` fallos y `0` errores.

Impacto para Edge:

- La validacion futura de Edge depende de esta infraestructura para ejecutar casos end-to-end.
- Las rutas `tb-*` heredadas en Docker/black-box son funcionales y no deben eliminarse como basura.

### 7) Documentacion operativa Edge

Estado: completado en servidor como base de traspaso.

Entradas relacionadas:

- `69) Auditoria de estructura y limpieza de artefactos locales (2026-05-13)`
- `70) Aplicacion de mejoras de auditoria documental y estructura Edge (2026-05-13)`

Trabajo realizado:

- `promp-edge/` se movio a `documentation/debug/nodeforia/edge-prompts/`.
- `documentation/debug/nodeforia/README.md` se reorganizo por areas.
- `documentation/debug/nodeforia/AGENT_SKILLS_ES.md` documenta la relacion entre `skills/` versionado y `.agents/skills/` activo.
- `documentation/debug/nodeforia/ARTEFACTOS_GENERADOS_LIMPIEZA_ES.md` advierte sobre artefactos black-box y rutas heredadas funcionales.
- `EDGE_HANDOFF_ES.md` deja un prompt listo para abrir el repo Edge tomando este servidor como referencia.

Impacto para Edge:

- Existe una base documental lista para iniciar el trabajo en el repositorio Edge.
- Los prompts obligan a comparar servidor actual contra Edge actual antes de tocar codigo.

## Tareas parcialmente completadas o no verificadas como cierre total

### Portado real al repositorio Edge

Estado: pendiente o no documentado en este repositorio.

No se encontro evidencia en los documentos revisados de que el repositorio Edge externo ya haya portado todas las mejoras del servidor. La documentacion actual indica lo contrario como premisa operativa: Edge puede seguir mas cerca de ThingsBoard que del servidor NodeForIA actual.

### Verificacion completa de paridad servidor vs Edge

Estado: pendiente.

Los prompts definen matrices de brecha, impacto Cloud vs Edge, archivos Edge a tocar y tests necesarios, pero este documento no encuentra una matriz cerrada de paridad real contra un checkout Edge.

### Validaciones con resultado esperado, no necesariamente verde registrado

Estado: parcial.

Algunas entradas del historico registran resultado esperado en vez de validacion cerrada. Casos detectados:

- `67) Aumento de heap para nf-core1 y nf-rule-engine1`: documenta el resultado esperado de reducir la ventana de `503`, pero no registra una ejecucion verde explicita en esa entrada.
- `80) Resolucion explicita del customer al crear customer users desde Tenant Admin`: indica que `SectionScopedAccessBlackBoxTest` deberia dejar de caer; la validacion queda reforzada por entradas posteriores.
- `97) Correccion del query string en URLs jdbc:tc`: expresa que se espera un arranque mas estable.

## Pendientes y riesgos abiertos

### Riesgos funcionales Edge

- Edge puede no tener aun el modelo de secciones, multiasignacion y reglas de scope implementadas como el servidor.
- La sincronizacion Cloud <-> Edge podria exponer entidades fuera de scope si no replica `EdgeSectionScopeService` y los filtros de `BaseEdgeProcessor`/`EdgeGrpcSession`.
- El filtrado no debe romper eventos destructivos, porque esos eventos son necesarios para convergencia.
- Los dashboards deben respetar `sectionAssignments`; assets, devices, entity views y users deben respetar `sectionIds`.

### Riesgos de permisos

- Un usuario de seccion hija no debe ver recursos del padre.
- Ramas hermanas deben permanecer aisladas.
- Usuarios con varias secciones deben ver la union de sus subarboles directos.
- El backend debe denegar accesos fuera de scope aunque el frontend sea burlado.

### Riesgos frontend

- La UI Edge puede no reflejar campos, menus, filtros o acciones ya presentes en el servidor.
- Las pantallas Edge deben revisar estados de carga, vacio y error, no solo formularios felices.

### Riesgos de branding y compatibilidad

- Edge puede conservar restos visibles o tecnicos de ThingsBoard.
- Debe distinguirse branding visible de nombres tecnicos internos.
- Al abrir y guardar un SVG existente, conservar sin cambios el prefijo y la URI de namespace declarados en el documento: ambos son metadatos técnicos, no marca visible.

### Riesgos Docker/black-box

- `docker/tb-*` y nombres internos `tb*` siguen siendo funcionales para black-box y generacion de rutas `nf-*`.
- Renombrar esos elementos requiere tarea dedicada y validacion black-box completa.
- Las suites black-box dependen de Docker, imagenes locales y recursos suficientes de CPU/memoria.

## Recomendaciones para la siguiente fase Edge

1. Abrir el repo Edge con el prompt de `documentation/debug/nodeforia/edge-prompts/EDGE_HANDOFF_ES.md`.
2. Crear una matriz real `servidor actual vs Edge actual` antes de implementar.
3. Empezar por backend y contratos:
   - modelo de secciones
   - `sectionIds` / `sectionAssignments`
   - `sectionId` en Edge
   - proto/gRPC si aplica
4. Portar reglas de permisos y scope:
   - subtree descendente
   - bloqueo de ancestros
   - aislamiento de hermanas
   - union de subarboles directos
5. Portar sincronizacion Edge:
   - filtros incrementales
   - filtros de backlog inicial
   - eventos destructivos siempre procesables
6. Portar UI Edge:
   - formularios y listados
   - gestor/arbol de secciones
   - visibilidad de acciones por rol
   - traducciones y navegacion
7. Portar tests y validacion:
   - unitarios de scope
   - tests de processors/fetchers
   - tests de controllers y validadores
   - black-box de secciones y sync Edge
8. No abordar renombrados `tb*` en Docker/black-box junto con el portado funcional; hacerlo en una tarea separada.

## Criterios de aceptacion para cerrar la actualizacion Edge

La actualizacion Edge deberia considerarse cerrada solo cuando exista evidencia de:

- matriz de brecha servidor vs Edge completada
- modelo de datos y contratos alineados
- permisos de secciones equivalentes al servidor
- sync Cloud <-> Edge filtrado por scope sin fuga de entidades
- eventos destructivos preservados para convergencia
- UI Edge alineada con UX del servidor
- branding visible revisado y sin restos no intencionados
- unitarios e integracion Edge en verde
- black-box relevante en verde o bloqueo documentado con causa ambiental
- documentacion Edge actualizada si cambian contratos, permisos, sync o comportamiento

## Inferencias usadas

- Las tareas de infraestructura black-box impactan Edge de forma indirecta porque estabilizan el entorno donde se validan servicios MSA, sync y flujos end-to-end.
- Las correcciones de `SectionScopedAccessBlackBoxTest` impactan la actualizacion Edge en la medida en que consolidan reglas de secciones, permisos y scope que Edge debe replicar.
- No se encontro en este repositorio evidencia documental suficiente para afirmar que el repo Edge externo ya este actualizado; por tanto se mantiene como pendiente de verificacion.
