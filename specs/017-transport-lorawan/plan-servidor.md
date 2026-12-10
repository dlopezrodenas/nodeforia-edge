# Plan 017 — Conector y gestión integral de redes LoRaWAN (ChirpStack v4)

Estado: **actualizado** (2026-11-03). La especificación se ajusta al escenario real del fork: stack Docker con NodeForIA + ChirpStack v4 compartiendo PostgreSQL, NodeForIA accesible en el host (puerto 9094) y ChirpStack en su puerto propio (8090), con resolución estable de tenant/application bajo identidad de servicio/API key.

## 1. Objetivo operativo actualizado

1. Garantizar que cada tenant de NodeForIA resuelva o cree exactamente su tenant equivalente en ChirpStack y la application lógica asociada, sin depender de la contraseña de un usuario humano.
2. Mantener una integración real con la stack Docker de ChirpStack v4 y no depender de fallback simulado en producción ni en validación.
3. Mantener NodeForIA reachable en host y ChirpStack en su puerto propio, evitando que el puerto de ChirpStack interfiera con los servicios nativos de MQTT o con NodeForIA.
4. Validar el flujo real de alta de gateway (`POST /api/lorawan/gateways`) y la vista del dashboard de gateways/dispositivos con la asignación correcta de tenant y application.
5. Dejar formalizado el patrón de identidad estable: `service/API key` + mapeo por tenant, en lugar de credenciales de usuario.

## 2. Principios de diseño

1. **Un tenant = un tenant + una application en ChirpStack**
   - NodeForIA no crea un tenant por customer; crea una agrupación lógica por propietario (`Tenant`) y una `Application` principal por cada tenant.
   - El aislamiento de `Customer` se sigue resolviendo en NodeForIA, nunca recreando la application por customer.

2. **Identidad estable de servicio**
   - El acceso a ChirpStack se hace con un token/API key estable del servicio o de la instalación.
   - No se usa la contraseña de un usuario operativo, porque un tenant puede tener varios usuarios y esas credenciales cambian.

3. **Integración real, no simulada**
   - La validación final debe ejecutarse contra el stack real levantado con Docker.
   - El fallback simulado solo puede existir como separación, no como mecanismo operativo real.

4. **Mapeo y seguridad por tenant**
   - Cada tenant de NodeForIA debe poder buscar su tenant ChirpStack por nombre/identificador estable o crearlo si no existe.
   - Luego debe buscar o crear la application asociada para ese tenant y reutilizarla.
   - Si la app ya existe bajo ese tenant, no se crea otra.

## 3. Cambios de alcance respecto a la versión anterior

### A. Revisión del cliente ChirpStack
- `ChirpstackGrpcClientService.ensureTenantApplication(...)` debe resolver el tenant correcto y no crear la application con un tenant alias equivocado.
- La resolución debe ser idempotente y segura ante reintentos concurrentes.
- Se debe conservar el cache por `TenantId` y verificar el tenant/application existentes antes de crear.

### B. Integración de servicio/API key
- `CHIRPSTACK_API_TOKEN` / `TRANSPORT_LORAWAN_CHIRPSTACK_API_TOKEN` quedan como identidad principal.
- La configuración de NodeForIA usa esos valores en el contenedor y en la conexión gRPC.
- La identidad del servicio debe ser la “credencial de larga duración”, no una credencial humana.

### C. Smoke test real en Docker
- Validar que el gateway se crea realmente en ChirpStack y no solo en memoria.
- Verificar que la respuesta HTTP del backend es exitosa y que la entidad queda con `tenantId` e identidad correctos.
- Confirmar que la UI del dashboard de gateways y dispositivos refresca sobre el flujo real.

## 4. Trabajo por hilos

### Hilo 1 — Mapeo confiable tenant/application
1. Revisar la lógica de `resolveChirpstackTenantId` y `ensureTenantApplication`.
2. Asegurar que si un tenant ya existe en ChirpStack se reutiliza y no se genera una app bajo otro tenant.
3. Añadir validación del nombre y de la identidad del servicio en la configuración del contenedor.
4. Confirmar que la cache se limpia o se invalida cuando hay un tenant inexistente o conflicto de nombre.

### Hilo 2 — Stack real de Docker
1. Mantener `docker/docker-compose.lorawan.yml` como stack maestra de integración.
2. Usar PostgreSQL compartido entre NodeForIA y ChirpStack.
3. Mantener NodeForIA en host y ChirpStack en el puerto 8090.
4. Verificar la creación del tenant/application desde el servicio real y la salud del backend.

### Hilo 3 — UI y dashboard LoRaWAN
1. Confirmar que la navegación LoRaWAN `/lorawan/...` y `/resources/lorawan-vendors` sigue funcionando.
2. Validar flujo de gateways, listados y detalle de dashboard.
3. Confirmar que no depende del path simulado ni de datos en memoria.

### Hilo 4 — Cierre y documentación
1. Registrar la decisión de identidad de servicio y de mapeo tenant/application.
2. Guardar la evidencia de smoke test real y de la resolución del bug.
3. Actualizar `MEMORY.md` y el histórico de cambios.

## 5. Tareas actualizadas

### Hito A — Integración real y mapeo por tenant
- [x] T0. Ajuste de especificación y decisión de diseño del flujo real con stack Docker y servicio API key.
- [x] T1. Corregir `ensureTenantApplication` para crear/reutilizar la `Application` bajo el tenant de ChirpStack correcto.
- [x] T2. Validar el flujo de alta de gateway real con la stack Docker levantada y el backend activo.
- [x] T3. Confirmar que el token/API key del servicio es estable y no depende de un usuario humano.
- [x] T4. Revalidar el diagnóstico de autenticación y permisos al hacer la alta de gateway con un tenant real.

### Hito B — Frontend y dashboard
- [x] T5. Mantener la sección LoRaWAN en UI con rutas y menús activos.
- [x] T6. Validar la creación y listado de gateways en la UI con la integración real.
- [x] T7. Validar dashboard de dispositivo y de gateway bajo datos reales del stack.
- [x] T8. Comprobar que el catálogo de vendors y recursos bajo `/resources/lorawan-vendors` permanece visible y funcional.

### Hito C — Cierre y regresión
- [x] T9. Ejecutar smoke test final del backend con NodeForIA y ChirpStack activos.
- [x] T10. Registrar evidencia, actualizar memoria y dejar la especificación lista para merge.

## 6. Criterios de aceptación actualizados

- Cada tenant de NodeForIA puede resolver el tenant equivalente en ChirpStack y crear o reutilizar la application correcta.
- El backend de LoRaWAN funciona con el stack real Docker y no necesita el modo simulado para la creación de gateway.
- El flujo HTTP de alta de gateway en `POST /api/lorawan/gateways` responde con éxito con el tenant correcto.
- La UI de gateway/device dashboard refleja la realidad del stack real y no se rompe por un mapeo incorrecto.
- La identidad de integración es una API key/servicio estable, no una contraseña de usuario.

## 7. Riesgos y dependencias

- Dependencias del entorno: Docker, PostgreSQL compartido, token API de ChirpStack generado por la stack real.
- Riesgo principal: tenant/application mismatch por nombre o tenant fallido.
- Riesgo de seguridad: usar credenciales humanas en lugar de servicio/API key.
- Riesgo de regresión del frontend: rutas o importaciones de LoRaWAN rotas tras los cambios.

## 8. No olvidarse

- Mantener `MEMORY.md` con la decisión de diseño y la evidencia final.
- Mantener la especificación en `specs/017-transport-lorawan/` sincronizada con el código real.
- No cerrar la tarea sin smoke test real con ChirpStack activo.
