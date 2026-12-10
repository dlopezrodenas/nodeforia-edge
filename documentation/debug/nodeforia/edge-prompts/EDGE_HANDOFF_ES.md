<!--
Copyright © 2016-2026 The Thingsboard Authors

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
-->

# Handoff Edge ES

Documento de traspaso para abrir el repositorio de Edge y hacer que el agente tome como referencia el trabajo ya implementado en el servidor NodeForIA.

## Objetivo

Cuando trabajes en el repo Edge:
- no asumir que Edge ya está alineado con NodeForIA Server
- tomar el servidor como referencia funcional
- comparar primero `server actual` vs `edge actual`
- implementar primero en Edge las mejoras que ya existen en servidor

## Ruta de referencia del servidor

Servidor NodeForIA de referencia:

```text
/home/diego_wsl_dvelop/github/platformIoTServer
```

## Prompt base para pegar en el repo Edge

```text
Trabaja en este repo Edge, pero toma como referencia funcional el servidor NodeForIA ubicado en:

/home/diego_wsl_dvelop/github/platformIoTServer

Contexto obligatorio:
- Edge sigue todavía más cerca del estado original de ThingsBoard que del servidor NodeForIA actual.
- No asumas que las mejoras del servidor ya existen en Edge.
- La primera fase obligatoria es comparar servidor actual vs Edge actual.
- La prioridad inicial es portar a Edge las mejoras ya implementadas en servidor antes de diseñar cambios nuevos.

Revisa primero:
- /home/diego_wsl_dvelop/github/platformIoTServer/documentation/debug/nodeforia/edge-prompts/README.md
- /home/diego_wsl_dvelop/github/platformIoTServer/documentation/debug/nodeforia/edge-prompts/01-prompt-maestro-edge.md
- /home/diego_wsl_dvelop/github/platformIoTServer/documentation/debug/nodeforia/edge-prompts/02-compatibilidad-y-rebranding-edge.md
- /home/diego_wsl_dvelop/github/platformIoTServer/documentation/debug/nodeforia/edge-prompts/03-backend-secciones-sync-edge.md
- /home/diego_wsl_dvelop/github/platformIoTServer/documentation/debug/nodeforia/edge-prompts/04-frontend-secciones-ui-edge.md
- /home/diego_wsl_dvelop/github/platformIoTServer/documentation/debug/nodeforia/edge-prompts/05-permisos-scope-edge.md
- /home/diego_wsl_dvelop/github/platformIoTServer/documentation/debug/nodeforia/edge-prompts/06-tests-aceptacion-edge.md

Y toma como referencia de implementación ya cerrada en servidor:
- secciones múltiples en assets, devices, entity views, users y dashboards
- permisos por secciones padre/hija/hermanas
- UI de selección de secciones
- jerarquía visible para customer user
- tests unitarios y black-box asociados

Entregables obligatorios:
1. matriz de brecha servidor vs Edge
2. lista de archivos Edge a tocar
3. orden de implementación recomendado
4. riesgos de compatibilidad, branding, permisos y sync
5. tests unitarios, integración y black-box necesarios

No empieces implementando a ciegas. Primero identifica exactamente qué parte ya existe en servidor y aún falta en Edge.
```

## Archivos del servidor que conviene pasar como referencia

### Modelo y datos

- `/home/diego_wsl_dvelop/github/platformIoTServer/common/data/src/main/java/tech/nodeforia/server/common/data/asset/Asset.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/common/data/src/main/java/tech/nodeforia/server/common/data/Device.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/common/data/src/main/java/tech/nodeforia/server/common/data/EntityView.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/common/data/src/main/java/tech/nodeforia/server/common/data/User.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/common/data/src/main/java/tech/nodeforia/server/common/data/DashboardInfo.java`

### Validación y permisos

- `/home/diego_wsl_dvelop/github/platformIoTServer/dao/src/main/java/tech/nodeforia/server/dao/section/SectionAssignmentService.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/application/src/main/java/tech/nodeforia/server/service/security/permission/CustomerUserPermissions.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/application/src/main/java/tech/nodeforia/server/controller/AssetController.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/application/src/main/java/tech/nodeforia/server/controller/DeviceController.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/application/src/main/java/tech/nodeforia/server/controller/EntityViewController.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/application/src/main/java/tech/nodeforia/server/controller/DashboardController.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/application/src/main/java/tech/nodeforia/server/controller/UserController.java`

### Frontend

- `/home/diego_wsl_dvelop/github/platformIoTServer/ui-ngx/src/app/modules/home/pages/device/device.component.ts`
- `/home/diego_wsl_dvelop/github/platformIoTServer/ui-ngx/src/app/modules/home/pages/entity-view/entity-view.component.ts`
- `/home/diego_wsl_dvelop/github/platformIoTServer/ui-ngx/src/app/modules/home/pages/dashboard/dashboard-form.component.ts`
- `/home/diego_wsl_dvelop/github/platformIoTServer/ui-ngx/src/app/modules/home/pages/customer/customer-section-hierarchy.component.ts`
- `/home/diego_wsl_dvelop/github/platformIoTServer/ui-ngx/src/app/core/services/menu.models.ts`

### Tests

- `/home/diego_wsl_dvelop/github/platformIoTServer/dao/src/test/java/tech/nodeforia/server/dao/section/SectionAssignmentServiceTest.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/dao/src/test/java/tech/nodeforia/server/dao/service/validator/AssetDataValidatorTest.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/dao/src/test/java/tech/nodeforia/server/dao/service/validator/DeviceDataValidatorTest.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/dao/src/test/java/tech/nodeforia/server/dao/service/validator/EntityViewDataValidatorTest.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/dao/src/test/java/tech/nodeforia/server/dao/service/validator/UserDataValidatorTest.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/dao/src/test/java/tech/nodeforia/server/dao/service/validator/DashboardDataValidatorTest.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/application/src/test/java/tech/nodeforia/server/controller/SectionBlackBoxTest.java`
- `/home/diego_wsl_dvelop/github/platformIoTServer/application/src/test/java/tech/nodeforia/server/controller/SectionScopedAccessBlackBoxTest.java`

## Orden recomendado de trabajo en Edge

1. Comparar branding y estado funcional general de Edge frente al servidor.
2. Portar modelo de datos y contratos compartidos necesarios.
3. Portar validación backend y reglas de permisos.
4. Portar sincronización Cloud <-> Edge y processors/fetchers afectados.
5. Portar frontend y formularios de secciones.
6. Portar tests unitarios y black-box equivalentes.
7. Validar que Edge ya replica el comportamiento del servidor antes de añadir mejoras nuevas.

## Regla de cierre

No cerrar una tarea de Edge solo con “compila” o “abre la pantalla”.

Debe quedar claro:
- qué mejora del servidor se ha portado
- qué brecha sigue existiendo en Edge
- qué tests demuestran la compatibilidad conseguida
