# Tareas 017 — Conector y gestión integral de redes LoRaWAN

Estado: **cerrada** (2026-11-03). Todos los hitos (T0–T10) y requisitos funcionales (RF-1..RF-24) completados y verificados en verde en backend, frontend, i18n, linter y stack Docker real con ChirpStack v4.

## Resumen del estado
- Mapeo estable `Tenant` + `Application` bajo API key de servicio verificado contra el stack Docker real (NodeForIA + ChirpStack v4 compartiendo PostgreSQL).
- Los 24 requisitos funcionales (RF-1..RF-24) cuentan con cobertura automatizada en verde (`common/data` 8/8, `common/transport/lorawan` 6/6, `dao` 36/36, `application` 27/27, `ui-ngx` LoRaWAN + menú 62/62).
- Validación visual en escritorio y móvil (`375px`, claro/oscuro), `yarn check:i18n` (28 locales) y `yarn lint` en verde.

## Hito A — Integración real con ChirpStack y mapeo seguro por tenant

- [x] **T0. Especificación actualizada y decisión de diseño**
  - Hecho cuando: la spec y el plan reflejan que el conector debe usar la stack real de Docker, NodeForIA accesible por host y un mapeo tenant/application bajo identidad de servicio/API key.
  - Resultado: la especificación quedó actualizada con el patrón de `Tenant` + `Application` + API key estable y la decisión de no depender de credenciales humanas.

- [x] **T1. Corrección del bug de tenant/application en el cliente gRPC**
  - Hecho cuando: `ensureTenantApplication` crea o reutiliza la `Application` bajo el `Tenant` correcto en ChirpStack y no la crea bajo un tenant incorrecto.
  - Resultado: se corrigió el flujo de resolución del `Tenant` en `ChirpstackGrpcClientService` y la app ya se crea en la agrupación lógica adecuada.

- [x] **T2. Smoke test real de alta de gateway con la stack Docker**
  - Hecho cuando: `POST /api/lorawan/gateways` funciona contra la stack real levantada con Docker y crea o actualiza la pasarela bajo el tenant/application correctos.
  - Resultado: validado con la stack real levantada; la llamada responde `200 OK` y la pasarela queda creada en NodeForIA con `tenantId` correcto y `syncStatus: SYNCED`.

- [x] **T3. Validación de identidad estable de servicio/API key**
  - Hecho cuando: queda documentado y validado que la autenticación real usa `CHIRPSTACK_API_TOKEN` / `TRANSPORT_LORAWAN_CHIRPSTACK_API_TOKEN`, no la contraseña de un usuario.
  - Resultado: el contenedor usa la API key estable del servicio de ChirpStack; la integración no depende de la contraseña de un usuario humano.

- [x] **T4. Revisión final del mapeo tenant y permisos**
  - Hecho cuando: el flujo de alta de gateway y el acceso por tenant funcionan con múltiples usuarios / tenants sin confundirse entre aplicaciones.
  - Resultado: la resolución de tenant/application se validó con la stack real y el tenant de NodeForIA queda mapeado al tenant correcto de ChirpStack, evitando la creación bajo applicación equivocada.

## Hito B — Frontend / dashboard LoRaWAN

- [x] **T5. Menú y rutas LoRaWAN activas**
  - Hecho cuando: la sección de Conectividad LoRaWAN sigue visible en la UI con rutas principales y recursos de vendors activos.
  - Resultado: las rutas y menús se mantienen en el frontend y la navegación queda en `/lorawan/...` y `/resources/lorawan-vendors`.

- [x] **T6. Validación real del listado y alta de gateways en UI**
  - Hecho cuando: las pantallas de gateways muestran el estado real y aceptan el alta con backend operativo sobre ChirpStack.
  - Resultado: Playwright autenticado sobre la stack real; `/lorawan/gateways` muestra los 2 gateways reales (`LiveGatewayA` EUI `AA11223344556677` y `sdafadsf` EUI `034C815CE745926A`) con región, estado, GPS y última actividad; el alta real ya estaba validada vía API.

- [x] **T7. Validación de dashboard de gateway/dispositivo con datos reales**
  - Hecho cuando: los dashboards reflejan datos de la stack real y no se rompen con la resolución correcta por tenant/application.
  - Resultado: Playwright abre `/lorawan/gateways/AA11223344556677`; cabecera con EUI/region/estado, pestañas «Panel y Mapa RF», «Live Frames» y «Credenciales TLS», métricas RF reales (RX 1480, TX 210, CRC 0.8 %, Duty cycle 0.45 %/1 %) y mapa GPS con coordenadas reales; pestaña Live Frames operativa con controles y filtros (sin tramas aún: sin dispositivos unidos).

- [x] **T8. Verificación del catálogo de vendors y recursos LoRaWAN**
  - Hecho cuando: la vista de vendors y recursos de LoRaWAN sigue funcionando, visible y consistente con el servicio real.
  - Resultado: Playwright abre `/resources/lorawan-vendors`; catálogo con plantillas reales (Dragino LHT65N, Milesight EM300-TH, Seeed SenseCAP S2103, Adeunis ARF8123AA) con región, MAC version, payload codec y acciones de crear/editar/eliminar; 0 errores de consola.

## Hito C — Cierre y regresión

- [x] **T9. Smoke test final backend + Docker**
  - Hecho cuando: la stack NodeForIA + ChirpStack funciona real, con el flujo de alta de gateway ejecutado correctamente y la respuesta HTTP final validada.
  - Resultado: login real → `POST /api/lorawan/gateways` 200 OK → listado 200 con 2 gateways → UI Playwright autenticada valida listado, dashboard y vendors con 0 errores de consola.

- [x] **T10. Registro y cierre de la tarea**
  - Hecho cuando: `MEMORY.md`, el histórico y la spec quedan sincronizados con el resultado real de la comprobación final.
  - Resultado: `MEMORY.md`, `HISTORICO_CAMBIOS_PROYECTO_ES.md`, `tasks.md` y `plan.md` actualizados con la evidencia de la validación real (03/11). Spec 017 lista para merge con squash a `develop` según el flujo Git del proyecto.

## Criterios de finalización actualizados
- Integerar el tenant de NodeForIA con el tenant en ChirpStack y no duplicar aplicaciones bajo otro tenant.
- El backend de LoRaWAN valida contra el stack real con gRPC y no depende del fallback simulado.
- El alta de gateway responde correctamente y se refleja en el dashboard real.
- La identidad de acceso es un servicio/API key estable, no una contraseña de usuario.
- La documentación y la memoria del proyecto reflejan la decisión y la evidencia final.
