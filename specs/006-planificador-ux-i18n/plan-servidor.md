# Plan 006 — Planificador: programación personalizada, UX e i18n

## Archivos y responsabilidades
- `common/data/src/main/java/tech/nodeforia/server/common/data/scheduler/SchedulerEvent.java` — modelo del evento con tipos (incluido GENERATE_REPORT) y repetición. Cubre: RF-1, RF-2.
- `application/src/main/java/tech/nodeforia/server/controller/SchedulerEventController.java` — API REST de eventos programados. Cubre: RF-1, RF-6.
- `application/src/main/java/tech/nodeforia/server/service/scheduler/` — validación y persistencia de la programación. Cubre: RF-3, RF-6.
- `ui-ngx/src/app/modules/home/pages/scheduler/` — diálogo de edición y tabla del listado con columnas. Cubre: RF-3, RF-4.
- `ui-ngx/src/assets/locale/locale.constant-es_ES.json` y `locale.constant-en_US.json` — claves i18n del planificador. Cubre: RF-5.

## Funciones puras
- `describeSchedule(config, locale)` → texto legible de la repetición en el idioma activo.
- `validateSchedule(config, ahora)` → lista de errores de validación ("ahora" siempre como parámetro).

## Algoritmo (pseudocódigo)
1. El usuario abre el diálogo de evento y define tipo + repetición.
2. El frontend valida en línea; el backend revalida al guardar.
3. Se persiste el SchedulerEvent y el listado se refresca con las columnas nuevas.

## Interfaz
- Diálogo de creación/edición con sección de programación personalizada.
- Tabla de listado con columnas: nombre, tipo, programación, próxima ejecución, estado.
- Todos los literales vía claves i18n ES/EN.

## Decisiones técnicas
- **Modelo SchedulerEvent único con campo de tipo**: extensible sin duplicar entidades. *Alternativa descartada:* una tabla por tipo de evento — complejidad innecesaria.
- **i18n por claves en locale.constant-*.json**: coherente con el resto de ui-ngx. *Alternativa descartada:* literales en plantilla — rompe el multilingüe.

## Estrategia de tests
- `mvn test -pl application -Dtest='SchedulerEventControllerTest'` — API y validación. Cubre: RF-1, RF-6.
- `yarn test` en `ui-ngx` (Karma) sobre componentes del planificador. Cubre: RF-3, RF-4, RF-5.

## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| Modelo + controller scheduler | RF-1, RF-2, RF-6 |
| Servicio de validación | RF-3, RF-6 |
| Páginas ui-ngx scheduler | RF-3, RF-4 |
| Locales ES/EN | RF-5 |
