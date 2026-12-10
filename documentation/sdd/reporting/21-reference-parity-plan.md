# 21 — Plan de paridad completa con el editor de referencia

Fecha: 2026-09-23. Estado: plan de implementación solicitado; desarrollo completo pendiente.

Referencia principal: https://iiot-dev.acorde.com/reporting/templates/
Referencia complementaria: widget Edge Reports indicado por el usuario.

Este plan amplía el SDD existente para cubrir **los 35 componentes PDF visibles y los 4 componentes CSV**, todos sus inspectores y los flujos de edición y generación. Los límites MVP de los documentos 07, 09 y 18 no son el objetivo final de esta ampliación. Se reutilizan los contratos y servicios v2 ya construidos, después de comprobar su estado real.

Ampliación del usuario: además del catálogo de referencia, se implementará una **tabla enriquecida con edición similar a una hoja de cálculo**, alimentada por uno o varios dispositivos. Se identifica como C36/CSV05; es una capacidad adicional solicitada, no un componente que se haya observado en la referencia.

## 1. Evidencia y criterio de exhaustividad

Se inspeccionaron con Playwright listado, alta, editor PDF/CSV, catálogo completo, filtros, alias, configuración, versiones y los inspectores de Heading, Rich text, Image, Time series chart, Dashboard, Page number y los cuatro bloques CSV. Se probaron cambios locales por arrastre sin guardar la plantilla PDF existente. La plantilla CSV temporal utilizada se eliminó al terminar. El 2026-09-24 se abrió una plantilla QA PDF temporal y se recorrió la vista inicial de los 35 componentes PDF; esta segunda pasada identifica tipos base y controles visibles, pero no agota los diálogos y estados condicionales. La plantilla QA PDF se eliminó al terminar y se comprobó que desapareció del listado.

El 2026-09-24 se hizo además una prueba de persistencia y generación con otra plantilla QA: un Heading con texto identificable, papel A5, orientación apaisada y primer margen de 36 pt. Tras guardar y recargar, el bloque, texto, tamaño y margen seguían presentes; el PDF generado tenía una página A5 apaisada y el texto extraído. La `PDF_CONTROLES_REFERENCIA_ES.md` del expediente del servidor (revisión `0d2340f54`) conserva medidas y límites de esa comprobación. La plantilla se eliminó. El worker PDF local superó 6/6 pruebas de integración, incluidas las diez combinaciones de sus cinco tamaños y orientaciones; esta prueba no acredita todavía persistencia local ni los demás controles de la referencia.

Una segunda muestra guardó/reabrió dos Heading separados por Page break y el preset Page number en el pie. El PDF de referencia produjo dos páginas A4 con los títulos en páginas distintas y numeración 1/2 y 2/2. La plantilla QA se eliminó. La matriz registra el alcance exacto; los casos multipágina de tablas, gráficos y cabeceras/pies especiales siguen pendientes.

El expediente de exploración del servidor (revisión `0d2340f54`) conserva las observaciones. **El catálogo está inventariado; todavía no se han recorrido todas las opciones condicionales de todos los inspectores.** No se considerará completa la paridad por mostrar los nombres de los componentes.

La primera tarea crea una matriz de opciones con una fila por control: ID estable, componente, pestaña, etiqueta, tipo, valor inicial, valores permitidos, rango/unidad, condición de visibilidad, validación, efecto en diseño, efecto en salida y evidencia. Cada selector se abre; cada interruptor se prueba en ambos estados; cada botón de configuración anidada se recorre. Las opciones que aparezcan se incorporan al alcance de la misma tarea, sin descartarlas por no figurar todavía en esta lista.

**Regla de cobertura PDF:** los 35 nombres del catálogo son solo el inventario inicial. «Componente completo» significa que todas sus opciones observadas y sus combinaciones relevantes tienen contrato persistido, editor, validación, representación en lienzo, preview final y efecto comprobado en el PDF generado. Se incluyen también los comportamientos de interacción: alta en cada región permitida, selección, arrastre, orden, anidación, Apply/Decline, duplicación, borrado, undo/redo, guardar/reabrir, importación/exportación y generación. No se marcará una opción como cubierta si el inspector la muestra pero el backend la ignora, si se pierde al reabrir o si solo funciona en la vista de diseño.

PAR-00 entregará una matriz versionada en el expediente de tarea. La matriz PDF en curso del expediente del servidor (revisión `0d2340f54`) registra los controles y ramas ya abiertos con Playwright; sus filas pendientes siguen dentro del alcance. Además de los campos anteriores, cada fila tendrá `controlId`, tipo de componente, región permitida, acción que revela el control, dependencia de otros valores, ruta del dato en la definición v2, validador, renderer, fixture, casos de prueba y estados `observado`/`implementado`/`probado UI`/`probado salida`/`aceptado`. Para un control sin efecto visual directo se comprobará su efecto funcional (por ejemplo, filtrado, permisos o paginación). Los valores predeterminados se probarán también sin tocar el control. Toda opción descubierta durante implementación o QA se añade a la matriz y a la tarea del componente; no queda diferida implícitamente.

