# Spec 005 — Reparación de dashboards TestA

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Separar la reparación histórica de TestA de una migración de producto; trabajar sobre una copia representativa.

**Aceptación adicional en Edge.** Recuperar widgets y alias conservando IDs, permisos y telemetría y comprobar que la siguiente sincronización no revierte la reparación.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).
Estado histórico en NodeForIA: implementada

## Contexto y objetivo
Los dashboards del entorno de QA TestA quedaron rotos (widgets sin datos y errores de carga) tras cambios en la plataforma. El objetivo es recuperar los dashboards afectados sobre la imagen monolítica activa, conservando íntegramente el volumen de datos persistente y sin reinstalar el entorno, dejando documentado el expediente 2026-09-05-reparacion-dashboards-testa.

## Usuarios / actores
- Equipo de QA (usuarios de TestA).
- Operador de plataforma (ejecuta la reparación).

## Historias de usuario
- H1: Como operador quiero restaurar los dashboards rotos sin reinicializar la base de datos para no perder datos de QA.
- H2: Como usuario de QA quiero que los dashboards de TestA carguen y muestren datos otra vez para seguir con las pruebas.
- H3: Como operador quiero mantener la imagen monolítica en ejecución para evitar migraciones de volumen.

## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: CUANDO se detecta un dashboard TestA roto, EL SISTEMA/operador restaura su definición válida sin alterar entidades ni telemetría asociadas.
- RF-2: SI el volumen de datos existente es válido, ENTONCES la reparación se realiza reutilizándolo sin recrear contenedores ni volúmenes.
- RF-3: MIENTRAS dura la reparación, EL SISTEMA conserva intactos dispositivos, activos, clientes y series temporales.
- RF-4: EL SISTEMA queda con los dashboards TestA accesibles y renderizando datos tras la intervención.
- RF-5: CUANDO finaliza la reparación, el expediente queda registrado con causa, pasos y verificación.

## Requisitos no funcionales
- Cero pérdida de datos persistentes (PostgreSQL del monolito).
- Intervención reversible y documentada; sin cambios de versión de plataforma.
- Idioma del histórico: castellano.

## Casos límite
- Dashboards con widgets referenciando alias inexistentes tras los cambios.
- Definiciones de dashboard corruptas o parcialmente migradas.
- Confusión entre imagen monolítica activa e imágenes antiguas paradas.

## Fuera de alcance
- Rediseño de los dashboards ni nuevos widgets.
- Migración de base de datos o cambio de versión.
- Reperfilado de datos de telemetría.

## Criterios de finalización
- Dashboards TestA abren y muestran datos en la imagen monolítica activa.
- Volumen de datos intacto (conteos de entidades y telemetría sin cambios).
- Expediente 2026-09-05-reparacion-dashboards-testa registrado en el histórico.

## Dudas abiertas
- Ninguna.
