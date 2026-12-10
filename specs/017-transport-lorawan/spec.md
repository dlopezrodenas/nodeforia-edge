# Spec 017 — Conector y gestión integral de redes LoRaWAN

Estado Edge: importada; pendiente de contraste y validación.

**Aplicación a Edge.** Definir dueño de la integración con ChirpStack v4, tenant/application por identidad de servicio y continuidad de sesiones y contadores.

**Aceptación adicional en Edge.** Con stack de prueba real verificar uplink, downlink y reasignación tras reconectar, sin doble envío, pérdida de fCnt ni exposición de claves o tramas entre clientes.

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

Estado histórico en NodeForIA: **cerrada / implementada** (2026-11-03). Todos los requisitos funcionales (RF-1..RF-24) y criterios de finalización verificados en verde: backend (`common/data` 8/8, `common/transport/lorawan` 6/6, `dao` 36/36, `application` 27/27), frontend (`lorawan-*.spec.ts` + `menu.models.spec.ts` 62/62, `yarn check:i18n` 0 errores en los 28 locales, `yarn lint` PASS), validación visual en escritorio y móvil (`375px`) en tema claro y oscuro, y validación real contra el stack Docker (NodeForIA + ChirpStack v4 compartiendo PostgreSQL).

## Contexto y objetivo

NodeForIA necesita incorporar conectividad LoRaWAN como tipo de transporte nativo de primer nivel para que propietarios y clientes gestionen todo el ciclo de vida de su red de radiofrecuencia desde una única interfaz, sin depender de consolas externas ni duplicar usuarios o permisos.

El objetivo es abarcar tanto el aprovisionamiento y operación de perfiles, plantillas de fabricantes, codificadores/decodificadores de carga útil, dispositivos finales (OTAA y ABP), recepción de datos de subida (uplinks) y envío de comandos de bajada (downlinks), como la administración e interfaz gráfica completa de pasarelas (gateways LoRaWAN), repetidores de batería (Relés TS011), mallas de pasarelas sin conexión directa (Gateway Mesh), métricas de radiofrecuencia y un inspector de tramas en tiempo real (*Live Frames*).

La entrega real no puede depender de un modo simulado ni de la identidad de un usuario humano de ChirpStack: el conector debe operar contra la stack real de Docker (NodeForIA + ChirpStack v4 compartiendo PostgreSQL), mantener NodeForIA accesible en el host y conservar ChirpStack en su puerto propio, y resolver un tenant de NodeForIA a un tenant y aplicación de ChirpStack de forma estable y segura. En cada tenant de NodeForIA el sistema debe crear o reutilizar el tenant equivalente en ChirpStack y la application lógica asociada, usando una identidad de servicio/API key estable en lugar de la contraseña de un usuario concreto, porque un tenant puede tener varios usuarios y las credenciales humanas cambian.

## Usuarios

- **TENANT_ADMIN y TENANT_CONFIGURATOR (Propietario):** administran perfiles de dispositivo LoRaWAN, plantillas de fabricantes, codificadores de carga útil, dispositivos, pasarelas LoRaWAN, repetidores TS011, topologías en malla (Gateway Mesh), métricas RF e inspección de tramas en vivo de todo su ámbito, y asignan dispositivos o pasarelas a clientes.
- **CUSTOMER_ADMIN y CUSTOMER_CONFIGURATOR (Cliente con gestión):** dan de alta, configuran y operan dispositivos y pasarelas LoRaWAN asignados a su cliente (incluyendo sus claves de activación, envío de comandos, métricas RF e inspección de tramas en vivo propias), utilizando los perfiles de dispositivo definidos por el propietario.
- **CUSTOMER_OPERATOR (Cliente operador):** consulta el estado, telemetría y métricas RF de los dispositivos y pasarelas LoRaWAN asignados a su cliente, y ejecuta comandos permitidos por su rol.
- **CUSTOMER_VIEWER (Cliente visor):** consulta en modo lectura los datos, estado y métricas RF de los dispositivos y pasarelas LoRaWAN asignados a su cliente.

## Historias de usuario

