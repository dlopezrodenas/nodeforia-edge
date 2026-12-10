# Spec 009 — Editor PDF de informes

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Alinear bloques, cabeceras, pies e imágenes con el esquema v2 y el worker de 008.

**Aceptación adicional en Edge.** Guardar y reabrir una plantilla multipágina; comparar la vista previa y el PDF generado con recursos disponibles en Edge.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

Estado histórico en NodeForIA: implementada

## Contexto y objetivo
Los informes necesitan un editor visual WYSIWYG que permita a los usuarios diseñar documentos PDF sin escribir código. El editor debe soportar arrastrar y soltar bloques, edición de texto enriquecido, imágenes, y una estructura de página flexible (cabecera, cuerpo, pie con columnas independientes). El objetivo es reducir el tiempo de creación de informes profesionales y eliminar errores de maquetación.

## Usuarios / actores
- TENANT_ADMIN, TENANT_CONFIGURATOR, CUSTOMER_ADMIN, CUSTOMER_CONFIGURATOR (creación y edición de plantillas de informe).

## Historias de usuario
- H1: Como configurador quiero arrastrar bloques (texto, imagen, tabla, gráfica, divisor) sobre un lienzo para construir la estructura del informe sin conocimientos de HTML.
- H2: Como configurador quiero editar texto con formato rico (negrita, cursiva, tamaño, color, alineación, listas, enlaces, sub/superíndice) para que el documento tenga la estética corporativa.
- H3: Como configurador quiero insertar imágenes desde una galería del tenant para incluir logos y fotos de activos.
- H4: Como configurador quiero definir secciones de cabecera, documento y pie, cada una con 1-3 columnas de ancho variable, para controlar la paginación y el layout.
- H5: Como configurador quiero deshacer/rehacer cambios y recuperar el estado previo ante errores de edición.

## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: CUANDO el usuario arrastra un bloque desde la paleta al lienzo, EL SISTEMA lo inserta en la posición indicada y muestra sus propiedades en el inspector lateral.
- RF-2: SI el usuario selecciona un bloque de texto, ENTONCES EL SISTEMA muestra un editor TinyMCE con opciones de fuente, tamaño, color, fondo, sub/superíndice, citas, código, sangría y enlaces HTTP(S)/mailto.
- RF-3: MIENTRAS el usuario edita una propiedad en el inspector, EL SISTEMA actualiza la previsualización del bloque en tiempo real.
- RF-4: EL SISTEMA conserva los estilos y contenido de cada bloque al cerrar y reabrir el editor (persistencia en el modelo de plantilla).
- RF-5: CUANDO el usuario pulsa "Editar contenido" en las propiedades de un bloque de texto, EL SISTEMA abre el editor TinyMCE en modo diálogo modal.
- RF-6: SI el usuario intenta insertar una imagen, ENTONCES EL SISTEMA abre la galería (`ImageGalleryDialog`) y valida que sea PNG/JPEG, resolviendo la URL a data URL para el renderizado.
- RF-7: CUANDO el usuario configura una sección (cabecera/documento/pie), EL SISTEMA permite elegir 1, 2 o 3 columnas con anchos independientes.
- RF-8: EL SISTEMA implementa undo/redo con pila de comandos para todas las operaciones de edición (añadir, mover, redimensionar, editar propiedades, borrar).
- RF-9: CUANDO el usuario asigna una ventana temporal a un bloque de datos, EL SISTEMA restringe la consulta de telemetría a ese intervalo al generar el PDF.

## Requisitos no funcionales
- El editor debe funcionar en Chrome/Edge/Firefox recientes sin plugins.
- Las imágenes se almacenan como recursos del tenant (SYS) y se validan en backend antes de persistir.
- El renderer PDF se ejecuta en un worker Playwright/Chromium aislado (`PdfWorkerClient`), nunca en el proceso principal.

## Casos límite
- Bloques sin contenido: se muestran como placeholders con borde discontinuo.
- Imágenes de tamaño excesivo: el sistema las redimensiona proporcionalmente al ancho de la columna.
- Texto enriquecido con estilos no soportados por el PDF: el renderer los ignora y aplica el estilo base.
- Concurrencia: dos usuarios editando la misma plantilla generan conflictos de versión (last-write-wins con aviso).

## Fuera de alcance
- Edición colaborativa en tiempo real.
- Importación de plantillas HTML externas.
- Bloques de código o scripts personalizados.

## Criterios de finalización
- Todos los RF con test en verde (Karma + backend).
- Demo manual: crear plantilla con cabecera 2 columnas, texto enriquecido, imagen, tabla y gráfica; generar PDF y verificar que el resultado coincide con la previsualización.

## Dudas abiertas
- [NECESITA ACLARACIÓN] ¿Se permitirá exportar/importar plantillas entre tenants en una iteración futura?
