# Spec 007 — Reporting MVP

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Conservar el contrato JSON de plantillas existentes como entrada a la migración de 008.

**Aceptación adicional en Edge.** Abrir una plantilla legacy de prueba, editarla y recuperarla sin perder configuración ni cruzar clientes.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).
Estado histórico en NodeForIA: implementada

## Contexto y objetivo
Primera versión del módulo de informes de NodeForIA (julio 2026, entradas 109-114 del histórico): permitir definir plantillas de informe con una configuración JSON y construirlas visualmente, con persistencia compatible con el backend. Es la base sobre la que luego se construye Reporting SDD v2.

## Usuarios / actores
- Tenant admin / configurador: crea y edita plantillas de informe.
- Servicios backend: consumen la configuración persistida.

## Historias de usuario
- H1: Como configurador quiero crear una plantilla de informe con bloques visuales para no escribir JSON a mano.
- H2: Como configurador quiero editar el JSON directamente cuando lo necesite para ajustes finos.
- H3: Como configurador quiero trabajar en pantalla completa para disponer de espacio para el builder.

## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: CUANDO el usuario crea una plantilla, EL SISTEMA persiste su configuration JSON compatible con el backend.
- RF-2: CUANDO el usuario arrastra bloques desde la paleta al canvas, EL SISTEMA actualiza la configuración y la previsualización del builder.
- RF-3: EL SISTEMA ofrece los bloques heading, text, table, entityTable, latestTelemetryTable, alarmTable y timeSeriesChart.
- RF-4: CUANDO el usuario selecciona un bloque, EL SISTEMA muestra sus propiedades en el inspector y permite editarlas.
- RF-5: EL SISTEMA soporta aliases de datos editables en la pestaña Aliases.
- RF-6: EL SISTEMA ofrece pestañas Builder / Aliases / JSON sincronizadas entre sí.
- RF-7: CUANDO el usuario navega a /reporting/templates/new o /reporting/templates/:templateId/edit, EL SISTEMA abre el editor en pantalla completa.
- RF-8: SI el JSON editado a mano es inválido, ENTONCES EL SISTEMA avisa y no rompe la vista Builder.

## Requisitos no funcionales
- Frontend Angular siguiendo patrones de ui-ngx y guía estética vigente.
- Persistencia vía API REST existente de la plataforma.
- Textos de UI en castellano e inglés.

## Casos límite
- Plantilla sin bloques; aliases sin resolver.
- JSON con bloques de tipo desconocido (se ignoran en Builder, se conservan en JSON).
- Ediciones concurrentes sobre la misma plantilla.

## Fuera de alcance
- Generación del documento final (PDF/CSV) y planificación: llega con Reporting SDD v2.
- Previsualización renderizada fiel al resultado final.
- Versionado de plantillas.

## Criterios de finalización
- Build de ui-ngx en verde, tests de componentes del builder en verde y demo manual: crear plantilla con bloques, guardar, reabrir y editar JSON.

## Dudas abiertas
- Ninguna.
