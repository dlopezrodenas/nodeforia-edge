# Spec 012 — Componente personalizado en informes

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Conservar el contrato de CUSTOM_COMPONENT, las fuentes declaradas y los límites de ejecución del renderer.

**Aceptación adicional en Edge.** Verificar que preview y PDF producen la misma salida con datos permitidos y rechazan referencias ajenas y contenido no autorizado.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

Estado histórico en NodeForIA: implementada (2026-10-17, commit 25920c45; fix 2026-10-17-custom-html-render-fix). Reconstruida a posteriori.

## Contexto y objetivo

Los informes PDF necesitan un bloque de contenido libre que vaya más allá de texto enriquecido: tarjetas con Markdown/HTML propio, CSS aislado, JavaScript con datos de telemetría ya autorizados y sustitución de alias `${...}`. Se adopta la card Markdown/HTML de ThingsBoard como referencia, adaptada al proveedor de datos de Reporting, con ejecución únicamente en el worker Playwright/Chromium aislado y nunca con `eval` en el proceso principal.

## Usuarios / actores

- TENANT_CONFIGURATOR / CUSTOMER_CONFIGURATOR: diseñan la plantilla con el bloque personalizado.
- TENANT_ADMIN / CUSTOMER_ADMIN: programan y generan informes que lo contienen.

## Historias de usuario

- H1: Como configurador quiero escribir Markdown/HTML con CSS propio para maquetar una tarjeta dentro del PDF.
- H2: Como configurador quiero una función JS `function(data, ctx)` que reciba telemetría autorizada para calcular y pintar valores.
- H3: Como configurador quiero insertar series temporales, últimos valores, constantes y fórmulas como en tablas/gráficas.
- H4: Como administrador quiero que el código del usuario se ejecute aislado para no comprometer el servidor.

## Requisitos funcionales (criterios de aceptación en EARS)

- RF-1: CUANDO se añade un bloque `CUSTOM_COMPONENT` al cuerpo de una plantilla PDF, EL SISTEMA valida contrato, límites y referencias a fuentes declaradas.
- RF-2: CUANDO se genera el PDF, EL SISTEMA congela un snapshot de datos autorizado y lo entrega al worker aislado para ejecutar el JS fuera del proceso principal.
- RF-3: SI el contenido contiene `<script>` embebido o campos internos (`resolvedCustom`), ENTONCES EL SISTEMA lo sanea o lo rechaza con diagnóstico por bloque.
- RF-4: SI la función JS falla o agota su límite, ENTONCES EL SISTEMA registra `CUSTOM_COMPONENT_RENDER_FAILED` sin abortar el resto del informe.
- RF-5: EL SISTEMA mantiene texto seleccionable (HTML vectorial) y CSS con alcance al bloque en la salida final.

## Requisitos no funcionales

- Seguridad: ejecución solo en worker aislado; sin `eval` en servidor; payload máximo 1 MiB; alias reservados vetados (`__proto__`, `prototype`, `constructor`, `ts`).
- Límites: ≤20 bloques por plantilla, solo región `blocks` y formato PDF; contenido ≤64 KiB, CSS ≤32 KiB; tabla ≤2000 filas; ≤50 entradas de datos.
- Idioma: UI y ayuda en `es_ES`/`en_US`.

## Casos límite

- HTML con líneas vacías e indentación que no debe interpretarse como bloque de código Markdown (fix `custom-html-render-fix`).
- Markdown literal cercado/indentado que debe conservarse como código.
- Series vacías, `latest` sin muestras en ventana, alias sin escape, payloads que exceden 1 MiB.

## Fuera de alcance

- Compilación Angular de widgets ni `WidgetContext` dentro del PDF.
- Uso del bloque en cabecera/pie, en formato CSV o como salida HTML.
- Escritura de telemetría desde el JS del componente.

## Criterios de finalización

- Tests de validador, snapshot, renderers y worker en verde; PDF real con telemetría y CSS aislado; fix HTML verificado con fixture directo y plantilla real; entrada en histórico.

## Dudas abiertas

- Ninguna; capacidad cerrada en 0.4.14–0.4.16.
