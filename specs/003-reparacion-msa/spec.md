# Spec 003 — Reparación de microservicios y black-box

Estado Edge: adaptación aprobada el 2026-12-26; pendiente de implementación y validación.

## Alcance aprobado para Edge

Los siguientes criterios sustituyen para Edge los equivalentes históricos de abajo. Se conservan las historias, requisitos no funcionales, casos límite y exclusiones del original. [Contraste y plan](plan.md) · [Tareas](tasks.md).

- RF-1: CUANDO se construyan las imágenes de Edge, EL SISTEMA generará `tb-edge` y `tb-edge-node` y ambas arrancarán con la interfaz integrada accesible. Los servicios independientes `web-ui`, `js-executor`, `vc-executor` y `nf-node` pertenecen al despliegue Server.
- RF-2: CUANDO arranque cada imagen Edge, EL SISTEMA ejecutará la instalación y la aplicación con un runtime Java compatible, sin errores de JVM ni de classpath. Se excluye el contenedor `vc-executor` local, no la comprobación de runtime.
- RF-3: SI falta el JAR, el lanzador, una clase de entrada o una dependencia necesaria, o hay una ruta de arranque sin resolver, ENTONCES EL SISTEMA rechazará la construcción de la imagen afectada antes de desplegarla.
- RF-4: CUANDO se ejecute la suite black-box de Edge, EL SISTEMA expondrá HAProxy al cliente de pruebas como única entrada de Edge, con una instancia de cada servicio requerido y un único nodo Edge.
- RF-5: MIENTRAS se trabaje en Linux nativo o WSL, EL SISTEMA permitirá construir, instalar, arrancar, probar y detener el stack con la misma secuencia de comandos.
- RF-6: CUANDO se seleccione el perfil híbrido, EL SISTEMA superará los mismos escenarios que con PostgreSQL y conservará la telemetría en Cassandra tras el reinicio.

**Cierre Edge:** build de ambas imágenes, suite Maven propia con casos efectivamente ejecutados en `postgres` e `hybrid` y arranque manual contrastado en Linux nativo y WSL. En un entorno desechable se verificará acceso por HAProxy, escritura y lectura de datos ficticios antes y después del reinicio y sincronización observable con NodeForIA. Registrar versiones, resultados y pruebas negativas por RF en `tasks.md`.

---

## Referencia histórica de Server (no acredita Edge)

Los requisitos siguientes son la referencia funcional del servidor. Versiones, rutas, resultados y cierres históricos se refieren a NodeForIA. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).
Estado histórico en NodeForIA: implementada
## Contexto y objetivo
Tras el rebranding y los cambios estructurales del fork, los microservicios dockerizados (msa) y la suite black-box quedaron rotos: imágenes que no arrancaban (vc-executor sin runtime Java, nf-node con classpath explotado), HAProxy no accesible públicamente en las pruebas, incompatibilidades de docker compose en WSL y fallos con Cassandra/NoSql. Esta iteración (mar 2026, histórico 51-67) devuelve el stack de microservicios a un arranque fiable y deja la suite black-box verde con una réplica por servicio.
## Usuarios / actores
- Equipo de desarrollo: necesita un stack MSA local fiable para depurar y validar.
- CI/QA: ejecuta black-box como puerta de calidad antes de publicar imágenes.
## Historias de usuario
- H1: Como desarrollador quiero que `docker compose` levante todos los microservicios sin errores para trabajar en local.
- H2: Como QA quiero ejecutar la suite black-box con una réplica por servicio para validar el sistema extremo a extremo.
- H3: Como desarrollador en Windows/WSL quiero que los scripts de compose funcionan igual que en Linux nativo para no mantener dos entornos.
## Requisitos funcionales (criterios de aceptación en EARS)
- RF-1: CUANDO se construyen las imágenes con `mvn clean install -DskipTests -Ddockerfile.skip=false`, EL SISTEMA generará imágenes Docker de todos los microservicios (web-ui, js-executor, vc-executor, nf-node) que arrancan sin errores de runtime.
- RF-2: CUANDO arranca el contenedor vc-executor, EL SISTEMA dispondrá del runtime Java necesario y ejecutará el servicio sin fallos de classpath ni de JVM ausente.
- RF-3: SI el classpath de nf-node contiene rutas o comodines mal resueltos, ENTONCES EL SISTEMA fallará en build (no en arranque) tras corregir el empaquetado del jar/dependencias.
- RF-4: CUANDO se ejecuta la suite black-box, EL SISTEMA expondrá HAProxy públicamente para que los tests accedan al stack como lo haría un cliente real, con una réplica por servicio.
- RF-5: MIENTRAS el entorno sea WSL, EL SISTEMA aceptará los mismos comandos `docker compose` que en Linux nativo, sin rutas ni flags incompatibles.
- RF-6: SI el despliegue usa Cassandra/NoSql, ENTONCES EL SISTEMA arrancará los microservicios y pasará los escenarios black-box contra esa base de datos.
## Requisitos no funcionales
- Reproducibilidad: mismo resultado de build/arranque en Linux y WSL.
- Tiempos: suite black-box ejecutable en CI sin intervención manual.
- Aislamiento: cada microservicio con una réplica en black-box para determinismo.
## Casos límite
- Imágenes cacheadas obsoletas: rebuild forzado en CI para evitar falsos verdes.
- Puertos de HAProxy ocupados en local: error claro y documentado.
- Volúmenes Docker con datos previos incompatibles: procedimiento de limpieza documentado (nunca borrado automático).
## Fuera de alcance
- Alta disponibilidad multi-réplica en black-box (una réplica por servicio).
- Optimización de tamaños de imagen o migración a otros runtimes de contenedores.
## Criterios de finalización
- Build con imágenes en verde: `mvn clean install -DskipTests -Ddockerfile.skip=false`.
- Black-box en verde: `cd msa/black-box-tests && mvn clean install -DblackBoxTests.skip=false`.
- Verificación manual del arranque del stack completo en WSL y en Linux.
## Dudas abiertas
- Ninguna.
