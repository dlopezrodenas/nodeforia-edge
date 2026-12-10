# Guía estética de frontend NodeForIA

## Referencia aprobada

El usuario ha establecido el 9 de octubre de 2026 la estética de los [ocho SVG de tablas enriquecidas](../buildReportImages/tablas%20enriquecidas/README.md) como referencia para los trabajos futuros de frontend. Leer esta guía antes de modificar interfaces y consultar los SVG pertinentes. Aplicar sus patrones en componentes nuevos y en las pantallas que se modifiquen, conservando la integración con la plataforma.

Los SVG definen la apariencia; el README describe las funciones e interacciones. Sus sugerencias de React no aplican: NodeForIA utiliza Angular en `ui-ngx`. Reutilizar componentes, iconos, editor y mecanismos de temas existentes.

## Colores y tipografía

| Uso | Referencia |
| --- | --- |
| Cabeceras de diálogo y acciones principales | Verde oscuro `#0D4F3C` |
| Interacción y hover | Verde medio `#1A5F4A` |
| Bordes destacados y separadores | Verde suave `#4A9B7F` |
| Acentos, foco y posición de inserción | Dorado `#D4AF37` |
| Fondo de diálogo | Blanco `#FFFFFF` |
| Tarjetas, paneles y filas alternas | Gris claro `#F8F9FA` |
| Texto principal | `#212529` |
| Texto de cuerpo | `#495057` |
| Labels y texto secundario | `#6C757D` |
| Bordes de campos | `#DEE2E6` |
| Error / éxito | `#DC3545` / `#28A745` |

Usar Inter con fallback `system-ui, -apple-system, sans-serif`. Títulos de 16–20 px y peso 600; cuerpo de 14 px; labels de 12–13 px y peso 500; detalles de 11–12 px. Reservar monospace para expresiones. Mantener jerarquía, espaciado y alineación de las referencias.

Los SVG muestran botones de aplicar/guardar verdes con texto blanco. El README menciona también primarios dorados: para estos diálogos prevalece la apariencia de los SVG; el dorado sirve como acento. Comprobar contraste real, especialmente en texto pequeño y estados deshabilitados.

## Composición y componentes

- Diálogos con cabecera verde, título blanco, descripción secundaria y cierre a la derecha; contenido claro y acciones alineadas a la derecha en el pie.
- Secciones con título e icono, aire entre grupos y divisores discretos. Campos relacionados en dos columnas cuando hay espacio.
- Tarjetas de columna compactas: asa de arrastre, icono circular de tipo, alias destacado, resumen secundario y acciones de configurar/eliminar. Evitar convertirlas en formularios densos con todos los campos a la vista.
- Configuración individual en un diálogo con selector visual de cuatro tipos y campos específicos debajo. Telemetría verde, fórmula amarilla, tiempo azul y constante gris.
- Campos con labels visibles, borde suave y búsqueda en selectores de entidad/clave. Mostrar último valor y antigüedad cuando se disponga de datos reales.
- Fórmulas en editor con números de línea, referencias rápidas y ayuda contextual. La ayuda debe describir exclusivamente funciones soportadas.
- Estilos de tabla en sección colapsable, con cabecera y filas separadas y vista previa. Respetar fuente, tamaños, colores y alternancia configurados al renderizar la tabla.
- Iconos de la biblioteca existente equivalentes a los dibujos del SVG; los emojis del documento expresan el concepto, no obligan a introducir emojis en producción.

## Interacción, temas y accesibilidad

Tarjetas en hover con fondo `#E9ECEF` y borde verde suave; durante arrastre, opacidad 60 %, borde/indicador dorado; selección con borde dorado de 2 px y fondo `#FFFBF0`. Reordenación mediante asa y alternativa de teclado. Transiciones discretas de 100–300 ms y respeto a `prefers-reduced-motion`.

Errores junto al campo, sin depender solo del color; aplicar deshabilitado mientras existan errores y estado de carga visible al procesar. Labels accesibles, foco visible y navegación con Tab, Shift+Tab, Enter y Escape. Mantener contraste WCAG AA: 4,5:1 en texto normal y 3:1 en texto grande.

Desktop: diálogo centrado de hasta 900 px y ayuda lateral. Tablet: pantalla completa con padding de 20 px y campos en una columna. Móvil: pantalla completa y, para tablas, pestañas General/Columnas/Tiempo/Estilos. Evitar desbordamientos y conservar acciones accesibles.

Los colores anteriores describen el tema claro de referencia. Integrarlos mediante tokens y estilos locales siguiendo el tema existente; comprobar también el tema oscuro. Evitar estilos globales que alteren otras pantallas.

En diálogos Angular Material, comprobar la apariencia dentro del overlay real: las plantillas pueden renderizar fuera del host del componente, por lo que `:host-context` por sí solo no garantiza el tema oscuro. Usar una clase de panel específica y tokens del componente; acotar cualquier selector del overlay a ese panel. Definir explícitamente color y alineación del título y de las acciones para evitar interferencias de estilos globales. Comparar capturas reales con los SVG además de compilar.