- HU-1. Como administrador o configurador de propietario, quiero crear perfiles de dispositivo LoRaWAN definiendo región, versión MAC, revisión regional, clase de operación (A, B, C), algoritmo ADR y modo de repetidor TS011, o importándolos desde un catálogo de plantillas de fabricantes, para estandarizar familias de sensores sin configurarlos uno a uno.
- HU-2. Como administrador o configurador de propietario, quiero editar y probar en la interfaz las funciones de decodificación de subida y codificación de bajada con cargas útiles de ejemplo antes de guardar el perfil, para asegurar que las tramas binarias se transforman en variables legibles sin errores.
- HU-3. Como administrador o configurador (de propietario o de cliente), quiero registrar y editar dispositivos LoRaWAN en modo OTAA o ABP con validación y autogeneración de identificadores y claves hexadecimales, para darlos de alta sin errores de formato.
- HU-4. Como usuario autorizado, quiero recibir automáticamente como telemetría, atributos y eventos las tramas de subida, activaciones (join), estado de batería, margen de enlace y ubicación de los dispositivos LoRaWAN, incluso tras desconexiones temporales, para supervisar los activos sin pérdida de muestras.
- HU-5. Como usuario con permiso de mando o mediante reglas automáticas, quiero enviar comandos descendentes (downlinks) confirmados o no confirmados a un dispositivo LoRaWAN en formato estructurado o crudo, para actuar sobre el dispositivo en su ventana de recepción.
- HU-6. Como administrador o configurador, quiero gestionar pasarelas LoRaWAN, repetidores TS011 y redes de pasarelas en malla desde una sección dedicada «Conectividad LoRaWAN» del menú, visualizando estado en línea, ubicación, saltos de malla, cupos de dispositivos por relé y credenciales de conexión, para mantener la cobertura de radiofrecuencia.
- HU-7. Como usuario técnico autorizado, quiero abrir una pestaña «Tramas LoRaWAN» en el detalle de cualquier dispositivo o pasarela autorizada para inspeccionar en vivo las tramas de subida y bajada con pausa, filtros, desglose de cabeceras y exportación, así como paneles de métricas RF (RSSI, SNR, factor de dispersión, tasa de errores CRC y ocupación de canal), para diagnosticar problemas de cobertura o interferencias.

## Definiciones

- **Transporte LoRaWAN:** modalidad de comunicación seleccionable en perfiles de dispositivo y dispositivos finales junto a los transportes ya existentes en la plataforma.
- **Identificadores y claves hexadecimales:**
  - `DevEUI`, `JoinEUI` (`AppEUI`) y `Gateway EUI`: cadenas de exactamente 16 caracteres hexadecimales (64 bits).
  - `DevAddr`: cadena de exactamente 8 caracteres hexadecimales (32 bits).
  - Claves de cifrado y sesión (`AppKey`, `NwkKey`, `AppSKey`, `NwkSEncKey`, `SNwkSIntKey`, `FNwkSIntKey`): cadenas de exactamente 32 caracteres hexadecimales (128 bits).
- **Activación OTAA / ABP:** modos de incorporación del dispositivo a la red LoRaWAN; OTAA negocia claves de sesión dinámicamente en el evento de unión (*Join*), mientras que ABP utiliza dirección y claves de sesión preconfiguradas.
- **Codificador / Decodificador de carga útil (*Codec*):** reglas de transformación asociadas a un perfil de dispositivo que convierten los bytes recibidos en un objeto de datos clave-valor (subida) y un objeto de mando en bytes transmisibles (bajada), o bien el formato estándar Cayenne LPP o binario sin transformación.
- **Relé TS011:** dispositivo LoRaWAN configurado como repetidor de radiofrecuencia a batería que escucha preámbulos de despertar (*Wake-On-Radio*) y reenvía tramas de una lista blanca acotada de dispositivos finales asociados.
- **Gateway Mesh (Malla de pasarelas):** topología en la que pasarelas repetidoras sin conexión a Internet (*Relay Gateways*) encaminan tramas por radiofrecuencia LoRa (hasta 8 saltos) hacia una pasarela de borde con salida a red (*Border Gateway*).
- **Tramas en vivo (*Live Frames*):** flujo en tiempo real de tramas físicas y de control (subida, bajada, unión y comandos MAC) capturadas para un dispositivo o pasarela mientras un usuario mantiene abierta su vista de diagnóstico.
- **Agrupación lógica de red por propietario:** todos los dispositivos LoRaWAN de un propietario comparten el mismo espacio lógico en el servicio de red LoRaWAN subyacente; la asignación, reasignación o desasignación a clientes se gobierna exclusivamente en NodeForIA para conservar activa la sesión de radio y los contadores de tramas.

## Requisitos funcionales

### A. Perfiles de dispositivo LoRaWAN, plantillas y codificadores (Frontend y Backend)

