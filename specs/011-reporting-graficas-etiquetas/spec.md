# Spec 011 — Gráficas y etiquetas en informes PDF

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Resolver series y atributos locales con los límites de consulta y render SVG del servidor.

**Aceptación adicional en Edge.** Comparar preview y PDF para series multieje, valor cero y ausencia de muestra sin depender de un recurso remoto.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

Estado histórico en NodeForIA: implementada

## Contexto y objetivo
Los informes PDF necesitan visualizar series temporales de telemetría (gráficas) y valores puntuales con formato (etiquetas). Las gráficas deben renderizarse como SVG en el worker Chromium para máxima fidelidad, soportando múltiples ejes Y, colores por serie y límites configurables. Las etiquetas deben mostrar valores de telemetría o atributos con formato numérico y manejo de casos especiales (cero, ausencia de datos). El objetivo es completar el set de bloques visuales del editor PDF con componentes de datos dinámicos.

## Usuarios / actores
- TENANT_ADMIN, TENANT_CONFIGURATOR, CUSTOMER_ADMIN, CUSTOMER_CONFIGURATOR (diseño de gráficas y etiquetas en plantillas).

## Historias de usuario
- H1: Como configurador quiero añadir un bloque CHART y seleccionar series de telemetría de múltiples entidades para visualizar tendencias.
- H2: Como configurador quiero elegir entre gráfica de líneas o barras, y asignar colores personalizados a cada serie para cumplir la identidad corporativa.
- H3: Como configurador quiero configurar hasta 4 ejes Y con límites automáticos o manuales para comparar magnitudes diferentes en la misma gráfica.
- H4: Como configurador quiero añadir bloques VALUE que muestren el último valor de una telemetría o atributo con formato (decimales, unidades, prefijo/sufijo).
- H5: Como configurador quiero que las etiquetas muestren "N/A" o un texto personalizado cuando no hay datos, y que distingan entre LAST (último valor conocido) y LATEST (último valor en la ventana temporal).

## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: CUANDO el usuario añade un bloque CHART, EL SISTEMA muestra un inspector para seleccionar entidades, telemetrías, tipo de gráfica (líneas/barras) y colores por serie.
- RF-2: SI el usuario configura más de una serie, ENTONCES EL SISTEMA permite asignar cada serie a uno de hasta 4 ejes Y independientes.
- RF-3: MIENTRAS el usuario edita límites de ejes Y, EL SISTEMA valida que el mínimo sea menor que el máximo y permite modo automático.
- RF-4: EL SISTEMA limita las gráficas a 8 series y 2000 puntos por serie para garantizar rendimiento y legibilidad.
- RF-5: CUANDO el usuario añade un bloque VALUE, EL SISTEMA muestra opciones de fuente de datos (telemetría LAST/LATEST, atributo), formato numérico y texto para ausencia de datos.
- RF-6: SI la telemetría seleccionada no tiene datos en la ventana temporal, ENTONCES EL SISTEMA muestra el texto de ausencia configurado o "N/A" por defecto.
- RF-7: CUANDO se genera el PDF, EL SISTEMA renderiza las gráficas como SVG usando ECharts en el worker Chromium, sin ejecutar JavaScript en el proceso principal.
- RF-8: EL SISTEMA mantiene homogeneidad estética con los demás bloques: cabecera verde, tarjetas grises, bordes suaves, foco dorado, y papelera con opción Deshacer.

## Requisitos no funcionales
- El renderizado SVG de ECharts se ejecuta en el worker Chromium aislado (`PdfWorkerClient`).
- Las consultas de telemetría para gráficas se hacen con downsampling agregado (AVG) para respetar el límite de 2000 puntos.
- Las etiquetas se resuelven en backend y se envían al renderer como texto plano, no como consulta en tiempo real.

## Casos límite
- Serie con todos los valores iguales: el eje Y automático añade un margen del 5% para evitar línea plana en el borde.
- Etiqueta con valor cero: se muestra "0" con el formato aplicado, no se confunde con ausencia de datos.
- Gráfica con series en unidades muy diferentes: los ejes Y múltiples permiten escalar cada serie independientemente.
- Eliminación de bloque: la papelera muestra el bloque durante 5 segundos con opción Deshacer antes de borrado definitivo.

## Fuera de alcance
- Gráficas interactivas en el PDF (son estáticas por naturaleza del formato).
- Tipos de gráfica adicionales (tarta, dispersión, gauge) en esta iteración.
- Anotaciones o líneas de tendencia sobre las gráficas.

## Criterios de finalización
- Todos los RF con test en verde (Karma + backend).
- Demo manual: crear plantilla con gráfica de 2 series (temperatura y humedad) con doble eje Y, y etiqueta con último valor de batería; generar PDF y verificar SVG legible y valores correctos.

## Dudas abiertas
- [NECESITA ACLARACIÓN] ¿Se añadirán más tipos de gráfica (tarta, radar) en futuras versiones?
