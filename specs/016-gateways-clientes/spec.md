# Spec 016 — Gestión de gateways propios por administradores de Cliente

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Separar propiedad, capacidades de gestión y asignación exclusiva del tenant; incluir RPC y descarga de extensiones.

**Aceptación adicional en Edge.** Dos clientes intentan leer y operar el mismo gateway antes y después de reasignarlo: comprobar UI, API y RPC tras sincronizar.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

Estado histórico en NodeForIA: implementada y cerrada (2026-11-01). T1–T14 completadas; paridad completa de pantalla de detalles y listado entre Tenant y Cliente Administrador verificada en QA (puerto 9099). Corregidos: diálogo "Add Gateway", descarga de `gateway-management-extension.js` con HTTP 200 sin auth, y soporte de selectores `tb-markdown-widget`, `tb-markdown` y `tb-dashboard-state`. Dictamen de seguridad favorable condicionado; pendientes no bloqueantes: `/api/alarm/types` (deuda heredada), fan-out, falso negativo transitorio, revocación en clúster y caché del navegador.

## Contexto y objetivo

La navegación de Clientes de la spec 015 incluye Gateways, pero la ventana actual `/entities/gateways` solo admite Tenant. El usuario solicita que CUSTOMER_ADMIN use la misma función de gestión de gateways que Tenant, limitada a gateways asignados a su Cliente, sin abrir el acceso a otros roles Cliente ni a entidades de otros Clientes. La asignación de dispositivos a Clientes ya existe; no se creará asignación por usuario.

## Usuarios

- TENANT_ADMIN: asigna o reasigna gateways entre Clientes, como hoy hace con dispositivos.
- CUSTOMER_ADMIN: visualiza y administra solo los gateways de su Cliente.
- Otros CUSTOMER_*: no acceden a la gestión de gateways por esta feature.

## Historias de usuario

- HU-1. Como CUSTOMER_ADMIN, quiero listar y gestionar gateways de mi Cliente desde Gateways para operarlos sin pedir al Tenant cada cambio.
- HU-2. Como TENANT_ADMIN, quiero asignar un gateway a un Cliente sin exponer gateways de otros Clientes.

## Definiciones

- **Gateway propio:** gateway/dispositivo asignado al `customerId` del usuario CUSTOMER_ADMIN; un dispositivo no asignado o asignado a otro Cliente no es propio.
- **Misma función que Tenant:** la ventana de Gateways existente y las acciones de crear, consultar, configurar y borrar gateways, siempre con alcance al Cliente; no significa conceder acceso general a todos los dispositivos ni a la asignación entre Clientes.

## Requisitos funcionales

- RF-1: CUANDO un CUSTOMER_ADMIN abre Gateways, EL SISTEMA muestra la ventana de gestión existente con únicamente los gateways asignados a su Cliente y permite abrir sus detalles sin mostrar gateways de otro Cliente o sin asignar.
- RF-2: CUANDO un CUSTOMER_ADMIN crea un gateway desde esa ventana, EL SISTEMA lo deja asignado a su Cliente y muestra el resultado en su listado; no permite seleccionar ni asignar otro Cliente.
- RF-3: CUANDO un CUSTOMER_ADMIN configura o borra un gateway propio desde la ventana, EL SISTEMA permite la operación según la función existente y actualiza la vista.
- RF-4: SI un CUSTOMER_ADMIN intenta listar, abrir, configurar o borrar un gateway ajeno, no asignado o de otro tenant mediante UI, API o enlace directo, ENTONCES EL SISTEMA deniega la operación sin exponer datos ni efectuar cambios.
- RF-5: SI un usuario CUSTOMER_CONFIGURATOR, CUSTOMER_OPERATOR o CUSTOMER_VIEWER intenta acceder a la gestión de gateways o ejecutar sus acciones mediante enlace directo o API, ENTONCES EL SISTEMA oculta la entrada y deniega dichas operaciones.
- RF-6: CUANDO un TENANT_ADMIN asigna o reasigna un gateway a un Cliente mediante la asignación existente de dispositivos, EL SISTEMA refleja la asignación para los administradores de ese Cliente y deja de mostrarlo al Cliente anterior; el Cliente no puede reasignarlo a otro Cliente.
- RF-7: MIENTRAS un TENANT_ADMIN usa Gateways, EL SISTEMA conserva su ventana y las operaciones ya disponibles, sin reducir su alcance por el filtrado de Cliente.
- RF-8: CUANDO un CUSTOMER_ADMIN consulta las alarmas de un gateway propio desde sus detalles, EL SISTEMA permite reconocerlas, limpiarlas y asignarlas de acuerdo con sus permisos efectivos. SI la alarma corresponde a un gateway ajeno, sin asignar o de otro tenant, ENTONCES EL SISTEMA deniega la operación sin modificarla. El acceso a las alarmas sigue sujeto a las comprobaciones del backend.