## Referencias concretas

1. [Diálogo principal](../buildReportImages/tablas%20enriquecidas/01-dialogo-principal.svg): jerarquía, cabecera, tarjetas y pie.
2. [Telemetría](../buildReportImages/tablas%20enriquecidas/02-modal-configuracion-columna.svg): selector de tipo, entidades, claves y formato.
3. [Fórmula](../buildReportImages/tablas%20enriquecidas/03-modal-formula.svg): editor, ayuda y referencias rápidas.
4. [Constante](../buildReportImages/tablas%20enriquecidas/04-modal-constante.svg): valor y tipo de dato.
5. [Tiempo](../buildReportImages/tablas%20enriquecidas/05-modal-time.svg): formato y opciones temporales.
6. [Ventana temporal](../buildReportImages/tablas%20enriquecidas/06-ventana-tiempo.svg): modos, duración, zona y agregación.
7. [Estilos](../buildReportImages/tablas%20enriquecidas/07-estilos-tabla.svg): controles y vista previa de tabla.
8. [Ayuda](../buildReportImages/tablas%20enriquecidas/08-ayuda-formulas.svg): panel contextual compacto.

Respetar la estética sin reproducir errores de geometría: el SVG de tiempo solapa acciones y opciones. El layout implementado debe mantenerlas separadas.

## Regla funcional confirmada para tablas

La tabla de tiempos define las filas. Para cada tiempo, cada telemetría toma la muestra más reciente con fecha menor o igual al tiempo de la fila. Se repite ese valor hasta disponer de otra muestra válida. Si no existe muestra anterior o coincidente, la celda queda sin dato. Este es el comportamiento predeterminado PREVIOUS; no rellenar con cero. Desde la ampliación solicitada el 10 de octubre, las opciones avanzadas permiten elegir explícitamente NEXT («Primer dato posterior»): usar la primera muestra con fecha mayor o igual al tiempo de la fila; si no existe, dejar la celda sin dato. La muestra posterior de apoyo no añade filas fuera de la ventana.

## Validación de futuros cambios

Comparar la pantalla con el SVG correspondiente: composición, jerarquía, colores, tipografía, campos, tarjetas y acciones. Documentar cómo abrirla, datos mínimos y comportamiento esperado. Revisar estados vacío/carga/error, teclado, tema claro/oscuro y tamaños desktop/tablet/móvil; comprobar que no haya solapamientos ni desbordamientos. Ejecutar el build frontend cuando se modifique código y las pruebas apropiadas a la lógica cambiada. Registrar resultados y diferencias justificadas en el expediente y el histórico.

## Homogeneidad de bloques de reportes

Cada bloque del editor PDF debe presentar la misma acción de eliminación, con icono de papelera, etiqueta accesible, foco dorado y respuesta visual coherente. La acción opera sobre el bloque pulsado, incluso si otro está seleccionado; Deshacer restaura el orden. Los hijos de TWO_COLUMNS mantienen este patrón dentro de cada columna.

Las ventanas de propiedades y edición de contenido reutilizan la estructura de las tablas: cabecera verde #0D4F3C con título/blanco y cierre accesible; contenido con tarjetas #F8F9FA, campos blancos y bordes #DEE2E6; acciones secundarias neutras y principal verde. Mantener Inter, espaciado, adaptación a pantalla completa y tokens oscuros. La galería de imágenes abierta desde un reporte recibe el mismo patrón con una clase de panel acotada (`nf-block-gallery`); revisar contraste de iconos y fondo interior real, porque los componentes compartidos aplican sus propios colores. No extender estos selectores a la galería general de la plataforma.

## Apariencia global y temas (spec 015)

La identidad visual es **única para toda la plataforma**, con variante clara y oscura derivadas de la misma apariencia publicada. No existe personalización por usuario ni por tenant dentro de NodeForIA: el único control de apariencia es el botón claro/oscuro (`nf-theme-toggle`), que alterna de forma **transitoria** — sigue `prefers-color-scheme` al cargar y durante la sesión, y no persiste nada.

### Verde y dorado: valores iniciales, no obligatorios

`#0D4F3C` (verde profundo), `#1E6B52` (verde medio), `#2E8B6B` (primario del tema oscuro), `#D4AF37` (dorado de acento), `#1B2B24` (superficie oscura) y `#121A17` (fondo oscuro) son los **valores iniciales aprobados en los mockups** de la spec 015. Son configurables: la herramienta externa `scripts/nodeforia/appearance-studio/` permite preparar otras paletas y, al publicarlas, estas cifras cambian. **Ninguna vista debe codificar literalmente esos colores**: se consumen mediante los tokens `--nf-theme-*` (claro) y sus variantes oscuras, definidos en `theme.scss` y alimentados por la apariencia compilada (`appearance.generated.scss`) cuando existe.