La matriz separará **observación de la referencia**, **decisión propia para C36/CSV05** e **inferencia pendiente de verificar**. Donde no haya acceso a la referencia se conserva la fila como pendiente, sin atribuirle un comportamiento supuesto. Para cerrar PAR-00 hacen falta capturas o registros de cada inspector PDF, sus pestañas, desplegables, estados condicionales y diálogos anidados; la exploración previa solo cubrió en profundidad una parte del catálogo. Si Playwright no está disponible, la tarea queda abierta y se registra el bloqueo técnico concreto.

### Primera pasada Playwright: tipos base y diferencias comprobadas

La inserción desde el catálogo confirmó estos mapeos. Son evidencia de la **vista inicial** del inspector, no aceptación de todas sus opciones:

| Entradas del catálogo | Tipo/inspector observado | Implicación para el plan |
| --- | --- | --- |
| C04 Text section | Rich text con contenido inicial de antetítulo, título y cuerpo. | Conservar y editar el formato del contenido; no exigir campos separados si la referencia no los ofrece. |
| C05/C06 Text + image/Image + text | Split view con hijos Rich text e Image en orden opuesto. | Persistir proporción, hueco, alineación vertical por lado y configuración de cada hijo. |
| C12–C16 | Inspector compartido Time series chart con presets; C16 añade sección States. | Registrar defaults y diferencias por preset, además de series, ejes, umbrales y leyenda compartidos. |
| C17 Bar chart with labels | Inspector temporal con Bar appearance: etiqueta/valor sobre barra, borde, fondo, opacidad/gradiente y anchura. | No reducirlo al preset Bar chart ordinario. |
| C18 Range chart | Inspector propio con colores de rango, umbrales, área, línea, puntos y etiquetas. | Cubrir controles específicos y sus dependencias condicionales. |
| C19 Bars y C20–C22 | Renderer/inspector de latest chart, distinto del gráfico temporal. Horizontal doughnut abre el inspector Doughnut con disposición inicial diferente. | Preservar tipo y configuración inicial de cada preset; comprobar fuente de valores recientes y layout final. |
| C23–C26, C29–C30 | Split view con hijos Image/Heading/Rich text según el preset. | Editar el contenedor y cada hijo; conservar orden y estructura al duplicar o importar. |
| C27 Logo + text 2 y C28 Footer 1 | Rich text con contenido inicial. | Conservar contenido y formato sin inventar subcomponentes independientes. |
| C32 Page number y C33 Created time | Presets Heading con `${pageNumber}/${totalPages}` y `${reportCreatedTime}`. | Resolver variables en el PDF; las opciones propias son las de Heading más la configuración global aplicable. |
| C35 Page break | Bloque sin inspector visible en la primera pasada. | Validar inserción, posición, composición y salto efectivo en el PDF; no añadir controles supuestos. |

También se observó `Avoid page break inside` en C10 Subreport y una sección `States` con fuente/valor o rango en C16 State chart. C09 Alarm table expone estados, severidades, tipos, asignado y búsqueda de alarmas propagadas. La matriz PAR-00 abrirá sus diálogos anidados, selectores y combinaciones antes de fijar el contrato final.

Para explorar se permite crear plantillas temporales identificadas como QA, guardar/reabrir sus configuraciones y generar muestras. Registrar sus IDs y eliminarlas al terminar. No modificar ni borrar plantillas ajenas, ni registrar credenciales/tokens en evidencias. El widget Edge sirve como inspiración adicional; la referencia principal determina estructura, menús y experiencia.

## 2. Catálogo y opciones a implementar

Las opciones descritas a continuación son el alcance de implementación. Las marcadas como observadas en el expediente ya se verificaron visualmente; el resto se concretará control a control en la matriz antes de cerrar su tarea.