- RF-1: CUANDO un usuario con rol `TENANT_ADMIN` o `TENANT_CONFIGURATOR` crea o edita un perfil de dispositivo, EL SISTEMA permite seleccionar `LORAWAN` como tipo de transporte y presenta un formulario organizado en tres apartados: parámetros de radiofrecuencia/protocolo, codificador y plantilla de fabricante, y configuración de repetidor TS011.
- RF-2: CUANDO se configura el apartado de radiofrecuencia de un perfil LoRaWAN, EL SISTEMA exige indicar la región de frecuencia (EU868, US915, AU915, AS923, entre otras estándar), la versión del protocolo MAC (1.0.2, 1.0.3, 1.0.4, 1.1.0), la revisión de parámetros regionales, el algoritmo de tasa adaptativa (ADR) y la compatibilidad con Clase B y Clase C.
- RF-3: CUANDO el usuario selecciona una plantilla del catálogo de fabricantes desde el perfil LoRaWAN, EL SISTEMA autocompleta los parámetros de radiofrecuencia y las funciones de codificación y decodificación correspondientes al modelo comercial elegido, permitiendo ajustarlos antes de guardar.
- RF-4: CUANDO el usuario selecciona el modo de codificador personalizado en el perfil LoRaWAN, EL SISTEMA ofrece un editor de código para las funciones de decodificación de subida y codificación de bajada junto con un simulador interactivo donde introducir una carga útil de prueba (en hexadecimal o Base64) y un puerto (`fPort`) y visualizar de inmediato el objeto decodificado o el error de ejecución.
- RF-5: CUANDO se configura el apartado de repetidor TS011 en un perfil LoRaWAN, EL SISTEMA permite marcar el perfil como «Dispositivo repetidor (Relay)» o como «Dispositivo final tras repetidor (Relay End-Device)» con sus parámetros de canal y cadencia de escucha.

### B. Aprovisionamiento de dispositivos LoRaWAN y sincronización

- RF-6: CUANDO un usuario con permiso de gestión de dispositivos crea o edita un dispositivo asociado a un perfil con transporte `LORAWAN`, EL SISTEMA presenta el formulario de configuración LoRaWAN que solicita el modo de activación (`OTAA` o `ABP`), el identificador `DevEUI` (16 caracteres hexadecimales), los parámetros de activación correspondientes y, si el perfil es de tipo dispositivo tras repetidor, el selector del repetidor TS011 asignado.
- RF-7: CUANDO el usuario pulsa los controles de autogeneración en el formulario del dispositivo LoRaWAN, EL SISTEMA genera valores aleatorios criptográficamente seguros y con la longitud hexadecimal exacta para `DevEUI` (16 hex), `JoinEUI` (16 hex) y claves de 128 bits (32 hex).
- RF-8: SI el usuario introduce en un dispositivo o pasarela LoRaWAN un identificador (`DevEUI`, `JoinEUI`, `DevAddr`, `Gateway EUI`) o clave con longitud distinta a la exigida, caracteres no hexadecimales o un `DevEUI` ya registrado, ENTONCES EL SISTEMA rechaza el guardado e informa del campo exacto que incumple la validación sin modificar el registro previo.
- RF-9: CUANDO se guarda o elimina un perfil, dispositivo, clave de activación o pasarela LoRaWAN en NodeForIA, EL SISTEMA registra la operación localmente y la sincroniza con el servicio de red LoRaWAN dentro de la agrupación lógica del propietario. MIENTRAS la operación remota no se haya confirmado, EL SISTEMA no la presenta como sincronizada. SI el servicio remoto no está disponible temporalmente, ENTONCES EL SISTEMA muestra el estado pendiente y permite reintentos automáticos y manuales. SI el servicio remoto rechaza definitivamente la operación, ENTONCES EL SISTEMA muestra el estado de error y un motivo saneado para su resolución; no afirma que se haya revertido la operación local.
- RF-10: CUANDO un `TENANT_ADMIN` asigna, reasigna o desasigna un dispositivo o pasarela LoRaWAN entre clientes, EL SISTEMA actualiza de inmediato la visibilidad y los permisos del recurso en NodeForIA sin reiniciar la sesión de unión (OTAA) ni los contadores de tramas (`fCnt`) del dispositivo en la red de radiofrecuencia.

### C. Ingesta de datos de subida (Uplinks) y comandos de bajada (Downlinks)

