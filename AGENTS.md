# nodeforia-edge

Este repositorio contiene una plataforma IoT basada en ThingsBoard Edge. Permite a los operadores procesar telemetría y generar alarmas en el sitio, incluso sin conexión, y sincronizar datos con ThingsBoard cuando se recupera la conectividad.

## Mapa del proyecto

- `pom.xml`: reactor Maven, compilación Java 17 y versiones compartidas.
- `application/`: aplicación de servidor, controladores, servicios y pruebas de integración.
- `common/`: modelos y contratos compartidos; revisar `common/proto/` y `common/edge-api/` cuando cambie la comunicación entre Edge y la nube.
- `dao/`: persistencia. `rule-engine/`: evaluación de reglas. `netty-mqtt/`: componentes MQTT.
- `ui-ngx/`: interfaz Angular 20 y TypeScript. `rest-client/`: cliente de la API.
- `msa/`, `docker-edge/` y `packaging/`: servicios auxiliares, despliegue y distribución.

## Desarrollo y verificación

Desde la raíz, `mvn test` ejecuta la fase de pruebas del reactor. Para validar solo un módulo y sus dependencias, por ejemplo el modelo compartido, usa `mvn -pl common/data -am test`. Para preparar los artefactos y repartir las suites de integración por grupos, sigue `TEST_FAST.md`; algunas pruebas necesitan Docker.

Para compilar e instalar sin ejecutar pruebas ni generar paquetes de distribución: `mvn clean install -DskipTests -Dpkg.skip=true`. Este paso no valida los tests. En `ui-ngx/`, con las dependencias instaladas, usa `yarn start`, `yarn lint` o `yarn build`.

## Flujo SDD

Para trabajo de paridad, empieza por [el índice NodeForIA ↔ Edge](docs/paridad-nodeforia.md). Las specs 001–017 mantienen los IDs de NodeForIA. Lee `spec.md`, `plan.md` y `tasks.md` locales; los documentos con sufijo `-servidor.md` son evidencia histórica del servidor. Actualiza el estado de Edge únicamente con resultados de Edge. No copies el cierre ni los números de versión del servidor.

Es obligatorio comprobar cómo resolvió la especificación el servidor o si ya existe un trabajo similar, porque Edge y el servidor comparten gran parte del núcleo. Usa el checkout de [NodeForIA Server](https://github.com/dlopezrodenas/platformIoTServer) disponible en tu entorno.

La referencia de implementación es el checkout del servidor NodeForIA; el índice fija la revisión de origen. Edge parte del reactor `tech.nodeforia:thingsboard:4.3.1.9EDGE` y arranca en `application/src/main/java/tech/nodeforia/server/TbEdgeApplication.java`. Para sincronización, contrasta `EdgeRpcClient` en `common/edge-api/`, `EdgeRpcService` en `application/` y la persistencia de eventos en `dao/`. Para despliegues compara `docker-edge/` y `msa/pom.xml` con el plan: los nombres de servicios, paquetes Java y scripts de upgrade del servidor no son rutas intercambiables.

En UI consulta la [guía visual](documentation/debug/nodeforia/GUIA_ESTETICA_FRONTEND_ES.md) y cubre todos los recursos de `ui-ngx/src/assets/locale/`, incluidos los textos accesibles. En backend valida rol y propiedad en cada operación y conserva la auditoría de entidades. Para reporting valida vista previa, generación y descarga con el mismo conjunto de datos; conserva la separación entre PDF en worker y CSV en streaming.

Lee `MEMORY.md`, `docs/constitution.md` y la spec activa antes de implementar. Usa `/sdd-spec`, `/sdd-plan` y `/sdd-tasks` para relacionar cada cambio con un requisito comprobable. Valida en el módulo afectado y registra qué pruebas ejecutaste y cuáles quedaron pendientes. `specs/000-ejemplo/` es una referencia de formato.

Al cerrar una tarea, actualiza `MEMORY.md` con decisiones y pendientes que necesite la siguiente sesión. Mantén la memoria breve y libre de credenciales o datos de usuarios.
