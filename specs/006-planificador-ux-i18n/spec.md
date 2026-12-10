# Spec 006 — Planificador: programación personalizada, UX e i18n

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Definir dónde se ejecuta cada evento y conservar zona horaria, recurrencia e identidad de ejecución.

**Aceptación adicional en Edge.** Desconectar y reconectar alrededor de un disparo programado; verificar el resultado acordado sin ejecutar dos veces GENERATE_REPORT.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).
Estado histórico en NodeForIA: implementada

## Contexto y objetivo
El planificador necesitaba evolucionar de una programación básica a una programación personalizada de eventos (incluido GENERATE_REPORT), con una UX clara y textos internacionalizados en ES/EN, además de columnas informativas en el listado. Versión asociada: 0.4.0 (commit dfe67a24; tareas 2026-09-08-diagnostico-planificador, 2026-09-08-mejora-frontend-planificador, 2026-09-09-scheduler-i18n-columnas).

## Usuarios / actores
- Tenant admin y configurador: crean y mantienen eventos programados.
- Operadores de cliente: consultan el listado de eventos.

## Historias de usuario
- H1: Como tenant admin quiero programar eventos con repetición personalizada para automatizar acciones periódicas.
- H2: Como usuario quiero ver el planificador en mi idioma (ES/EN) para entenderlo sin fricción.
- H3: Como usuario quiero ver columnas descriptivas en el listado para identificar cada evento de un vistazo.

## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: CUANDO el usuario crea un evento con programación personalizada, EL SISTEMA persiste un SchedulerEvent con su tipo y repetición configurados.
- RF-2: CUANDO el usuario selecciona el tipo GENERATE_REPORT, EL SISTEMA admite la configuración necesaria para disparar la generación del informe.
- RF-3: MIENTRAS el usuario edita un evento, EL SISTEMA valida la programación y muestra errores en línea.
- RF-4: CUANDO se abre el listado, EL SISTEMA muestra columnas con tipo, programación y estado de cada evento.
- RF-5: EL SISTEMA presenta todos los textos del planificador internacionalizados en es_ES y en_US.
- RF-6: SI la programación introducida es inválida, ENTONCES EL SISTEMA impide guardar y explica el motivo.

## Requisitos no funcionales
- i18n completo ES/EN en la UI del planificador.
- UX coherente con los patrones de ui-ngx y guía estética vigente.
- Sin regresiones en eventos programados existentes.

## Casos límite
- Repeticiones sin fecha de fin; zonas horarias distintas.
- Eventos duplicados o con nombres vacíos.
- Listado con muchos eventos (paginación).

## Fuera de alcance
- Nuevos tipos de evento distintos de los ya contemplados (incluido GENERATE_REPORT).
- Motor de ejecución del scheduler (cubierto por el backend existente).

## Criterios de finalización
- RF con tests en verde, build de ui-ngx correcto y demo manual de crear/editar/listar en ES y EN.

## Dudas abiertas
- Ninguna.