### Qué puede tocar una apariencia y qué no

- **Sí define**: colores principales y secundarios, logotipos e imágenes (estáticas o decorativas), familias y tamaños de letra, iconos, espacios, bordes y presentación del menú (RF-8).
- **No define**: jerarquía ni orden relativo de las opciones del menú, campos, operaciones, datos ni permisos. Las pantallas propias (menús, ventanas reales, acceso, recuperación, 2FA) solo reciben cambios estéticos; el contenido editable de dashboards y widgets de clientes se conserva intacto.

### Precedencia de identidad (compilada > ejecución)

Con identidad publicada, `BrandingService` no sobrescribe título, favicon ni variables `--nf-brand-*`; `appTitle` y el botón primario siguen la apariencia compilada (`styles.scss` fija `--mat-button-filled-container-color: var(--nf-theme-primary)` cuando `$nf-appearance-compiled` es verdadero). Sin identidad compilada —estado actual en desarrollo— mandan los valores iniciales de `theme.scss` y el branding de ejecución solo para recursos/URLs. La publicación es un paso explícito y recuperable (`publish.mjs`, manifiesto con `sha256`, respaldos `.nf-backup`); el reinicio real se valida en T17.

### Contraste mínimo (WCAG 2.2 AA)

Toda combinación publicada debe mantener 4,5:1 en texto normal y 3:1 en texto grande y elementos no textuales relevantes. Referencias de la paleta inicial: blanco sobre `#0D4F3C` ≈ 9,5:1; **blanco sobre `#2A8064`** (primario del tema oscuro) ≈ 4,8:1; texto oscuro sobre `#D4AF37` ≈ 8,5:1. Por eso el escalón 500 del tema oscuro se oscureció hasta `#2A8064` y conserva etiqueta blanca: la versión inicial `#2E8B6B` con blanco se quedaba en 4,18:1 y obligaba a un texto oscuro que, al propagarse por `500-contrast`, oscurecía títulos de barra, menú lateral y pestañas sobre fondos de marca. `BrandingService` calcula además `--nf-brand-button-text-color` (blanco/negro según luminancia) cuando el botón toma un color de marca claro.

### Ámbito de clases y Tailwind

`body` conserva **siempre** `nf-default`: es el ámbito de las utilidades Tailwind (`important: ".nf-default"` en `tailwind.config.js`) y del CSS de dashboards/widgets. El modo oscuro no la retira; **superpone** `nf-dark`. Retirar `nf-default` desactiva `flex`, `flex-1`, etc. y colapsa la maquetación de cualquier vista (error detectado en la revisión visual de T14). Al acotar estilos por tema, usar `nf-dark` como clase adicional, no como sustituta de `nf-default`.

### Etiquetas de tema en los locales

Los rótulos accesibles del botón de tema son claves de traducción (`common.switch-to-dark-theme` / `common.switch-to-light-theme`, resueltas con `| translate` en `theme-toggle.component.html`), presentes en `es_ES`/`en_US` y en los 27 locales restantes (respaldo en inglés donde aún no se ha traducido). `yarn check:i18n` debe permanecer exitoso tras cualquier cambio de etiqueta.

### Estado de la renovación por familias

- **Pantallas de acceso** (login, recuperación, restablecimiento, enlace caducado, 2FA): revisadas y rediseñadas estéticamente en las instancias T14/T15 de la tanda de acceso; los formularios conservan campos, operaciones y permisos.
- **Vistas autenticadas**: revisadas en claro y oscuro por familia durante T14 (shell y SYSADMIN, entidades y administración de Tenant, automatización/Reporting/notificaciones y familia Cliente) y medidas en T15 (17 rutas × 5 anchos, contraste AA sin incidencias). Las correcciones aplicadas están descritas en las secciones anteriores. **Las tarjetas blancas del Inicio de cada rol pertenecen al tema del dashboard (contenido editable, RF-7) y no a la identidad de la plataforma.** Al añadir una vista nueva, repetir la revisión claro/oscuro y sus estados (vacío/carga/error/deshabilitado) antes de darla por terminada.
- **Gateways para Clientes**: disponible desde la spec 016. El menú y la ruta se muestran solo a `CUSTOMER_ADMIN` (`MANAGE_CUSTOMER_ENTITIES`) y el listado filtra en servidor por el Cliente del usuario; el resto de roles Cliente no lo ven ni acceden por URL. La pantalla es de listado y alta/borrado de gateways propios: **no expone configuración del gateway** (credenciales de conexión, dispositivos hijos, conectores, comandos, logs ni RPC), salvo el token propio, que es legible con el permiso existente. El dashboard asociado es una copia derivada del de Tenant (solo lectura, sin acciones bloqueadas).
