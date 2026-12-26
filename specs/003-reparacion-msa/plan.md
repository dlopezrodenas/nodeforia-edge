# Plan Edge 003 — Microservicios y black-box

Estado: en ejecución. [Adaptación aprobada](spec.md) · [Plan histórico](plan-servidor.md) · [Tareas Edge](tasks.md).

Decisión de ejecución: `EdgeStackTest` y `EdgeBlackBoxTest` son las puertas JUnit de Maven. La orquestación `EdgeStack`, los clientes y las comprobaciones residen en Python 3 junto al POM, siguiendo el patrón de 002 para no añadir librerías Docker. Se transforma el JSON de `docker compose config` en un directorio nuevo en lugar de copiar directorios de datos del operador. La configuración de HAProxy está en `src/test/resources/`. La puerta CI es un script local para runners con la imagen coordinada ya disponible.

## 1. Contraste del 2026-12-26

Referencia de importación: `platformIoTServer@0d2340f54`. Checkout consultado: `~/github/platformIoTServer@ef829130644855b519bb36473a7e6b4d96babd0b`. Entre ambas revisiones no cambian los seis RF ni el plan de 003. Edge: `9280e2514a`, distribución `0.0.1`, con 002 local sin integrar; sin cambios locales en `msa/`, `docker-edge/` ni el POM raíz. Fijar de nuevo la pareja antes de construir. La aceptación de 002 usa otro arnés y no acredita este Compose.

| RF | Qué hizo Server | Situación observada en Edge |
|---|---|---|
| 1 | `msa/pom.xml` activa `web-ui`, `js-executor`, `vc-executor`, `vc-executor-docker` y `nf-node` entre otros. | Parcial. Solo `tb-edge` y `tb-edge-node` activos; `msa/web-ui/` solo versiona `negotiator.d.ts`. Los dos POM copian el DEB y construyen con `dockerfile.skip=false`. Falta probar ambas imágenes. |
| 2 | El Dockerfile efectivo es `msa/vc-executor-docker/docker/Dockerfile`; en HEAD instala `temurin-25-jre`. | Servicio exclusivo de Server. `msa/tb-edge/docker-tb-edge/Dockerfile` usa OpenJDK 17 y `msa/tb-edge-node/docker/Dockerfile` hereda OpenJDK 25 de `msa/pom.xml`. Verificar las dos bases con el artefacto Edge, sin migrar el compilador. |
| 3 | Aunque el plan histórico habla de eliminar rutas extraídas, `start-nf-node.sh` contempla `BOOT-INF/classes`, `BOOT-INF/lib/*` y alternativa JAR en ambas revisiones. | Parcial. `start-tb-edge*.sh` usa el JAR instalado y `PropertiesLauncher`. El `chmod` del Dockerfile no comprueba contenido ni resolución de dependencias. |
| 4 | `msa/black-box-tests` incluye `ContainerTestSuite`, `DockerComposeExecutor` y recursos `docker-compose.*-test-extras.yml` con selección de réplicas y HAProxy. | Suite ausente: `msa/edge-black-box-tests/` solo versiona `log.txt`. `docker-edge/docker-compose.yml` publica puertos fijos y enlaza tres nodos; `haproxy/config/haproxy.cfg` referencia los tres. |
| 5 | `DockerComposeExecutor` detecta el complemento Compose y la variante heredada. | Parcial, fallo reproducido: `composeVersion` existe pero `bash -n docker-edge/compose-utils.sh` desde WSL falla en línea 8 por `CR` en este checkout. `git ls-files --eol` muestra índice LF y copia CRLF en scripts y `.env`. |
| 6 | `docker-compose.hybrid-test-extras.yml` incluye Cassandra. | Parcial. `docker-compose.hybrid.yml`, `tb-edge.hybrid.env` y `additionalStartupServices` contemplan PostgreSQL 16 y Cassandra 4.1. Falta demostrar escritura real en Cassandra y persistencia; subir los contenedores no lo prueba. |

## 2. Componentes y decisiones

