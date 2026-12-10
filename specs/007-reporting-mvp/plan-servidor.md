# Plan 007 — Reporting MVP

## Archivos y responsabilidades
- `common/data/src/main/java/tech/nodeforia/server/common/data/reporting/ReportTemplate.java` — entidad de plantilla con configuration JSON. Cubre: RF-1.
- `application/src/main/java/tech/nodeforia/server/controller/ReportTemplateController.java` — CRUD REST de plantillas. Cubre: RF-1.
- `dao/src/main/java/tech/nodeforia/server/dao/reporting/` — DAO y validador de plantillas. Cubre: RF-1.
- `ui-ngx/src/app/modules/home/pages/reporting/templates/` — editor a pantalla completa con pestañas Builder/Aliases/JSON. Cubre: RF-2, RF-5, RF-6, RF-7.
- `ui-ngx/src/app/modules/home/pages/reporting/templates/builder/` — paleta, canvas e inspector de bloques. Cubre: RF-2, RF-3, RF-4.
- `ui-ngx/src/app/modules/home/pages/reporting/reporting-routing.module.ts` — rutas /reporting/templates/new y /:templateId/edit. Cubre: RF-7.

## Funciones puras
- `blockConfigToJson(bloques)` / `jsonToBlockConfig(json)` → conversión bidireccional canvas↔configuration.
- `validateTemplateJson(json)` → errores de esquema y bloques desconocidos.

## Algoritmo (pseudocódigo)
1. Cargar plantilla (o crear vacía) y parsear configuration.
2. Builder: drag&drop desde paleta al canvas; selección abre inspector.
3. Cada cambio sincroniza Builder → JSON; la pestaña JSON valida y sincroniza JSON → Builder si es válido.
4. Guardar persiste vía API REST.

## Interfaz
- Editor a pantalla completa con tres pestañas: Builder (paleta + canvas + inspector), Aliases (tabla de aliases de datos) y JSON (editor con validación).
- Paleta con los 7 bloques soportados.

## Decisiones técnicas
- **configuration JSON como única fuente de verdad**: el Builder es una vista editable del JSON. *Alternativa descartada:* modelo de bloques separado sincronizado por eventos — doble fuente de verdad.
- **Editor en pantalla completa con rutas propias**: espacio suficiente para el builder. *Alternativa descartada:* diálogo modal — demasiado estrecho.

## Estrategia de tests
- `mvn test -pl application -Dtest='ReportTemplateControllerTest'` — CRUD y validación. Cubre: RF-1, RF-8.
- `yarn test` en `ui-ngx` sobre componentes del builder (paleta, canvas, inspector, sincronización de pestañas). Cubre: RF-2..RF-8.

## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| Modelo + controller + DAO de plantillas | RF-1 |
| Builder (paleta/canvas/inspector) | RF-2, RF-3, RF-4 |
| Pestañas Builder/Aliases/JSON | RF-5, RF-6, RF-8 |
| Routing del editor | RF-7 |
