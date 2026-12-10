# Spec 015 — Menús por grupo de rol y personalización visual global

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Aplicar grupos de rol y tokens de apariencia a la shell Edge. Usar los tres SVG adjuntos y respetar las dependencias de aislamiento de 016.

**Aceptación adicional en Edge.** Comprobar navegación y acceso directo por rol, escritorio y móvil, ambos temas, accesibilidad y claves de todos los locales Edge.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

Estado histórico en NodeForIA: implementada (2026-11-01, T26 cerrada: aria-label en botones icono de tablas y barras compartidas).

## Contexto y objetivo

NodeForIA necesita una navegación que responda al grupo de rol de cada usuario y una identidad visual consistente. Actualmente hay botones y cabeceras azules que no siguen el color principal elegido. Se desea renovar todas las pantallas propias de la plataforma, incluidas las interiores y las de entrada, no solo el menú.

La identidad visual será única para toda la plataforma, con variantes clara y oscura de la misma identidad. Una herramienta externa a NodeForIA, pero incluida en este proyecto, permitirá preparar los cambios de identidad. Una configuración inválida no se publicará y una apariencia nueva solo se aplicará tras reiniciar NodeForIA. NodeForIA mostrará el resultado y ofrecerá únicamente un botón para alternar entre claro y oscuro, no controles para modificar la identidad visual.

Las referencias visuales iniciales aprobadas son los tres mockups de menú, pantalla interior y personalización global de esta spec. La dirección elegida es visual y expresiva, sin sacrificar legibilidad ni acceso por teclado. El verde y el dorado son colores iniciales de referencia, no colores obligatorios: la apariencia global podrá sustituirlos.

## Usuarios

- **SYSADMIN:** administración del sistema.
- **TENANT_ADMIN y TENANT_CONFIGURATOR:** usuarios del grupo Tenant, sujetos a sus permisos efectivos.
- **CUSTOMER_ADMIN, CUSTOMER_CONFIGURATOR, CUSTOMER_OPERATOR y CUSTOMER_VIEWER:** usuarios del grupo Clientes, sujetos a sus permisos efectivos.
- **Responsable de identidad visual:** prepara fuera de NodeForIA la apariencia compartida que se publicará para todos los usuarios.

## Historias de usuario

- HU-1. Como administrador del sistema, quiero encontrar las funciones globales organizadas por ámbito para administrar la plataforma sin navegar por opciones de otros grupos.
- HU-2. Como usuario Tenant, quiero localizar entidades, recursos, automatizaciones y configuración en una jerarquía reconocible para completar mis tareas habituales.
- HU-3. Como usuario Cliente, quiero ver mi navegación y mis funciones disponibles sin encontrar accesos que no puedo utilizar.
- HU-4. Como usuario de cualquier grupo, quiero botones, cabeceras y pantallas de la plataforma coherentes y legibles, y poder cambiar entre claro y oscuro, para reconocer acciones y estados con facilidad.
- HU-5. Como responsable de identidad visual, quiero preparar externamente colores, marca, tipografía y composición para publicar una apariencia común sin editarla dentro de NodeForIA.

## Definiciones

- **Terminología visible en castellano (T28, aprobada el 28/10/2026):** `customer` se presenta como «cliente» y `tenant` como «propietario», con plurales y mayúsculas según contexto. La traducción afecta solo a los textos de `es_ES`: no cambia claves, identificadores, roles, interpolaciones ni contratos. Las referencias técnicas a directorios de Microsoft conservan su significado propio, distinto del propietario de la plataforma.