| ID | Componente PDF | Opciones y comportamiento que debe cubrir |
| --- | --- | --- |
| C01 | Heading | Texto, variables, nivel, tipografía, tamaño, peso/estilo, color, alineación horizontal/vertical, altura y pestañas Content/Data/Layout. |
| C02 | Rich text | Editor enriquecido, párrafos, listas, formato, enlaces admitidos, variables, fuente de datos y layout; conservar formato al guardar/reabrir. |
| C03 | Image | Imagen de galería/recurso, enlace o clave de entidad; selección autorizada, dimensiones, proporción, anchura original/ajustada, alineación y layout. |
| C04 | Text section | Preset Rich text con antetítulo, título y cuerpo iniciales; edición enriquecida, variables y layout sin pérdida del formato. |
| C05 | Text + image | Preset Split view con Rich text a la izquierda e Image a la derecha; proporción, hueco, alineación vertical de cada lado, layout y propiedades de ambos hijos. |
| C06 | Image + text | Preset Split view invertido de C05, manteniendo todas sus opciones y el orden al serializar. |
| C07 | Entity table | Datasource/alias/filtro, campos y atributos/últimos valores, cabecera, columnas, etiquetas, unidades, decimales, ordenación, formato y paginación PDF. |
| C08 | Time series table | Ventana temporal heredada/propia, entidades y claves, agregación/intervalo, timestamp y formato, título, columnas y ordenación. |
| C09 | Alarm table | Origen/alias/filtro, ventana, estados, severidades, tipos, asignado, propagación, columnas, formato y ordenación. |
| C10 | Subreport | Plantilla de subinforme, datasource, alias/filtro, contexto y parámetros, herencia temporal, `Avoid page break inside` y composición; límites de profundidad/ciclos. |
| C11 | Dashboard | Dashboard destino, URL base admitida, estado/parámetros, entidad/alias/filtro, zona horaria, ventana nativa o propia, preview y generación de prueba. |
| C12 | Time series chart | Ventana, título, fuentes, series y comparación; claves, etiquetas, tipo, eje Y, color, unidades/decimales; ejes, umbrales, grid, stack, X, barras y leyenda con estadísticas. |
| C13 | Line chart | Preset de líneas con las opciones compartidas de series/ejes/leyenda y opciones específicas de líneas/puntos/área/nulos que muestre el inspector. |
| C14 | Bar chart | Preset de barras, agrupación/apilado, estrategia y anchura de barras, series/ejes/umbrales y leyenda. |
| C15 | Point chart | Preset de puntos, tamaño/forma y opciones específicas del inspector, fuentes/ejes/leyenda. |
| C16 | State chart | Mapeo de estados y colores, etiquetas, intervalos/transiciones, datos, ejes y leyenda. |
| C17 | Bar chart with labels | Barras con etiquetas; formato, posición, unidades/decimales, categorías, fuente y leyenda. |
| C18 | Range chart | Series/rangos, límites, estilo de rango y opciones temporales/ejes/leyenda presentes en referencia. |
| C19 | Bars | Gráfico de latest values con series, orden, unidades/decimales, barras, eje, etiquetas y total/leyenda; distinto del Bar chart temporal. |
| C20 | Pie | Latest values con claves/valores, orden, colores, etiquetas/porcentajes, leyenda y reglas para nulos/cero. |
| C21 | Doughnut | Latest values y opciones compartidas de Pie más geometría del anillo y contenido central que admita el inspector. |
| C22 | Horizontal doughnut | Preset Doughnut con disposición inicial distinta (leyenda a la derecha observada); verificar geometría/disposición exacta y conservar todas sus opciones. |
| C23 | Logo + heading | Preset editable compuesto de imagen y título, posiciones, proporciones, estilo y datos. |
| C24 | Heading + logo | Variante invertida de C23 con la misma capacidad de edición. |
| C25 | Logo + text | Preset de imagen y texto enriquecido, estilo/layout de hijos. |
| C26 | Text + logo | Variante invertida de C25. |
| C27 | Logo + text 2 | Preset Rich text; conservar su contenido inicial, recursos incrustados admitidos, variables y formato al editar/reabrir. |
| C28 | Footer 1 | Preset Rich text de pie; conservar texto, recursos y variables de su contenido inicial. |
| C29 | Footer 2 | Preset Split view con Image y Rich text; editar contenedor e hijos sin perder estructura. |
| C30 | Footer 3 | Preset Split view con Rich text e Image; editar contenedor e hijos sin perder estructura. |
| C31 | Split view | Columnas/regiones anidadas, proporciones, separación, alineación, inserción/movimiento de hijos y comportamiento de salto de página. |
| C32 | Page number | Preset Heading con `${pageNumber}` y `${totalPages}`, texto circundante, tipografía/alineación/layout; resolver en PDF final. |
| C33 | Created time | Preset Heading con `${reportCreatedTime}`; formato, locale/zona horaria desde la configuración aplicable y estilo; resolver desde el contexto de ejecución. |
| C34 | Divider | Línea, color, grosor, anchura, separación y posición/layout según referencia. |
| C35 | Page break | Salto explícito sin inspector visible inicialmente; restricciones de región, comportamiento dentro de composiciones y paginación final. |

CSV tiene su propio catálogo y renderer, compartiendo las definiciones de datos de C07–C10:

