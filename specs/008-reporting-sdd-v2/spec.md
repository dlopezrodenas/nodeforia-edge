# Spec 008 — Reporting SDD v2 (backend)

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Mapear jobs durables, migración v1→v2, worker PDF aislado y CSV en streaming; decidir ubicación y recursos del worker en Edge.

**Aceptación adicional en Edge.** Validar preview, generación y descarga, reinicio de un job y reintento sin publicar archivos parciales ni repetir la entrega.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).
Estado histórico en NodeForIA: implementada

## Contexto y objetivo
Segunda iteración del módulo de informes (septiembre 2026, REPORT-001..021): dotar al reporting de un backend robusto y seguro — schema v2 de definición, jobs durables, salida atómica con hash, preview sin guardar, CSV en streaming, worker PDF aislado con Playwright/Chromium, seguridad por capabilities, integración con scheduler y rule engine, y migración desde el MVP legacy (v1→v2).

## Usuarios / actores
- Tenant admin / configurador: define y previsualiza informes.
- Scheduler y rule engine: disparan generaciones automatizadas.
- Servicios internos: worker PDF, almacenamiento de artefactos.

## Historias de usuario
- H1: Como configurador quiero previsualizar un informe sin guardarlo para iterar rápido.
- H2: Como tenant admin quiero que solo roles con capability REPORT_* puedan operar con informes para controlar el acceso.
- H3: Como operador quiero que cada artefacto generado sea íntegro y verificable (hash SHA-256) para auditar entregas.
- H4: Como integrador quiero lanzar informes desde el scheduler y desde reglas con idempotencia para no duplicar entregas.

## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: EL SISTEMA persiste definiciones v2 (ReportDefinition con format, settings, period, dataSources, variables, blocks, header, footer).
- RF-2: CUANDO se solicita una generación, EL SISTEMA crea un job durable, trazable y reintentable.
- RF-3: CUANDO un job termina, EL SISTEMA publica el artefacto de forma atómica junto a su hash SHA-256.
- RF-4: CUANDO el formato es CSV LONG, EL SISTEMA lo genera en streaming (Commons CSV) sin cargar el dataset en RAM.
- RF-5: CUANDO se invoca la API de preview sin guardar, EL SISTEMA genera un artefacto temporal (TTL 10 min, máx. 10 MiB) aislado por tenant/customer/usuario.
- RF-6: SI el llamante carece de la capability REPORT_* requerida, ENTONCES EL SISTEMA rechaza la operación.
- RF-7: CUANDO existe una definición legacy v1, EL SISTEMA la migra a v2 conservando su comportamiento.
- RF-8: MIENTRAS se renderiza un PDF, EL SISTEMA lo hace en un worker aislado con Playwright/Chromium, nunca en el proceso principal.
- RF-9: CUANDO scheduler o TbGenerateReportNode disparan una generación con automationKey, EL SISTEMA garantiza idempotencia (misma clave, mismo resultado, sin duplicados).
- RF-10: SI una generación falla, ENTONCES EL SISTEMA registra el error en el job y permite su reintento.

## Requisitos no funcionales
- Reglas innegociables: **sin eval/código dinámico sin sanear** en informes; **sin datasets en RAM** (streaming obligatorio); **sin acoplar el renderer CSV a Chromium**.
- Aislamiento multi-tenant en preview y artefactos.
- Jobs observables (estado, tiempos, error).

## Casos límite
- Preview concurrente del mismo usuario (límite de tamaño y TTL).
- automationKey duplicada llegando por scheduler y regla a la vez.
- Migración v1 con bloques o aliases obsoletos.
- Worker PDF caído: el job queda en error recuperable, no bloquea.

## Fuera de alcance
- Formato HTML de informes (en retirada).
- Rediseño del builder visual (cubierto por el MVP).
- Distribución externa de artefactos (email, SFTP).

## Criterios de finalización
- RF con tests en verde, generación PDF+CSV validada sobre datos reales, preview aislado verificado y migración v1→v2 probada sobre copia.

## Dudas abiertas
- Ninguna.
