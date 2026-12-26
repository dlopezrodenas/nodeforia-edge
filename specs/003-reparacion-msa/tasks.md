# Validación Edge 003 — Microservicios y black-box

[Historial de tareas del servidor](tasks-servidor.md). Las casillas siguientes solo se cierran con evidencia de Edge o una exclusión de alcance aprobada.

[Spec](spec.md) · [Plan y comandos de validación](plan.md). Orden de dependencia T0 → T9. Estimaciones de trabajo activo, aparte de builds y ejecución de la matriz. En cada cambio comenzar por la prueba que reproduce la carencia y registrar el resultado antes y después.

- [x] **T0. Contrastar alcance y aprobar diferencias con Server.** RF-1–6
  - Hecho cuando: cada RF identifica su equivalente local o exclusión aprobada.
  - 2026-12-26: contraste estático de `0d2340f54` y `ef8291306` con Edge `9280e2514a` en [plan §1](plan.md). Adaptación aprobada por el usuario. Fallo de sintaxis en WSL reproducido en `compose-utils.sh:8`. No se han validado imágenes ni despliegues de 003.
- [x] **T1. Aislar la construcción y fijar la pareja de prueba (20 min).** RF-1, RF-5
  - 2026-12-26, WSL, rama independiente de `9280e2514a`, DEB 001 `8d5ed8cf…`, Server `c5d8b690` imagen `c31c178e…`. `msa/test-images.sh` fallaba sin ID. Reactor `msa` con `-Ddocker.repo=nf003-o37xlm -Ddockerfile.skip=false` reconstruyó ambas imágenes (`be84f689…`, `8de743b2…`), Java 17 y 25. `bash msa/test-images.sh nf003-o37xlm 0.0.1` pasó y la etiqueta `stale` apuntando al otro ID fue rechazada.
  - Preparar rama `003-reparacion-msa` sobre base acordada sin arrastrar trabajo pendiente de 002. Registrar revisiones, entornos, etiquetas y un control con imagen obsoleta.
  - Hecho cuando: el build fuerza reconstrucción de ambos contextos y se detecta un ID distinto al construido sin sobrescribir imágenes ajenas.
- [x] **T2. Verificar el paquete dentro de ambas imágenes (30 min).** RF-2, RF-3
  - WSL 2026-12-26. Sin verificador se aceptaba el contexto y fallaba el control negativo. `bash msa/test-packaging.sh nf003-o37xlm 0.0.1`: 12/12 rechazos (JAR, lanzador, aplicación, instalador, biblioteca indexada y ruta para cada imagen). `bash msa/test-images.sh nf003-o37xlm 0.0.1`: 2/2 (`9297639b…`, `2f4752f9…`).
  - Probar paquetes dañados en copias temporales e incorporar la comprobación compartida a ambos Dockerfiles.
  - Hecho cuando: los dos builds correctos pasan y cada variante negativa del plan §4 falla durante la construcción con causa identificable.
- [ ] **T3. Comprobar instalación y arranque por imagen (25 min).** RF-1, RF-2
  - Ejecutar los entrypoints reales con datos desechables y registrar versión de Java, salida de instalación y acceso HTTP.
  - Hecho cuando: ambos sirven UI y API, sin errores de JVM, lanzador o classpath, y se conservan los hashes de los artefactos.
- [ ] **T4. Hacer portátil la secuencia Compose (25 min).** RF-5
  - WSL 2026-12-26. Rojo: `compose-utils.sh` no encontrado al invocar desde otra carpeta. Verde: `bash msa/test-compose.sh` → `COMPOSE_OK` con Compose v5.6.1 (seis configuraciones y perfil inválido). Falta Linux nativo.
  - Reproducir CRLF, ruta con espacios y perfil inválido. Revisar reglas LF, scripts y selección de ficheros.
  - Hecho cuando: en copias limpias Linux y WSL pasan sintaxis y configuración de ambos perfiles sin conversión manual y se rechaza el perfil inválido.
- [x] **T5. Activar la suite y validar su topología (30 min).** RF-4, RF-5
  - WSL 2026-12-26. Antes: proyecto ausente del reactor. `mvn -pl msa/edge-black-box-tests -am clean install -DblackBoxTests.skip=false -Dtest=EdgeStackTest` con JDK 17 y `-Dmaven.gitcommitid.skip=true`: 1/1. `-Dtest=NoSuchCase` falló como se esperaba. `python3 -B -m unittest discover -s msa/edge-black-box-tests -v`: 6/6, incluidos puertos, réplicas, datos previos, almacenamiento y denegaciones. El Compose de uso normal conserva tres nodos.
  - Añadir módulo Maven optativo, pruebas de selección de perfil y validación de configuración. Preparar recursos con un nodo y proxy.
  - Hecho cuando: la ejecución explícita descubre pruebas, falla con selección vacía, réplica extra, exposición directa o puerto ocupado y no cambia el Compose normal.
- [ ] **T6. Ejecutar el escenario postgres por HAProxy (30 min).** RF-4, RF-5
  - Preparar proyecto temporal, instalación, espera acotada, acceso y persistencia. Comprobar rechazo de datos previos sin eliminarlos.
  - Hecho cuando: se cuenta una instancia por servicio, UI y autenticación funcionan por proxy y la muestra MQTT se lee por REST antes y después del reinicio.
- [ ] **T7. Ejecutar el mismo escenario con hybrid (25 min).** RF-4, RF-6
  - Esperar PostgreSQL y Cassandra, comprobar el tipo de almacenamiento y correlacionar la muestra por dispositivo, clave e instante.
  - Hecho cuando: la suite común pasa tras reinicio y existe evidencia de la muestra en Cassandra; un fallback a SQL no pasa la prueba.
- [ ] **T8. Comprobar enlace, aislamiento y recuperación (30 min).** RF-4, RF-6 y aceptación Edge
  - Usar la pareja fijada en T1 y los dos perfiles; probar asignación, desconexión, telemetría local, reintento, reconexión y revocación.
  - Hecho cuando: ambos sentidos convergen sin duplicados y las comprobaciones negativas de tenant, cliente y Edge deniegan el acceso indebido.
- [ ] **T9. Documentar y contrastar la matriz final (25 min).** RF-1–6
  - Documentar CI, comandos, diagnóstico de puertos y limpieza manual. Ejecutar las puertas del plan §4 sobre los artefactos finales.
  - Hecho cuando: las cuatro combinaciones tienen informes con pruebas ejecutadas y sin fallos ni omisiones, consta arranque manual en ambos sistemas y se verifica la conservación de recursos ajenos. Registrar cualquier bloqueo sin cerrar la tarea.

## Evidencia de ejecución

| Entorno | postgres | hybrid | Arranque manual |
|---|---|---|---|
| Linux nativo | Pendiente | Pendiente | Pendiente |
| WSL | Pendiente | Pendiente | Pendiente |

Por ejecución: fecha, revisiones y versiones Edge/Server, ID de imágenes y hash del DEB, herramientas, comando, casos ejecutados/omitidos/fallidos, duración y ubicación de informes sin credenciales.