| ID | Componente CSV | Alcance |
| --- | --- | --- |
| CSV01 | Entity table | Fuente/alias/filtro, selección y orden de columnas, campos/atributos/telemetría, etiquetas, unidades, decimales y ordenación. |
| CSV02 | Time series table | Ventana, agregación, intervalo, timestamp, múltiples claves/entidades, columnas y ordenación. Mantener compatibilidad con CSV LONG actual. |
| CSV03 | Alarm table | Todos los filtros de alarma observados y todas las columnas configurables, con exportación completa. |
| CSV04 | Subreport | Referencia, contexto y composición tabular según el comportamiento observado; definir encabezados y límites entre secciones explícitamente. |

CSV debe conservar comillas, delimitadores, saltos de línea, Unicode, fechas y protección contra fórmulas de hoja de cálculo. Verificar en la referencia qué ajustes de archivo expone y añadirlos a la matriz. No convertir un gráfico visual en una tabla sin una regla de exportación definida.

### Tabla enriquecida tipo hoja de cálculo — C36 / CSV05

**Punto de partida obligatorio: el backend de tablas enriquecidas ya está implementado.** Esta tarea expone sus capacidades en el frontend; no crea otro motor de tablas ni otro evaluador de fórmulas. El servidor seguirá siendo la autoridad de cálculo tanto para preview como para generación.

| Backend existente comprobado | Reutilización desde la hoja |
| --- | --- |
| `ReportTableDefinition` | Columnas con IDs/alias, fuentes TIMESTAMP/KEY/ATTRIBUTE/CONSTANT/FORMULA, referencias sourceId/keyId, formato, anchura, estilos, zebra y política NULL/STRICT. |
| `TableEngine` | Alineación EXACT/BUCKET de series ya autorizadas/agregadas, huecos, snapshots y límites. |
| `TableDataProvider` | Alimentación de la tabla desde fuentes autorizadas. |
| `TableFormulaPlan` y `ArithmeticExpression` | Compilación de expresiones, referencias por ID, orden de dependencias, detección de ciclos y diagnósticos de evaluación. |
| `TablePreviewRenderer` / `FormulaPreviewRenderer` | Preview de tabla y fórmulas con el contrato existente; conectar la cuadrícula a estas respuestas. |
| `TableHtmlRenderer` | Presentación compartida de la tabla para PDF; conservar valores/estilos entre preview y salida. |

Límites actuales comprobados: 1–50 columnas; `TableEngine` acepta como máximo 10.000 filas por ejecución; BUCKET exige muestras previamente agregadas en la rejilla común; fórmulas por columna con IDs estables. No asumir que referencias arbitrarias A1/rangos, funciones de hoja de cálculo, pivotes o formato condicional ya están soportados. La auditoría de PAR-01/PAR-26 documentará esos huecos y ampliará únicamente lo necesario, con compatibilidad de las definiciones existentes. La notación visual del frontend se traducirá al contrato del backend; no habrá una segunda semántica de cálculo en JavaScript.

El usuario podrá construir una hoja con datos de un dispositivo o combinar varios dispositivos y sus claves. La tabla servirá tanto para analizar/calcular como para componer el informe; se conservará como definición reproducible y se evaluará de nuevo para el periodo de cada ejecución.