## Requisitos no funcionales

- Los límites de Cliente y tenant se verifican en backend para listados, lectura, comandos y escrituras; ocultar botones no sustituye la autorización.
- Reutilizar la relación de asignación de dispositivos a Cliente existente; no añadir datos persistidos o contrato público nuevo si la comprobación técnica permite evitarlo.
- Evitar ampliar globalmente el permiso de borrado de dispositivos: limitar cualquier nueva autorización a gateways propios y a CUSTOMER_ADMIN.
- Mantener las funciones del dashboard que puedan operar sobre dispositivos relacionados dentro de los mismos límites; si la ventana existente no garantiza aislamiento de todas sus acciones, no exponerla hasta ajustar o sustituir la parte insegura sin alterar funcionalidades ajenas.
- Pruebas con dos Clientes del mismo tenant, otro tenant, gateway sin asignar y los cuatro roles Cliente; validar acciones directas además del menú.

## Casos límite

- Un Cliente sin gateways ve estado vacío sin ver nombres, recuentos ni datos de otros Clientes.
- Cambio de asignación durante una sesión: no se puede seguir gestionando el gateway tras perderlo.
- Intentos de forzar `customerId` ajeno al crear o modificar; comprobación del ownership en cada acción y no solo al cargar la página.
- Dashboard de Gateways existente: el alias «Devices» resuelve dispositivos genéricos y contiene acciones de gestión; no asumir que cambiar la ruta o el menú garantiza aislamiento.

## Fuera de alcance

- Asignar gateways a usuarios individuales, dar acceso a otros roles Cliente, reasignar entre Clientes desde CUSTOMER_ADMIN o habilitar borrado general de dispositivos a Clientes.
- Rediseño estético global y herramienta de identidad visual (spec 015); reutilizar la ventana existente siempre que se pueda proteger.

## Criterios de finalización

- CUSTOMER_ADMIN de Cliente A ve, crea, configura y borra solo sus gateways; Cliente B y otros tenants permanecen aislados; los gateways nuevos quedan asignados a A.
- Tenant puede asignar/reasignar y conserva su funcionamiento; Cliente pierde acceso de inmediato tras reasignación.
- Los otros tres roles Cliente no ven Gateways ni acceden por URL o API; pruebas backend y frontend en verde, sin regresión de permisos de dispositivos ni de las acciones del dashboard.
- La opción Gateways de la spec 015 solo se considera resuelta para Clientes tras verificar esta spec en entorno de prueba.

## Dudas abiertas

- Ninguna de producto tras las aclaraciones: solo CUSTOMER_ADMIN; asignación al Cliente, no a usuarios; crear, configurar y borrar propios; Tenant asigna/reasigna. Spec y plan aprobados; cualquier cambio de contrato API requiere autorización específica antes de codificarlo.

## Decisiones posteriores al inventario T1 (26/10/2026)

- **Configuración no se expone al Cliente** (decisión C): credenciales, dispositivos hijos y conectores siguen siendo de Tenant; no hay cambios de permisos ni se edita la extensión minificada. RF-3 queda limitada a la **baja** de gateways propios (sujeta a T6/T7) además del alta (RF-2).
- **Credenciales de lectura**: se conserva el permiso existente para el gateway propio, pero no se añade ninguna pantalla de credenciales en esta entrega.
- Los estados `connectors`, `logs`, `remote_shell`, `rpc`, `connector_*`, `*_statistics` y `gateway_devices_*` quedan **fuera de la exposición** al Cliente; si se quisieran, exigirían sus propias instancias T1/T9 y nueva decisión.

## Aclaración de alarmas aprobada por el usuario

- La tabla de alarmas en los detalles **no es solo lectura**: CUSTOMER_ADMIN puede
  reconocer, limpiar y asignar alarmas de gateways propios, sujeto a permisos y
  aislamiento del servidor (RF-8). Esta aclaración no autoriza ampliar permisos
  generales ni cambiar contratos de API sin la aprobación específica exigida.
- **Aprobación posterior:** el usuario autoriza aplicar el control de asignación actual
  a las alarmas originadas por cualquier dispositivo, también cuando no sea gateway.
  La reasignación o desasignación debe retirar al Cliente anterior el acceso a dichas
  alarmas, independientemente de cambios posteriores en la marca de gateway. Se mantienen
  las capacidades por rol y el aislamiento entre propietarios.