- RF-11: CUANDO un dispositivo LoRaWAN transmite una trama de subida (`uplink`), EL SISTEMA recibe el evento, extrae tanto los datos decodificados por el perfil como la carga útil cruda y los metadatos de radiofrecuencia (`fPort`, `fCnt`, `RSSI`, `SNR`, factor de dispersión, frecuencia, número de pasarelas receptoras e identificador de repetidor si intervino un relé TS011), y los registra y encamina como telemetría y atributos del dispositivo en NodeForIA.
- RF-12: CUANDO un dispositivo LoRaWAN completa una activación (`join`), reporta estado de batería y margen de demodulación (`status`) o informa de su posición (`location`), EL SISTEMA registra el evento en el ciclo de vida del dispositivo y actualiza sus atributos de estado, nivel de batería, margen de enlace y coordenadas.
- RF-13: SI NodeForIA experimenta un reinicio o parada temporal de mantenimiento mientras los dispositivos LoRaWAN siguen transmitiendo, ENTONCES EL SISTEMA recupera y procesa los mensajes retenidos en la cola de mensajería de radiofrecuencia al restablecerse la conexión, sin pérdida de tramas confirmadas o encoladas.
- RF-14: CUANDO un usuario autorizado o una cadena de reglas emite un comando descendente (downlink / RPC) hacia un dispositivo LoRaWAN indicando puerto (`fPort`), indicador de confirmación y contenido (estructurado para codificar o binario crudo), EL SISTEMA codifica la carga útil según el perfil del dispositivo y la encola para su transmisión en la siguiente ventana de recepción disponible (`RX1`/`RX2` en Clase A o inmediata en Clase C), permitiendo también vaciar la cola pendiente del dispositivo.

### D. Gestión de infraestructura en Frontend: Pasarelas, Relés TS011 y Malla (Gateway Mesh)

- RF-15: CUANDO un usuario autorizado navega por el menú de Configuración, EL SISTEMA presenta la sección «Conectividad LoRaWAN» con acceso a las vistas de **Gateways LoRaWAN**, **Gateway Mesh** y **Relés TS011**, respetando los permisos efectivos del rol del usuario.
- RF-16: CUANDO un usuario abre la vista de **Gateways LoRaWAN**, EL SISTEMA muestra el listado de pasarelas permitidas con su `Gateway EUI` (16 caracteres hexadecimales), nombre, estado de conexión (en línea / fuera de línea), instante de última actividad, ubicación en mapa e indicadores de tráfico, y permite a los administradores registrar nuevas pasarelas y descargar sus credenciales o certificados de conexión.
- RF-17: CUANDO un usuario de propietario (`TENANT_ADMIN` o `TENANT_CONFIGURATOR`) abre la vista de **Gateway Mesh**, EL SISTEMA muestra la topología de pasarelas de borde (*Border Gateways*, con salida a red) y pasarelas repetidoras (*Relay Gateways*, sin salida directa a red), indicando el número de saltos (hasta 8), la calidad de señal (`RSSI`/`SNR`) de cada enlace entre pasarelas y el estado operativo de la malla.
- RF-18: CUANDO un usuario de propietario abre la vista de **Relés TS011**, EL SISTEMA muestra los dispositivos configurados como repetidores TS011, la matriz de dispositivos finales asociados a cada repetidor, el cupo utilizado frente al máximo permitido y el estado de sincronización de la lista blanca del repetidor, permitiendo asociar o desasociar dispositivos finales e impidiendo superar el cupo máximo del repetidor.

### E. Métricas de radiofrecuencia e inspector de tramas en tiempo real (*Live Frames*)