- **Grupo de menú:** una de las tres estructuras de navegación: SystemAdmin, Tenant o Clientes. Compartir estructura no concede permisos adicionales.
- **Permiso efectivo:** autorización que ya tiene el usuario para consultar o ejecutar una función. La visibilidad del menú no sustituye a la autorización de la función.
- **Apariencia global:** identidad visual publicada para todos los usuarios, con una variante clara y otra oscura de los mismos colores de marca; no existen variantes por tenant ni personalización individual de los elementos de marca. La elección de claro u oscuro sí puede variar según la preferencia del navegador o la acción del usuario.
- **Pantallas propias de la plataforma:** todas las pantallas de NodeForIA, incluidas las accesibles desde los menús y las de acceso y entrada. En las pantallas que alojan dashboards o widgets creados por clientes, el rediseño abarca únicamente las partes comunes de la plataforma, no el contenido editable por esos usuarios. El rediseño visual no altera datos, operaciones ni permisos existentes.
- **Reutilización de interfaz:** se conservan los componentes de menú y los formularios actuales, sus campos y sus interacciones. Se aplica la nueva agrupación de opciones indicada en «Menús objetivo» sobre esos componentes; los demás cambios de menús y formularios son estéticos.
- **Ventanas del menú:** el rediseño visual incluye las ventanas reales abiertas por cada opción y sus partes propias (listas, detalles y diálogos); se conservan también las pantallas de acceso, recuperación y 2FA. No se cambia el comportamiento de los formularios actuales por motivos estéticos.
- **Destinos acordados:** la hoja «Widgets» abre la biblioteca completa existente, con sus vistas de tipos y paquetes; «Configuración general Tenant» abre el contenedor de configuración Tenant existente, con sus subopciones y redirección inicial actual.
- **Herramienta externa:** aplicación de configuración de apariencia incluida en este proyecto e independiente de la interfaz de NodeForIA. No es un apartado nuevo de sus menús ni una opción editable desde sus pantallas.

## Requisitos funcionales

- RF-1: CUANDO inicia sesión un usuario SYSADMIN, EL SISTEMA presenta las opciones permitidas del menú SystemAdmin con los nombres y el orden relativo indicados en «Menús objetivo».
- RF-2: CUANDO inicia sesión un usuario TENANT_ADMIN o TENANT_CONFIGURATOR, EL SISTEMA presenta las opciones permitidas del menú Tenant con los nombres y el orden relativo indicados en «Menús objetivo».
- RF-3: CUANDO inicia sesión cualquier usuario CUSTOMER_*, EL SISTEMA presenta las opciones permitidas del menú Clientes con los nombres y el orden relativo indicados en «Menús objetivo».
- RF-4: SI un usuario no dispone del permiso efectivo para una función del menú de su grupo, ENTONCES EL SISTEMA oculta esa opción y mantiene la protección al intentar acceder directamente a ella. SI un grupo queda sin opciones visibles y no tiene destino propio permitido, ENTONCES EL SISTEMA oculta también el grupo; conserva la jerarquía de los elementos restantes.
- RF-5: CUANDO se cambia de página, EL SISTEMA identifica la opción activa y permite reconocer sus grupos ascendientes sin perder el contexto de navegación.
- RF-6: EL SISTEMA usa la identidad visual global publicada en menús, botones, cabeceras, diálogos y pantallas; las acciones principales sustituyen el azul heredado por el color principal configurado cuando corresponde, sin cambiar los colores que comunican significados específicos.
- RF-7: CUANDO un usuario abre una pantalla propia de la plataforma, EL SISTEMA presenta sus partes comunes con contenido y distribución visual renovados, manteniendo disponibles los datos, acciones y estados funcionales que correspondan a ese usuario; los dashboards y widgets editables creados por clientes conservan su contenido y presentación personalizados.
- RF-8: EL SISTEMA admite una única apariencia compartida que puede definir colores principales y secundarios, logotipos, imágenes estáticas o animadas de uso decorativo, familias y tamaños de letra, iconos, espacios, bordes y presentación del menú. La herramienta externa admite los formatos habituales de imágenes y animaciones para la web, fuentes compatibles con los navegadores y catálogos de iconos propios o externos acordes con la temática de la plataforma; no impone un límite fijo de tamaño a los recursos. La jerarquía y el orden relativo de las opciones permitidas no cambian al personalizar su presentación.
- RF-9: CUANDO el responsable publica una apariencia válida preparada en la herramienta externa y reinicia NodeForIA, EL SISTEMA muestra la nueva apariencia a todos los grupos de usuarios; antes del reinicio mantiene la apariencia anterior.
- RF-10: EL SISTEMA no muestra controles de edición de la identidad visual por usuario o tenant dentro de NodeForIA; el único control de apariencia ofrecido al usuario es el botón de cambio entre tema claro y oscuro.
- RF-11: SI una imagen o animación decorativa está configurada, ENTONCES EL SISTEMA conserva la legibilidad del texto y ofrece una presentación sin movimiento cuando el usuario solicita reducirlo.
- RF-12: CUANDO la pantalla se presenta en escritorio, tableta o móvil, EL SISTEMA conserva acceso a las funciones disponibles del menú y evita que el contenido o las acciones de las pantallas propias queden ocultos por desbordamiento.
- RF-13: SI una opción exigida en «Menús objetivo» no dispone de una pantalla funcional existente, ENTONCES EL SISTEMA no considera cumplido el requisito de navegación para esa opción; la entrega no se da por finalizada.
- RF-14: SI la apariencia preparada en la herramienta externa no supera la validación de sus recursos o de la legibilidad, ENTONCES EL SISTEMA no la publica y mantiene la apariencia publicada previamente.
- RF-15: CUANDO un usuario abre o recarga NodeForIA, EL SISTEMA presenta la variante clara u oscura según la preferencia actual de su navegador, con prioridad sobre cualquier cambio manual anterior. CUANDO el usuario acciona el botón de cambio de tema, EL SISTEMA alterna entre ambas variantes durante la carga actual de la aplicación, incluida la navegación interna, sin cambiar la identidad visual global ni los permisos. CUANDO cambia la preferencia del navegador mientras la aplicación está abierta, EL SISTEMA aplica la nueva preferencia del navegador.

