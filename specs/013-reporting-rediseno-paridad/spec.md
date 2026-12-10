# Spec 013 — Rediseño Reporting y paridad con referencia

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Usar 007–012 como base; resolver precedencia de ventanas y zonas horarias entre ejecución, plantilla y bloque.

**Aceptación adicional en Edge.** Comparar el mismo informe y ventana en servidor y Edge: preview, PDF, CSV y descarga; documentar diferencias de disponibilidad local.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

Estado histórico en NodeForIA: implementada (2026-11-01, validación QA en copia con imagen `nodeforia/nf-postgres:0.4.22-dev-20261101`).

## Contexto y objetivo

Reporting necesita un rediseño integral: paridad con el editor de referencia (35 componentes PDF + 4 CSV + tabla enriquecida C36/CSV05 tipo hoja de cálculo), ventana temporal unificada en plantilla/ejecución/planificador/nodo, borrado de informes generados, builder CSV equiparado al configurador de tablas, captura de dashboards con readiness de datos y retirada del formato HTML como salida (con limpieza respaldada de históricos). El objetivo es una experiencia coherente de diseño, generación y automatización, con el backend como autoridad de cálculo.

## Usuarios / actores

- TENANT_ADMIN / TENANT_CONFIGURATOR: plantillas, planificación y cadena de reglas.
- CUSTOMER_ADMIN / CUSTOMER_CONFIGURATOR: edición y generación en su ámbito.
- CUSTOMER_VIEWER / CUSTOMER_OPERATOR: consumo y descarga de informes generados.

## Historias de usuario

- H1: Como configurador quiero definir una ventana temporal general de plantilla y que cada ejecución pueda sustituirla sin tocar la plantilla.
- H2: Como administrador quiero programar informes PDF eligiendo plantilla y período, y usar el nodo «Generar informe» con plantilla/período fijos o del mensaje anterior.
- H3: Como configurador quiero el mismo configurador de columnas/fórmulas en PDF y CSV, con preview igual a la descarga.
- H4: Como configurador quiero incrustar una captura de dashboard que espere a los datos reales antes de renderizar.
- H5: Como administrador quiero eliminar informes generados (registro + archivo) y retirar HTML como formato de salida con limpieza segura.

## Requisitos funcionales (criterios de aceptación en EARS)

- RF-1: CUANDO se crea o edita una plantilla, EL SISTEMA muestra la pestaña/resumen «Ventana temporal del informe» con relativo/calendario/fechas fijas y zona horaria, con precedencia ejecución → plantilla y herencia REPORT/OWN/NATIVE por bloque.
- RF-2: CUANDO se programa un evento o se ejecuta el nodo, EL SISTEMA permite plantilla y período configurados o recibidos del mensaje, persiste fechas efectivas, zona y origen, y rechaza entradas inválidas con Failure diagnóstico.
- RF-3: SI el formato solicitado es HTML, ENTONCES EL SISTEMA lo rechaza en creación, edición, planificador y generación; los históricos/archivos HTML se limpian tras respaldo verificable e idempotente.
- RF-4: CUANDO se construye un CSV, EL SISTEMA reutiliza el configurador de tabla (columnas, entidades, fórmulas, constantes, agregación, política de muestras) y produce las mismas filas en preview y descarga.
- RF-5: CUANDO un bloque de captura de dashboard se renderiza, EL SISTEMA espera la señal de datos listos (alias, suscripciones, primeras respuestas), con timeout y diagnóstico, y nunca devuelve imagen vacía como éxito.
- RF-6: CUANDO se borra un informe, EL SISTEMA elimina registro y archivo gestionado de forma idempotente, protege estados QUEUED/RUNNING y respeta aislamiento tenant/propietario.
- RF-7: EL SISTEMA avanza hacia la paridad con los 35 componentes PDF y 4 CSV de referencia más la tabla enriquecida C36/CSV05, con matriz de control a control (`observado`→`aceptado`).

## Requisitos no funcionales

- CSV en streaming, sin cargar datasets en RAM; fórmulas solo con el DSL validado existente (sin `eval`).
- Captura con acceso temporal ligado a usuario/tenant/trabajo, sin credenciales permanentes ni URLs públicas.
- Compatibilidad: migración explícita de plantillas/configuraciones existentes; upgrade con `bump_version.py` probado en copia.
- Idioma ES/EN, temas claro/oscuro, accesible por teclado y responsive.

## Casos límite

- DST Europe/Madrid, rangos vacíos/amplios y fechas inválidas en resolución temporal.
- Timestamps desalineados, datos ausentes y política de relleno explícita en C36/CSV05.
- Dashboards sin datos, recursos externos lentos/caídos, widgets con error y timeout de captura.
- Trabajos en curso durante la limpieza HTML; referencias huérfanas de storage; plantillas/programaciones HTML inventariadas para adaptación, nunca borradas por extensión.

## Fuera de alcance

- Captura de widget individual (solo dashboard completo en esta fase).
- Importación/exportación XLSX para la tabla enriquecida.
- Conversión arbitraria de diseños PDF a CSV; compatibilidad total con Excel.
- Cancelación de trabajos en curso (función separada del borrado).

## Criterios de finalización

- Suites editor/backend/nodo/captura en verde; QA en copia de BD; generación manual, scheduler y regla con igual período efectivo; PDF/CSV inspeccionados (no solo HTTP 200); despliegue validado y entrada en histórico.

## Dudas abiertas

- Recuento final de filas de la matriz PAR por estado antes de declarar paridad completa (PAR-23).
- Ampliaciones concretas del catálogo de funciones de la hoja C36/CSV05 tras la auditoría de huecos.