| Área | Opciones y comportamiento obligatorio |
| --- | --- |
| Fuentes | Uno o varios dispositivos mediante selector autorizado o alias; varias claves por dispositivo; telemetría, atributos por scope, campos de entidad y constantes. Mostrar origen, clave, unidad y tipo de cada columna. |
| Disposición | Formato largo y ancho; columnas por dispositivo/clave o agrupación por dispositivo. Etiquetas configurables y grupos de cabecera. Añadir, duplicar, mover, redimensionar, ocultar y eliminar columnas. |
| Alineación temporal | Unión exacta por timestamp y unión por intervalos agregados; ventana común o propia donde sea compatible; zona horaria e intervalo explícitos. Elegir política para valores ausentes: vacío, cero o último valor con antigüedad máxima. Ningún relleno implícito ni emparejamiento por posición de fila. |
| Cuadrícula | Selección de celdas/rangos, navegación por teclado, copiar/pegar tabulado, arrastrar para rellenar fórmulas, deshacer/rehacer, fijar cabecera/columnas y vista virtualizada para conjuntos grandes. Edición de constantes y fórmulas; datos de dispositivos identificados como fuente de lectura. |
| Fórmulas | Barra de fórmulas, referencias a columnas/celdas/rangos, referencias relativas y absolutas, operaciones entre dispositivos y funciones numéricas, lógicas, fecha/hora y texto. Primera lista: SUM, AVG/AVERAGE, MIN, MAX, COUNT, IF, AND, OR, ROUND, ABS y tratamiento explícito de nulos; ampliar catálogo en la matriz. |
| Identidad y recálculo | Referencias internas por IDs estables aunque la presentación use A1/B2; renombrar/mover una columna no rompe fórmulas. Detectar ciclos, referencias borradas, errores de tipo y división por cero. Dependencias y orden de evaluación deterministas; mismo cálculo en preview y backend. |
| Transformaciones | Filtros por valor/condición, ordenación simple/múltiple, agrupación, subtotales/totales, agregación por dispositivo/periodo y tabla dinámica básica para elegir filas, columnas y medidas. Orden de filtros, cálculo y agregación definido y visible. |
| Formato | Número/fecha/porcentaje/texto, decimales, unidades, separadores y locale; fuente, color, fondo, alineación, bordes, altura/anchura, ajuste de texto y formato condicional por reglas/rangos. Combinar celdas en cabeceras/presentación sin alterar el esquema de datos. |
| Persistencia | Guardar/reabrir/importar/exportar fuentes, fórmulas, filtros, agrupaciones y estilos sin pérdida. Cambiar periodo refresca datos y recalcula conservando el diseño. Advertir al eliminar una fuente usada. |
| PDF | Render de valores calculados y estilos, cabeceras repetidas, agrupaciones/subtotales, control de ancho y saltos multipágina. Preview final debe coincidir con la salida. |
| CSV | Exportar todos los datos/valores calculados con orden, cabeceras, filtros y agregaciones configurados; CSV no conserva colores ni celdas combinadas. La UI explicará esa limitación al elegir formato. |
| Integridad | Editar la hoja no escribe telemetría ni atributos en dispositivos. Pegar contenido no ejecuta scripts ni fórmulas externas. Fórmulas mediante DSL validada, sin eval; límites de celdas, profundidad, tiempo y memoria. |

No se promete compatibilidad completa con archivos o funciones de Excel. La experiencia de edición se concreta con los controles anteriores; importación/exportación XLSX requerirá una tarea específica si se solicita. El alcance actual sigue siendo PDF/CSV.

Ejemplo de aceptación: seleccionar dispositivos A y B con `temperature` y `energy`, alinear por hora, calcular diferencia de temperatura y consumo total, aplicar una regla de color al superar un umbral, agrupar por día y mostrar subtotales. Cambiar el periodo, guardar/reabrir y generar PDF/CSV debe mantener las fórmulas y producir los mismos valores para el mismo snapshot. Probar también timestamps desalineados, datos ausentes, unidades incompatibles y pérdida de acceso a uno de los dispositivos.

## 3. Opciones compartidas y menús

| Área | Alcance obligatorio |
| --- | --- |
| Listado | Templates/Scheduling/Reports, filtros por tipo/formato, búsqueda, ordenación, paginación, selección, alta/importación, exportación, edición, borrado y programación según permisos. |
| Alta | Nombre, PDF/CSV, Report/Subreport y descripción; validación y tenant resuelto. Compatibilidad de plantillas HTML existentes. |
| Editor | Pantalla completa, catálogo buscable por grupos, tarjetas con miniatura, drag/drop, alternativa por teclado, selección, mover, duplicar, borrar y deshacer/rehacer. |
| Inspector | Propiedades contextuales; pestañas Content/Data/Layout u otras que corresponda; Apply/Decline conserva el borrador del documento. |
| Documento PDF | Papel A4/US Letter/US Legal/A5/A3/Tabloid observado, orientación, márgenes/unidades, fondo, cabecera/pie normal y primera página, activar/desactivar, colapsar, espacios y contenido. La ampliación local TABLOID se implementó en contrato, validación, worker y UI el 2026-09-24; la matriz registra su validación y mantiene pendientes las demás opciones de PAR-05. |
| Layout por bloque | Inventariar todos los controles: dimensiones, espaciado, alineación, fondos/bordes, comportamiento de paginación y visibilidad cuando estén presentes. |
| Tipografía | Familias disponibles, tamaño/unidad, peso/estilo, color, alineación y espaciado; mismas fuentes en diseñador y worker. |
| Datos | Entidad/alias, filtros, claves, scopes de atributos, transformaciones admitidas, valores vacíos y referencias inválidas. |
| Periodos | Heredado/propio/nativo, relativo/absoluto, presets, calendario, zona horaria, agregación e intervalo; mismas reglas en preview y salida. |
| Alias | Todos los tipos de filtro presentes, editor específico por tipo, creación desde el bloque y gestión global; referencias por ID estable. |
| Filtros | Nombre, key filters, tipos y operadores, valores/condiciones, composición y vista previa; revalidación de permisos en backend. |
| Variables | Sistema, entidad y datos; selección visual y sustitución tipada, sin ejecutar código del usuario. |
| Settings | Nombre, patrón de archivo, fecha por defecto, descripción y opciones de página por formato. |
| Versions | Historial y restauración de revisiones; integración con Git Sync existente para repositorio, rama y opciones observadas. |
| Preview/generación | Borrador sin guardar, errores por bloque, cancelación, progreso, página/zoom, generación de prueba y descarga; mismos datos y renderer. |
| Programación/resultados | Scheduler, zona horaria, ejecución autorizada, estado, historial, reintento/regeneración, descarga y retención. |