## Menús objetivo

La jerarquía expresa ubicación y orden relativo de las opciones visibles. En todos los casos se aplican los permisos efectivos del rol, según RF-4; ninguna entrada solicitada se acepta como sustituto de una pantalla funcional existente.

### SystemAdmin (SYSADMIN)

- Inicio
- Centros de notificaciones
- Centro móvil
- Registros de auditoría
- Tenants
  - Tenants
  - Perfiles del tenant
- Recursos
  - Bibliotecas
    - Widgets
    - JavaScripts
    - Recursos
  - Galerías
    - Imágenes
    - SCADA
- Configuración general
- Seguridad
  - General
  - Autenticación de 2 factores
  - OAuth 2.0

### Tenant (TENANT_ADMIN y TENANT_CONFIGURATOR)

- Inicio
- Dashboard
- Centros de notificaciones
- Centro móvil
- Registros de auditoría
- Uso de la API
- Recursos
  - Bibliotecas
    - Widgets
    - JavaScripts
    - Recursos
  - Galerías
    - Imágenes
    - SCADA
- Configuración
  - Entidades
    - Dispositivos
      - Dispositivos
      - Perfiles de dispositivos
    - Activos
      - Activos
      - Perfiles de activos
    - Vistas de entidad
    - Gateways
  - Clientes
  - Campos calculados
  - Planificador
  - Reporting
  - Cadenas de reglas
  - Gestión de Edge
    - Instancias
    - Plantillas de cadenas de reglas Edge
- Configuración general Tenant
- Seguridad
  - OAuth 2.0

### Clientes (todos los CUSTOMER_*)

- Inicio
- Dashboard
- Jerarquías
- Lista de alarmas
- Centros de notificaciones
- Configuración
  - Entidades
    - Dispositivos
      - Dispositivos
      - Perfiles de dispositivos
    - Activos
      - Activos
      - Perfiles de activos
    - Vistas de entidad
    - Gateways
  - Usuarios
  - Planificador
  - Reporting