- RF-19: CUANDO un usuario autorizado abre el detalle de un dispositivo LoRaWAN o de una pasarela LoRaWAN y selecciona la pestaña «Tramas LoRaWAN», EL SISTEMA inicia la recepción en vivo de las tramas que transitan por esa entidad y las presenta en una tabla cronológica con marca de tiempo en milisegundos, dirección (`UPLINK`/`DOWNLINK`), tipo de trama MAC (`JoinRequest`, `JoinAccept`, `UnconfirmedDataUp`, `ConfirmedDataUp`, `UnconfirmedDataDown`, `ConfirmedDataDown`), frecuencia, modulación, factor de dispersión, ancho de banda, tasa de datos (`DR`), `RSSI`, `SNR`, potencia estimada (`ESP`), `DevEUI`, `DevAddr`, `fPort`, contador `fCnt` (resaltando discontinuidades por tramas perdidas) y pasarelas receptoras.
- RF-20: CUANDO el usuario expande una fila en la pestaña «Tramas LoRaWAN» o utiliza sus controles superiores, EL SISTEMA muestra en paneles desplegables la carga útil cruda (hexadecimal y Base64), los comandos MAC incluidos en la cabecera y el objeto JSON decodificado, y permite **pausar/reanudar** la captura sin perder las tramas recibidas durante la pausa, **limpiar** la vista, **filtrar** por dirección, puerto (`fPort`) o texto libre y **exportar** las tramas capturadas a archivo JSON o CSV.
- RF-21: CUANDO el usuario cierra la pestaña «Tramas LoRaWAN», cambia de entidad o finaliza su sesión, EL SISTEMA detiene de inmediato la suscripción de tramas en vivo de esa sesión para no consumir recursos en reposo.
- RF-22: CUANDO un usuario autorizado consulta las métricas LoRaWAN de un dispositivo o de una pasarela, EL SISTEMA presenta para los dispositivos la evolución e histogramas de `RSSI`, `SNR`, número de pasarelas receptoras, frecuencias, tasas de datos/factores de dispersión, pérdida de paquetes por saltos de `fCnt`, nivel de batería y margen de enlace; y para las pasarelas, el volumen de paquetes recibidos y transmitidos, la tasa de errores CRC, el porcentaje de tiempo de ocupación del aire (*Airtime / Duty Cycle*) respecto al límite regional y la disponibilidad, permitiendo disparar alarmas cuando la ocupación del aire o los errores CRC superen los umbrales configurados.

### F. Permisos por rol funcional y aislamiento entre propietarios y clientes

- RF-23: SI un usuario pertenece a un rol de Cliente (`CUSTOMER_ADMIN`, `CUSTOMER_CONFIGURATOR`, `CUSTOMER_OPERATOR` o `CUSTOMER_VIEWER`), ENTONCES EL SISTEMA oculta y deniega la creación o edición de perfiles de dispositivo LoRaWAN, plantillas globales, repetidores TS011 y topologías Gateway Mesh; permite a `CUSTOMER_ADMIN` y `CUSTOMER_CONFIGURATOR` gestionar únicamente los dispositivos y pasarelas LoRaWAN asignados a su cliente (utilizando perfiles existentes del propietario), y restringe a `CUSTOMER_OPERATOR` y `CUSTOMER_VIEWER` a las operaciones de mando o lectura autorizadas por su rol sobre entidades de su propio cliente.
- RF-24: SI cualquier usuario intenta consultar detalles, claves de activación, métricas RF, cola de bajada o el flujo de «Tramas LoRaWAN» en vivo de un dispositivo o pasarela perteneciente a otro propietario, asignado a otro cliente o sin asignar (cuando actúa como cliente), ENTONCES EL SISTEMA deniega el acceso tanto por interfaz como por consulta directa o canal en tiempo real, y cancela de inmediato cualquier flujo de tramas abierto si la entidad deja de pertenecer a su cliente.

## Requisitos no funcionales

- **Coexistencia de transporte:** la incorporación de LoRaWAN no interrumpe ni altera los puertos, credenciales ni flujos de los dispositivos existentes de la plataforma (MQTT directo, CoAP, LwM2M, SNMP y HTTP).
- **Modos de despliegue:** la funcionalidad LoRaWAN opera con paridad funcional tanto en despliegues de servidor único (todo en uno) como en despliegues distribuidos con servicios de transporte escalables horizontalmente.
- **Identidad visual, internacionalización y accesibilidad:** todas las pantallas, pestañas, formularios, editores, tablas de tramas en vivo y paneles de métricas LoRaWAN cumplen la guía estética de NodeForIA, funcionan en tema claro y oscuro, incluyen traducciones completas en castellano (`es_ES`, usando «propietario» y «cliente») e inglés (`en_US`), son navegables por teclado y se adaptan sin desbordamiento a escritorio, tableta y móvil (`375px`).
- **Rendimiento y uso acotado de memoria:** el inspector de tramas en vivo solo transmite mientras hay un usuario suscrito a la vista y mantiene un búfer acotado en pantalla; la exportación de tramas y la consulta de métricas no cargan colecciones ilimitadas en memoria.
- **Seguridad de credenciales:** las claves de cifrado LoRaWAN (`AppKey`, `NwkKey` y claves de sesión ABP) se protegen con los mismos controles de autorización y auditoría de acciones que el resto de credenciales de dispositivos de la plataforma.

## Casos límite