1. **Imágenes (RF-1–3).** Revisar `msa/{tb-edge,tb-edge-node}/pom.xml`, ambos Dockerfiles y los scripts `docker/{start-*,install-*,upgrade-*}.sh` existentes. Compartir en `msa/` una comprobación de imagen copiada al contexto de ambos builds. Validar como usuario efectivo Java, rutas ya filtradas, JAR legible, lanzador, `TbEdgeInstallApplication`, `TbEdgeApplication` y dependencias requeridas contra el paquete generado. Comparar inventario de librerías con el del artefacto original y probar resolución sin iniciar servicios externos. No extraer el classpath de Server ni ocultar errores con reintentos. Probar `tb-edge` por separado y `tb-edge-node` en Compose; nunca son dos réplicas del mismo ensayo.
2. **Portabilidad (RF-5).** Acotar LF en `.gitattributes` a scripts, ficheros de entorno y entradas de empaquetado afectadas. Revisar `docker-edge/compose-utils.sh`, `docker-{install-tb,start-services,stop-services}.sh`: resolver rutas respecto al script, respetar argumentos con espacios, propagar errores y usar la misma selección de ficheros en todas las fases. Evitar copias por sistema operativo y conversiones manuales en CI.
3. **Suite (RF-4–6).** Crear `msa/edge-black-box-tests/pom.xml` y activación explícita en `msa/pom.xml` con `blackBoxTests.skip=false`. Reutilizar infraestructura de pruebas del reactor y clientes existentes antes de añadir dependencias. En `src/test/java/tech/nodeforia/server/msa/`: `EdgeStack` controla el ciclo de vida; `EdgeStackTest` comprueba reglas sin Docker; `EdgeBlackBoxTest` comprueba el despliegue. Una selección vacía o todos los casos omitidos debe fallar. No importar la suite de servicios de nube.
4. **Topología (RF-4, RF-6).** En `src/test/resources/` crear configuración black-box de Compose y HAProxy. Partir de `docker-edge/docker-compose.yml`, `docker-compose.redis.yml` y el fichero de base elegido, en copia temporal. Producir una configuración efectiva de prueba sin `tb-edge2/3`, sus enlaces, puertos directos, nombres globales ni montajes originales; sustituir listas en vez de acumularlas. Configurar únicamente `tb-edge1` en los backends HTTP y MQTT. Comprobar la configuración antes de arrancar y contar instancias reales después. Mantener el despliegue normal de tres nodos. Publicar solo HAProxy en loopback accesible al runner, con puertos configurables; fallar indicando el puerto ocupado.
5. **Interfaz y enlace (RF-1, RF-4–6).** Verificar por HTTP el HTML y un recurso real de la UI integrada; comprobar login y lectura autenticada por HAProxy. No crear pantallas. Usar un Server desechable con imagen y revisión identificadas, alta de Edge y credenciales efímeras; reutilizar el patrón de `specs/002-secciones-cliente/acceptance.py` para preparar datos, no su arranque directo como sustituto de Compose. Acceso directo a Server solo para provisión y contraste; consultas internas a bases solo como evidencia auxiliar.
6. **Operación (RF-1–6).** Documentar en `docker-edge/README.md` y en la entrada CI del repositorio la misma secuencia para ambos entornos. Etiquetas locales únicas por ejecución, reconstrucción forzada sin reutilizar `latest` previo y comparación de ID ejecutado con ID construido. No publicar. Sin cambios previstos de esquema, REST ni RPC; si se necesitan, detener y revisar alcance y consumidores.

## 3. Algoritmo y pruebas

Funciones puras propuestas: `selectFiles(database, cache)` rechaza valores desconocidos; `validateTopology(config, expectedImage)` devuelve infracciones de servicios, puertos, rutas e imagen; `compareSamples(expected, actual)` compara clave, instante y valor, sin duplicados. Inyectar reloj y límite de espera en la lógica de reintentos; distinguir servicio aún no disponible de error de instalación.

```text
para cada entorno y perfil, con identificador y directorio nuevos:
  validar requisitos, puertos, imagen y topología; rechazar datos previos
  preparar Server, tenant, cliente, Edge y dispositivo ficticios
  iniciar dependencias y esperar disponibilidad con plazo
  ejecutar instalación una vez; arrancar nodo y proxy; verificar instancias
  comprobar UI, login, denegación sin permiso, MQTT y lectura REST
  escribir muestra fechada; comprobar lectura y backend de almacenamiento
  reiniciar Edge sin reinstalar; autenticar de nuevo y releer la misma muestra
  interrumpir solo enlace cloud; escribir otra muestra; reconectar y verificar convergencia
  repetir entrega; comprobar ausencia de duplicados y revocación del acceso
siempre: recoger informes y logs sin secretos; detener solo recursos propios
```

Separar denegaciones para otro tenant, cliente y Edge. Acreditar enlace con asignación Server→Edge y telemetría Edge→Server; registrar IDs y tiempos. Esperas acotadas con diagnóstico, sin intervención. Nunca purgar volúmenes existentes: ante incompatibilidad abortar y documentar limpieza manual por nombre y proyecto.

## 4. Puertas reproducibles previstas

| RF | Comprobación y resultado exigido |
|---|---|
| 1–3 | Desde raíz `mvn clean install -DskipTests -Ddockerfile.skip=false` en entorno aislado. Verificar los dos IDs, DEB, Java, instalación y arranque real. En contextos temporales retirar JAR, clase o dependencia e introducir ruta inválida por separado: cada build negativo debe fallar antes del arranque. |
| 4–5 | `bash -n` por script y `docker compose config` con la composición efectiva de cada perfil; ensayar ruta con espacios, puerto ocupado, imagen obsoleta y directorio preexistente. Registrar arranque manual en WSL y Linux nativo por separado. |
| 4–6 | Desde raíz `mvn -pl msa/edge-black-box-tests -am clean install -DblackBoxTests.skip=false -Ddatabase=postgres`; repetir con `-Ddatabase=hybrid`. Son comandos objetivo del nuevo módulo. Conectar `database` con `DATABASE` del entorno temporal. Exigir informes del módulo con casos ejecutados, cero fallos, errores u omisiones y verificación del almacenamiento efectivo por perfil. |
| 1–6 | Matriz Linux nativo/WSL × postgres/hybrid; registrar en tareas revisión de ambos extremos, versiones de herramientas, hashes, perfil, comandos, recuentos, duración, logs saneados y pendientes. No sustituir Linux nativo por otra sesión WSL. |