**Alcance de esta lista.** «Menús objetivo» enumera los destinos del rol Cliente, no una concesión
de acceso: cada opción se muestra solo cuando el permiso efectivo del rol la habilita (RF-4), y la
lista no modifica autorizaciones existentes. En concreto:

- **Perfiles de dispositivos/activos:** son pantallas exclusivas de Tenant; al Cliente se le ocultan
  y el acceso directo por URL queda denegado, sin cambios de permisos.
- **Planificador:** visible solo para los roles Cliente con capacidad de gestión sobre la
  programación; el resto no lo ve ni accede por enlace directo.
- **Gateways:** disponible a partir de la spec 016, limitado a `CUSTOMER_ADMIN` con
  `MANAGE_CUSTOMER_ENTITIES` y con el listado filtrado en servidor por el Cliente del usuario. Su
  alcance funcional (alta y borrado de gateways propios, sin configuración del gateway y con el
  token propio legible) se define en `specs/016-gateways-clientes/spec.md`.

Mientras una opción no cumpla lo anterior, se aplica RF-13: no se considera entregada.

## Requisitos no funcionales

- La navegación y el contenido permanecen utilizables con teclado y lectores de pantalla, con orden de foco y ubicación actual perceptibles.
- Texto, acciones y estados conservan al menos el contraste exigido por WCAG 2.2 AA: 4,5:1 para texto normal y 3:1 para texto grande y elementos no textuales relevantes.
- Las imágenes decorativas no transmiten información indispensable. Las animaciones permiten pausa o sustitución estática y respetan la preferencia de movimiento reducido.
- La ausencia de un límite fijo de tamaño no exime a los recursos de las comprobaciones de seguridad, integridad, licencia de uso, legibilidad y funcionamiento en los navegadores admitidos antes de publicar una apariencia.
- La apariencia visual funciona en tema claro y oscuro, en castellano e inglés y en escritorio, tableta y móvil; los nombres del menú se traducen sin alterar su jerarquía. Ambas variantes comparten la misma identidad de marca y cumplen los criterios de contraste.
- Los colores verde y dorado son valores iniciales modificables; toda apariencia publicada mantiene los requisitos de contraste y distinción de estados, cualquiera que sea la combinación elegida.
- Los cambios de presentación no conceden acceso nuevo a datos, acciones administrativas ni rutas protegidas.
- El rediseño preserva estados de vacío, carga, error, confirmación y deshabilitado sin depender solo del color para diferenciarlos.
- Ningún cambio se considera entregado sin pruebas automatizadas de los módulos afectados y comprobación visual, responsive y de accesibilidad de las pantallas rediseñadas.

## Casos límite

- Usuarios de un mismo grupo con permisos distintos, especialmente TENANT_CONFIGURATOR y CUSTOMER_OPERATOR/CUSTOMER_VIEWER.
- Un grupo padre cuyos hijos no son utilizables por el usuario; si no tiene destino propio permitido, queda oculto.
- Acceso mediante enlace directo o marcador a una página que ya no aparece en el menú o para la que faltan permisos.
- Cambio de rol o de permisos durante una sesión abierta, incluidas páginas y grupos ya visibles.
- Pérdida del estado del menú al recargar, navegar atrás o abrir una página profunda.
- Etiquetas traducidas largas, zoom del navegador, texto ampliado y dispositivos estrechos.
- Colores configurados con contraste insuficiente; fuente, icono, imagen o logotipo no disponibles, no compatibles o sin permiso de uso; animación no reproducible o desactivada: la apariencia inválida no se publica.
- Publicación interrumpida o reinicio con una sesión todavía abierta: no deben mezclarse identidades visuales incompatibles en la misma vista.
- Cambio de preferencia del navegador mientras NodeForIA está abierto: prevalece la nueva preferencia sobre la selección manual. La navegación interna conserva la selección manual hasta que cambie la preferencia del navegador o se recargue la aplicación; al recargar o iniciar otra sesión prevalece el navegador. El botón no guarda una preferencia permanente.
- Pantallas con formularios y tablas densos, texto ampliado o acciones que cambian de posición en tamaños reducidos.