## 4. Arquitectura de implementación

1. **Registro de componentes**: cada entrada define ID, formatos/regiones permitidos, preset, schema, editor, validador, renderer y requisitos de datos. Los presets de branding y gráficos reutilizan primitivas cuando la matriz demuestre equivalencia.
2. **Modelo canónico versionado**: ampliar `ReportBlock` y `ReportDefinitionV2` con estilos y composiciones tipadas. Mantener IDs al editar; duplicar genera IDs nuevos. Migración explícita para definiciones anteriores. No usar `any` como contrato nuevo.
3. **Editor Angular**: shell de tres paneles, catálogo/miniaturas, Angular CDK drag/drop, command store y paneles adaptables; reutilizar selectores de entidad, tiempo, imágenes, colores y editor enriquecido existentes.
4. **Datos compartidos**: providers autorizados para entidades, atributos, series y alarmas; compiler temporal, tablas, fórmulas y snapshots existentes. Los subinformes reciben un contexto acotado y validado.
5. **Gráficos/widgets**: adaptar los componentes de gráficos existentes y definir datos congelados y protocolo de readiness. No ejecutar JavaScript arbitrario de widgets importados como vía de paridad.
6. **PDF/CSV**: renderers usan el mismo modelo/datos que preview. Worker PDF operativo con fuentes/recursos locales y límites; CSV streaming independiente del lienzo.
7. **Persistencia/automatización**: revisiones, import/export, scheduler, jobs y storage ya existentes se amplían donde falte comportamiento. Aislamiento por tenant/customer y autorización profunda permanecen obligatorios.

## 5. Fases, tareas y dependencias

Se empieza por el frontend, tal como pidió el usuario. Las opciones de diseño pueden validarse con fixtures; cada componente solo se marca terminado cuando se guarda/reabre y genera correctamente.

Estado de partida comprobado el 2026-09-24: `pdf-editor.model.ts` y `pdf-report-editor.component.ts` exponen cuatro tipos básicos (`HEADING`, `RICH_TEXT`, `IMAGE`, `PAGE_BREAK`). Esto no acredita paridad de esos cuatro inspectores ni de su salida; el resto del catálogo PDF aún exige contratos, inspectores y renderers según las tareas PAR. PAR-01 debe volver a medir este estado antes de implementar para evitar dar por terminada una opción basándose en el nombre del bloque.

Seguimiento del 2026-09-25: la auditoría local PAR-01 del servidor (revisión `0d2340f54`) distingue contrato, editor y renderer. PAR-03 incorpora catálogo agrupado/buscable y navegación por teclado sobre los cuatro bloques disponibles; conserva pendientes arrastre, miniaturas y cobertura visual. Las pruebas de persistencia PostgreSQL y salida desde la plantilla recuperada se registran en el expediente del servidor (revisión `0d2340f54`); no sustituyen el flujo autenticado desde UI ni cierran PAR-01/23.

Seguimiento del 2026-09-28: el editor deriva su catálogo de un registro único de capacidades para los cuatro bloques básicos, con regiones permitidas. PAR-03/04 avanza con arrastre/reordenado entre cuerpo/cabecera/pie, selector de región, Alt + flechas, conservación de IDs/campos adicionales, foco y undo/redo. Esto es una base acotada de PAR-02: estilos comunes, presets, composición/anidación, Apply/Decline y catálogo completo siguen pendientes. Las validaciones dirigidas y el gate UI → DB → PDF se detallan en `VALIDACION_2026-09-28_ES.md` del servidor (revisión `0d2340f54`).