- Intento de registrar un `DevEUI` o `Gateway EUI` ya existente en el mismo o en otro propietario: se rechaza antes de sobrescribir credenciales ajenas.
- Dispositivo creado directamente por el propietario sin cliente asignado y posteriormente asignado, reasignado a otro cliente o desasignado: conserva su sesión LoRaWAN activa y sus contadores `fCnt`, revocando al instante el acceso del cliente anterior a sus datos, comandos y tramas en vivo.
- Función de codificación o decodificación con error de sintaxis, bucle infinito o excepción ante una trama malformada: se acota el tiempo de ejecución, se registra el error de decodificación junto con la trama cruda para no perder el paquete y se evita bloquear el procesamiento del resto de dispositivos.
- Indisponibilidad temporal del servicio de red LoRaWAN durante el alta o edición de un dispositivo, perfil o pasarela: la entidad muestra claramente su estado «Sincronización pendiente / error» y permite reintentar la sincronización sin duplicar registros.
- Tramas recibidas simultáneamente por múltiples pasarelas para un mismo envío del sensor: se contabiliza el número de pasarelas receptoras (`lora_gw_count`) y se detallan todas ellas en el inspector de tramas sin duplicar la muestra de telemetría del dispositivo.
- Discontinuidad en el contador de tramas (`fCnt`) o reinicio de sesión por nueva unión OTAA: se distingue entre pérdida de paquetes dentro de la misma sesión y reinicio legítimo del contador tras un evento `Join`.
- Intento de asociar más dispositivos finales a un repetidor TS011 de los que admite su cupo: el sistema bloquea la asociación e informa del límite alcanzado.

## Fuera de alcance

- Exponer la interfaz web nativa del servidor de red LoRaWAN externo o mantener cuentas de usuario duplicadas fuera de NodeForIA.
- Permitir a usuarios de roles Cliente crear o modificar perfiles de dispositivo LoRaWAN, plantillas globales de fabricantes o topologías de repetidores TS011 / Gateway Mesh.
- Modificar el funcionamiento de los transportes no LoRaWAN existentes o compartir el puerto de ingesta de dispositivos estándar con el tráfico de pasarelas LoRaWAN.
- Actualizaciones de firmware por aire (FUOTA) multipunto no contempladas en las seis fases de esta especificación.

## Criterios de finalización

- Los perfiles de dispositivo y dispositivos admiten el transporte `LORAWAN` en interfaz y servidor, con validación de formatos hexadecimales, autogeneración de identificadores/claves, importación desde plantillas de fabricantes y simulador de codificador/decodificador en vivo.
- El flujo completo de subida (telemetría, atributos, unión, batería, ubicación y métricas RF) y el envío de comandos de bajada (confirmados y no confirmados, codificados y crudos) funcionan de extremo a extremo y recuperan los mensajes retenidos tras reconexión.
- Las vistas de «Conectividad LoRaWAN» (Gateways LoRaWAN, Gateway Mesh y Relés TS011) y las pestañas de «Tramas LoRaWAN» en vivo y métricas RF en dispositivos y pasarelas funcionan en tema claro y oscuro, en castellano e inglés, y en resoluciones de escritorio, tableta y móvil (`375px`).
- Los siete roles funcionales y el aislamiento entre propietarios y clientes (incluida la reasignación en caliente y el corte inmediato del flujo de tramas en vivo) están verificados con pruebas automatizadas de servidor e interfaz en verde y cabeceras de licencia al día.

## Dudas abiertas

- Ninguna tras la fase de clarificación.

## Aclaración posterior: consulta de credenciales LoRaWAN

- Los usuarios autorizados deben poder consultar las claves LoRaWAN previamente guardadas.
- Pueden consultarlas `SYSADMIN` con autorización explícita, `TENANT_ADMIN` y `TENANT_CONFIGURATOR` del propietario, y `CUSTOMER_ADMIN` y `CUSTOMER_CONFIGURATOR` del cliente al que esté asignado el dispositivo, siempre sujetos a sus permisos efectivos y al aislamiento vigente. `CUSTOMER_OPERATOR` y `CUSTOMER_VIEWER` no pueden consultarlas.
- El usuario autoriza separar las claves del objeto general de dispositivo y crear una operación específica de lectura protegida y auditada; las lecturas generales no devuelven las claves. La auditoría no almacena el secreto y las claves se protegen mediante cifrado en reposo.
- La consulta se rechaza si no puede garantizarse la persistencia de su auditoría. La migración conserva las claves existentes y se prueba primero sobre una copia restaurada, con procedimiento de recuperación; se detiene ante datos ambiguos.