## Fuera de alcance

- Cambiar las autorizaciones de negocio o crear funciones que aún no existen solo para completar la estructura del menú. La existencia de los destinos solicitados debe verificarse antes de declarar terminada esta spec.
- Permitir que usuarios o tenants cambien los colores de marca, fuentes, imágenes, iconos, espaciado o disposición global dentro de NodeForIA; solo se permite alternar entre las variantes clara y oscura publicadas.
- Convertir la herramienta externa en una pantalla de NodeForIA o exponer allí sus controles.
- Rediseñar documentos generados o el contenido y presentación editables de dashboards y widgets creados por clientes; en sus pantallas contenedoras solo se renuevan las partes comunes de NodeForIA.
- Cambiar los flujos de negocio, datos almacenados, contratos funcionales o semántica de colores de error, alerta y éxito para ajustarlos a una tendencia estética.

## Criterios de finalización

- Los siete roles funcionales han sido comprobados con su menú correspondiente, las opciones ocultas por permisos y los intentos de acceso directo; cada opción visible lleva a una función existente y autorizada.
- Los menús mantienen el orden relativo y la jerarquía definidos para los tres grupos después de ocultar opciones no permitidas; se comprueban en castellano e inglés y en escritorio, tableta y móvil.
- La identidad global se configura fuera de NodeForIA, se rechaza si es inválida y se publica para todos los grupos solo después del reinicio; antes del reinicio permanece la identidad anterior. Dentro de la plataforma solo existe el botón claro/oscuro, sin controles de edición de la marca.
- La variante al abrir, recargar o recibir un cambio de preferencia coincide con la del navegador; el botón cambia entre claro y oscuro durante la carga actual, incluida la navegación interna, sin persistir una preferencia propia, en ambos idiomas y en los tres tamaños de pantalla contemplados.
- Los botones, cabeceras y pantallas propias, incluidas las de acceso, presentan una identidad coherente con los mockups aprobados; las acciones principales heredadas en azul adoptan el color principal configurado. Se documentan las diferencias justificadas de cada pantalla frente a la referencia.
- La revisión de accesibilidad cubre teclado, foco, contraste, movimiento reducido, imágenes decorativas y estados de error, vacío y carga; se verifica también en vistas de escritorio, tableta y móvil.
- El inventario de todas las pantallas propias de la plataforma se contrasta con las pantallas revisadas antes de considerar completado el rediseño; se comprueba que las partes editables por clientes de dashboards y widgets no se han alterado.
- El build y los tests de los módulos afectados finalizan en verde; se validan las traducciones y la presentación real de las pantallas. Si se modifica Reporting o el planificador, se comprueban además la vista previa, la generación y la descarga de informes.

## Dudas abiertas

- La agrupación aprobada reutiliza menús y formularios existentes; plan, tareas y entregas A–D dentro de esta spec aprobados para implementar. Los dos destinos antes ambiguos quedan definidos en «Destinos acordados».
- **Resuelta (T21, 2026-10-27):** «Menús objetivo · Clientes» enumera destinos, no permisos. Perfiles de dispositivos/activos, planificador y gateways aparecen solo con el permiso efectivo del rol (RF-4); los perfiles siguen siendo exclusivos de Tenant y las autorizaciones no cambian. El detalle está en la nota «Alcance de esta lista».
- **Dependencia funcional (resuelta por la spec 016):** `/entities/gateways` solo admitía Tenant. El acceso de CUSTOMER_ADMIN a sus gateways se implementó en `specs/016-gateways-clientes/spec.md` (menú y ruta solo para `CUSTOMER_ADMIN`, filtrado en servidor, sin configuración del gateway y con dashboard derivado en solo lectura), por lo que la entrada Gateways de Clientes ya puede darse por entregada conforme a RF-13.