| Tarea | Entrega verificable | Dependencias | Área |
| --- | --- | --- | --- |
| PAR-00 | Matriz exhaustiva por control, capturas de cada pestaña/diálogo y fixtures de referencia; registrar opciones condicionales pendientes hasta cerrarlas. | ninguna | investigación/QA |
| PAR-01 | Auditar estado real de tareas REPORT existentes y mapear cada opción a código; corregir build reproducible y smoke de contenedor. Verificar/configurar worker REPORT-009 existente para las pruebas posteriores. | ninguna | integración |
| PAR-02 | Registro, schema de estilos/composición/presets y fixtures de round-trip; estrategia de migración. | PAR-00, PAR-01 | modelo/API |
| PAR-03 | Shell frontend: catálogo agrupado, búsqueda, miniaturas, lienzo y panel contextual, responsive/teclado y temas. | PAR-00 | frontend |
| PAR-04 | Store de comandos, arrastre entre regiones, anidación, duplicado, undo/redo, Apply/Decline y cambios sin guardar. | PAR-02, PAR-03 | frontend |
| PAR-05 | Inspector común de Layout/tipografía/colores; configuración de página y primera página. | PAR-02, PAR-03 | frontend |
| PAR-06 | Selectores globales de alias/filtros/variables/periodos con todos los controles de la matriz. | PAR-02, PAR-03 | frontend/datos |
| PAR-07 | Heading, Rich text e Image completos (C01–C03), saneamiento y round-trip. | PAR-04, PAR-05, PAR-06 | frontend/PDF |
| PAR-08 | Composiciones Text section/Text+image/Image+text/Split view (C04–C06, C31). | PAR-07 | frontend/PDF |
| PAR-09 | Página, fecha, divisor y salto (C32–C35), cabecera/pie y paginación real. | PAR-05, PAR-07 | frontend/PDF |
| PAR-10 | Presets Branding completos (C23–C30), editables sin perder estructura. | PAR-08, PAR-09 | frontend/PDF |
| PAR-11 | Entity table PDF/CSV (C07/CSV01), columnas, orden, formato y preview. | PAR-06, PAR-05 | frontend/datos/render |
| PAR-12 | Time series table PDF/CSV (C08/CSV02), ventanas, agregación, intervalos y columnas. | PAR-11 | frontend/datos/render |
| PAR-13 | Alarm table PDF/CSV (C09/CSV03), todos los filtros y columnas. | PAR-11 | frontend/datos/render |
| PAR-14 | Subreport PDF/CSV (C10/CSV04), contexto, selección, ciclos, profundidad y composición. | PAR-08, PAR-11–13 | frontend/API/render |
| PAR-15 | Motor gráfico compartido: fuentes, series, comparación, ejes, umbrales, leyenda y snapshots. | PAR-06, PAR-12 | frontend/render |
| PAR-16 | Time series/Line/Bar/Point (C12–C15), todos sus controles específicos. | PAR-15 | frontend/render |
| PAR-17 | State/Bar labels/Range/Bars (C16–C19), todos sus controles específicos. | PAR-15 | frontend/render |
| PAR-18 | Pie/Doughnut/Horizontal doughnut (C20–C22), variantes y valores extremos. | PAR-15 | frontend/render |
| PAR-19 | Dashboard snapshot (C11): estado, parámetros, zona, periodo, readiness, preview y prueba. | PAR-06, PAR-01 (worker) | frontend/API/worker |
| PAR-20 | Listados/menús, alta, import/export, duplicación, revisiones y Git Sync; integración con Scheduling/Reports. | PAR-02, PAR-03 | frontend/API |
| PAR-21 | Worker y preview final configurados; descargas y generación PDF/CSV por bloques y documentos compuestos. | PAR-07–19 | operación/render |
| PAR-22 | Programación y Rule Engine con componentes nuevos, cuotas, errores, cancelación y reintentos. | PAR-21, PAR-20 | backend |
| PAR-23 | Paridad visual/funcional por opción, seguridad, rendimiento y regresión legacy; cero opciones sin validar, incluida tabla enriquecida. | PAR-00–22, PAR-28 | QA |
| PAR-24 | Versión, `upgrade-nf.sh`, prueba de actualización/restauración, imagen limpia y despliegue con smoke estable. | PAR-23 | release |
| PAR-25 | Editor de hoja: cuadrícula virtualizada, selección/rangos, teclado, portapapeles, relleno, encabezados, fijación y undo/redo. Auditar un componente de grid existente antes de añadir dependencia. | PAR-04, PAR-11, PAR-00 | frontend |
| PAR-26 | Conectar fuentes multidispositivo y columnas a ReportTableDefinition/TableDataProvider/TableEngine existentes; exponer EXACT/BUCKET y límites. Identificar y extender solo huecos de nulos/unidades/agrupaciones/pivote. | PAR-12, PAR-25 | frontend/integración |
| PAR-27 | Barra de fórmulas y diagnósticos sobre TableFormulaPlan/ArithmeticExpression y preview existentes. Traducir referencias visuales a IDs; extender solo funciones/rangos y formato condicional ausentes. | PAR-26, PAR-05 | frontend/integración |
| PAR-28 | Tabla enriquecida C36/CSV05 completa: persistencia, preview común, PDF multipágina y CSV de valores calculados, límites y pruebas. | PAR-27, PAR-21 | render/QA |

