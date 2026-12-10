# Tasks 006 — Planificador: programación personalizada, UX e i18n

- [x] **T1. Diagnosticar el estado del planificador (2026-09-08-diagnostico-planificador).** RF-1
 - Hecho cuando: el diagnóstico queda documentado con las carencias detectadas.
- [x] **T2. Extender SchedulerEvent con tipos de evento (incluido GENERATE_REPORT) y repetición.** RF-1, RF-2
 - Hecho cuando: `mvn -pl common/data -am install -DskipTests` compila y el modelo admite tipo y repetición.
- [x] **T3. Exponer API REST de eventos con validación de programación.** RF-1, RF-6
 - Hecho cuando: `mvn test -pl application -Dtest='SchedulerEventControllerTest'` en verde.
- [x] **T4. Mejorar el diálogo de edición con programación personalizada (2026-09-08-mejora-frontend-planificador).** RF-3
 - Hecho cuando: el diálogo valida en línea e impide guardar programaciones inválidas.
- [x] **T5. Añadir columnas informativas al listado (2026-09-09-scheduler-i18n-columnas).** RF-4
 - Hecho cuando: el listado muestra tipo, programación y estado por evento.
- [x] **T6. Internacionalizar textos del planificador en ES/EN.** RF-5
 - Hecho cuando: no quedan literales en duro y la UI cambia completa entre es_ES y en_US.
- [x] **T7. Tests de componentes del planificador.** RF-3, RF-4, RF-5
 - Hecho cuando: `yarn test` en `ui-ngx` pasa para los componentes del planificador.
- [x] **T8. Publicar versión 0.4.0 (commit dfe67a24).** RF-1
 - Hecho cuando: la versión queda etiquetada y el histórico registrado.
