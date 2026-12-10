# Spec 010 — Tablas de datos en informes

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Conservar el DSL, el ámbito de entidad y el instante de evaluación con datos locales.

**Aceptación adicional en Edge.** Comparar la tabla de una misma ventana congelada en preview y PDF, con columnas calculadas, datos ausentes y entidades de otro cliente excluidas.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

Estado histórico en NodeForIA: implementada

## Contexto y objetivo
Los informes PDF deben incluir tablas con datos de telemetría y atributos de entidades, calculadas en tiempo de generación. Se requiere un motor de tablas que soporte columnas calculadas mediante un DSL seguro, modo temporal congelado para snapshots consistentes, y una fila por entidad con campos/atributos/últimos valores. El objetivo es ofrecer informes tabulares profesionales sin necesidad de exportar a Excel.

## Usuarios / actores
- TENANT_ADMIN, TENANT_CONFIGURATOR, CUSTOMER_ADMIN, CUSTOMER_CONFIGURATOR (diseño de tablas en plantillas).
- CUSTOMER_OPERATOR, CUSTOMER_VIEWER (visualización de informes generados).

## Historias de usuario
- H1: Como configurador quiero definir columnas con nombre, tipo (campo, atributo, último valor, constante, fórmula) y estilo para presentar datos de múltiples entidades.
- H2: Como configurador quiero escribir fórmulas en un DSL seguro (suma, promedio, condicionales) para crear columnas calculadas sin exponer código arbitrario.
- H3: Como configurador quiero congelar la ventana temporal de la tabla para que todos los datos sean del mismo instante o intervalo.
- H4: Como configurador quiero previsualizar la tabla con datos reales antes de insertarla en el informe.
- H5: Como operador quiero que el PDF final muestre una tabla con estilos corporativos (colores, bordes, zebra) y datos actualizados.

## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: CUANDO el usuario añade un bloque TABLE en el editor PDF, EL SISTEMA muestra un modal de configuración con pestañas: columnas, estilos, datos.
- RF-2: SI el usuario define una columna de tipo fórmula, ENTONCES EL SISTEMA valida la expresión DSL en frontend y backend antes de guardar.
- RF-3: MIENTRAS el usuario configura la tabla, EL SISTEMA muestra una previsualización con datos de muestra o reales según el modo seleccionado.
- RF-4: EL SISTEMA genera una fila por cada entidad seleccionada, con columnas para campos, atributos, últimos valores y constantes.
- RF-5: CUANDO el usuario activa el modo temporal congelado, EL SISTEMA fija `startTs`/`endTs` para todas las consultas de la tabla y muestra un indicador de congelado.
- RF-6: SI la fórmula DSL contiene operaciones no permitidas (funciones externas, acceso a variables globales), ENTONCES EL SISTEMA rechaza la expresión y muestra el error.
- RF-7: CUANDO se genera el PDF, EL SISTEMA ejecuta las fórmulas en backend (`TableFormulaPlan`, `ArithmeticExpression`) y sustituye los valores en la tabla.
- RF-8: EL SISTEMA permite guardar snapshots privados de la configuración de tabla para reutilizar en otras plantillas.

## Requisitos no funcionales
- El DSL de fórmulas se evalúa en sandbox Java sin acceso a reflexión ni clases externas.
- Las consultas de telemetría se hacen por lotes (batch) para evitar N+1 en entidades numerosas.
- El preview compartido se almacena en caché Redis con TTL de 5 minutos.

## Casos límite
- Entidad sin datos en la ventana: la fila muestra "—" en columnas de último valor.
- Fórmula con división por cero: el resultado es "N/A" y se registra en log.
- Tabla con más de 100 entidades: el preview muestra las primeras 20 y avisa de truncamiento.
- Columna calculada que referencia a otra columna calculada: se resuelve en orden topológico, detectando ciclos y rechazando la tabla.

## Fuera de alcance
- Gráficas embebidas dentro de celdas de tabla.
- Exportación a Excel/CSV desde el editor de tablas (ya existe en reporting CSV).
- Edición de datos en la tabla (las tablas son de solo lectura).

## Criterios de finalización
- Todos los RF con test en verde (Karma + backend).
- Demo manual: crear tabla con 3 columnas (nombre, atributo, fórmula promedio de telemetría), congelar ventana, generar PDF y verificar cálculos.

## Dudas abiertas
- [NECESITA ACLARACIÓN] ¿Se permitirán tablas dinámicas con número variable de columnas según metadatos de la entidad?