Orden de entrega: base y shell → controles compartidos → texto/imágenes/layout → tablas PDF/CSV y hoja enriquecida → gráficos → dashboard/subinformes e integración → paridad y release. La cuadrícula y los cálculos pueden avanzar desde PAR-12; su aceptación de salida espera PAR-21. PAR-19 puede avanzar cuando el worker esté listo; PAR-20 puede avanzar junto a los bloques. Cada tarea tendrá un commit lógico con resultados y pendientes reales; no crear una aprobación adicional entre tareas que ya estén autorizadas.

Las áreas indican ownership técnico. La ejecución en paralelo se decidirá según archivos compartidos y autorización aplicable; no presupone que haya subagentes activos.

## 6. Relación con el trabajo previo

Reutilizar y verificar REPORT-010/011 (builders), REPORT-012/013 (tablas/fórmulas), REPORT-008/009 (worker), REPORT-PREVIEW-* (preview), REPORT-016/017/020 (automatización, outputs y cuotas), y contratos/permisos ya implementados. Comprobar commits y tests del expediente antes de declarar una dependencia satisfecha. Las nuevas tareas PAR completan opciones ausentes; no reinician todo el subsistema.

## 7. Aceptación por componente y opción

Para cada C01–C35 y CSV01–CSV04, adjuntar evidencia de:

1. Añadir desde catálogo por arrastre y teclado; seleccionar y abrir todas las pestañas y diálogos.
2. Cambiar cada control y combinación condicional de la matriz; validar errores, mínimos/máximos, vacío y valores por defecto.
3. Aplicar/descartar, mover, duplicar, borrar y deshacer/rehacer; comprobar IDs y referencias.
4. Guardar, recargar, exportar/importar y editar otra vez sin pérdida de opciones.
5. Preview y salida final con los mismos datos congelados; verificar texto, valores, estilos, fechas y paginación o estructura CSV.
6. Roles autorizados y denegados, cambio de tenant/customer, entidad/recurso eliminado y revocación de permisos.
7. ES/EN, branding, temas y anchos de escritorio/tablet; sin controles cortados ni claves de traducción literales.
8. PDF: cada opción del inspector debe mapear a una ruta persistida y a un resultado verificable en el documento final. Comparar diseño, preview PDF y archivo generado con el mismo periodo, zona, datos y recursos; registrar diferencias de geometría, fuentes, colores, columnas, leyendas, saltos, cabeceras/pies y número de páginas.
9. PDF: probar los comportamientos particulares de cada componente y región, no solo su presencia: primera página frente a páginas siguientes, varias páginas, elementos vacíos o extensos, composición anidada, reordenación, clonado y referencias rotas. Una variante o preset conserva sus propias opciones y orden al serializar.

Fixtures mínimos: dos tenants, customers distintos, dispositivos/activos con datos numéricos/texto/booleanos y huecos, atributos en cada scope, alarmas con estados/severidades variadas, imágenes, dashboard con estado y dos subinformes. Casos temporales: zona Europe/Madrid con DST, UTC, rangos vacíos y amplios. Documentos: texto largo, imágenes grandes, tabla multipágina, gráficos sin datos, subinforme circular y todos los componentes juntos.

La matriz debe distinguir `observado`, `implementado`, `probado UI`, `probado salida` y `aceptado`; un checkbox global por componente no sustituye cobertura por opción. Si un control de la referencia no es viable, registrar el motivo, el efecto perdido y la alternativa antes de pedir una decisión explícita: no ocultarlo ni contarlo como paridad. El cierre exige 35/35 PDF y 4/4 CSV de referencia, más la tabla enriquecida C36/CSV05 solicitada, con todas sus filas aceptadas o una diferencia expresamente acordada con el usuario. PAR-23 publicará el recuento de filas por estado y los enlaces a fixtures/PDF de evidencia por componente.

## 8. Gate operativo tras el incidente de arranque

El 2026-09-23 un empaquetado parcial de `application` mezcló clases de aplicación con dependencias locales antiguas: faltaba `RuleEngineReportGenerationService` en el classpath. Omitir `testCompile` ocultó una señal de incompatibilidad. Se recuperó el servicio con la imagen anterior.

Para nuevas imágenes: limpiar los módulos backend, compilar el reactor `application -am` con dependencias coherentes, incluir el frontend validado y comprobar el JAR empaquetado. Antes de retirar la recuperación: arranque completo de Spring, HTTP de login/Reporting y API, cero reinicios durante observación, marker de esquema y un flujo autenticado de guardado/generación. Un contenedor en estado `running` o un código de salida 0 del launcher no bastan.

Cada incremento de versión genera `scripts/nodeforia/upgrades/<version>/upgrade-nf.sh`, incluso si solo verifica compatibilidad de esquema. Probar en copia de datos, conservar recuperación hasta validar la nueva instancia y documentar imagen/digest/comandos.
