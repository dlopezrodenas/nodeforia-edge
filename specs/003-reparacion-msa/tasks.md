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
- [x] **T3. Comprobar instalación y arranque por imagen (25 min).** RF-1, RF-2
  - `SERVER_IMAGE=nodeforia/nf-node:spec021-candidate-c5d8b690 python3 -B msa/edge-black-box-tests/smoke.py`, WSL `nf003-04236962e975`: `INSTALL_OK` y `SMOKE_OK` en ambos entrypoints, login, usuario autenticado, HTML y JS reales. Se separó el plazo de instalación del de login tras agotar el plazo compartido. En las mismas imágenes `bash msa/test-packaging.sh nf003-final-o37 0.0.1`: 12/12 rechazos.
  - 2026-12-26. `bash msa/test-install-failure.sh` reprodujo código 0 tras fallo 42. Al propagar el error en `start-tb-edge.sh` pasó en la imagen reconstruida. `bash msa/test-images.sh nf003-final-o37 0.0.1`: Java 17/25, IDs `a0b5f535…`/`096b9ddf…`. El login requiere esperar a que finalice el arranque; un 302 temporal no acredita acceso.
  - Ejecutar los entrypoints reales con datos desechables y registrar versión de Java, salida de instalación y acceso HTTP.
  - Hecho cuando: ambos sirven UI y API, sin errores de JVM, lanzador o classpath, y se conservan los hashes de los artefactos.
- [ ] **T4. Hacer portátil la secuencia Compose (25 min).** RF-5
  - WSL 2026-12-26. Rojo: `compose-utils.sh` no encontrado al invocar desde otra carpeta. Verde: `bash msa/test-compose.sh` → `COMPOSE_OK` con Compose v5.6.1 (seis configuraciones y perfil inválido), también en copia limpia con `core.autocrlf=true`. Falta Linux nativo.
  - Reproducir CRLF, ruta con espacios y perfil inválido. Revisar reglas LF, scripts y selección de ficheros.
  - Hecho cuando: en copias limpias Linux y WSL pasan sintaxis y configuración de ambos perfiles sin conversión manual y se rechaza el perfil inválido.
- [x] **T5. Activar la suite y validar su topología (30 min).** RF-4, RF-5
  - WSL 2026-12-26. Antes: proyecto ausente del reactor. `mvn -pl msa/edge-black-box-tests -am clean install -DblackBoxTests.skip=false -Dtest=EdgeStackTest` con JDK 17 y `-Dmaven.gitcommitid.skip=true`: 1/1. `-Dtest=NoSuchCase` falló como se esperaba. `python3 -B -m unittest discover -s msa/edge-black-box-tests -v`: 6/6, incluidos puertos, réplicas, datos previos, almacenamiento y denegaciones. El Compose de uso normal conserva tres nodos.
  - Añadir módulo Maven optativo, pruebas de selección de perfil y validación de configuración. Preparar recursos con un nodo y proxy.
  - Hecho cuando: la ejecución explícita descubre pruebas, falla con selección vacía, réplica extra, exposición directa o puerto ocupado y no cambia el Compose normal.
- [x] **T6. Ejecutar el escenario postgres por HAProxy (30 min).** RF-4, RF-5
  - Primer ensayo `nf003-b809e2bad02d`: `STACK_OK postgres`; publicación rechazada por `-W` no admitido por `mosquitto_pub`. Eliminado, `MQTT_PUBLISH_OK` contra broker desechable. Pareja final: `mvn -f msa/edge-black-box-tests/pom.xml clean install -DblackBoxTests.skip=false -Ddatabase=postgres -Dmaven.gitcommitid.skip=true` 2/2 (20:43), incluido MQTT por HAProxy, reinicio y comprobación directa en `ts_kv`. WSL `/tmp/nf003-postgres2.log`.
  - Preparar proyecto temporal, instalación, espera acotada, acceso y persistencia. Comprobar rechazo de datos previos sin eliminarlos.
  - Hecho cuando: se cuenta una instancia por servicio, UI y autenticación funcionan por proxy y la muestra MQTT se lee por REST antes y después del reinicio.
- [x] **T7. Ejecutar el mismo escenario con hybrid (25 min).** RF-4, RF-6
  - WSL: primer ensayo agotó 360 s en instalación. Plazo específico 900 s, salida capturada por Surefire. `mvn -pl msa/edge-black-box-tests -am clean install -DblackBoxTests.skip=false -Ddatabase=hybrid -Dmaven.gitcommitid.skip=true` 2/2 (16:48), `nf003-0b3c64213b86`, `STORAGE_OK hybrid` en `thingsboard.ts_kv_cf` y `PERSISTENCE_OK` después de reiniciar Edge. `/tmp/nf003-hybrid2.log`.
  - Esperar PostgreSQL y Cassandra, comprobar el tipo de almacenamiento y correlacionar la muestra por dispositivo, clave e instante.
  - Hecho cuando: la suite común pasa tras reinicio y existe evidencia de la muestra en Cassandra; un fallback a SQL no pasa la prueba.
- [x] **T8. Comprobar enlace, aislamiento y recuperación (30 min).** RF-4, RF-6 y aceptación Edge
  - `EdgeBlackBoxTest` verde en T6 y T7 con la misma `acceptance.py`: dispositivo asignado desde Server, exclusión de otro tenant, cliente y Edge, corte de red cloud, doble publicación local con mismo instante, reconexión, comparación exacta de muestras, desasignación y pérdida de acceso local. El log de T7 recoge `ISOLATION_OK`, `RESYNC_OK` y `REVOCATION_OK`.
  - Usar la pareja fijada en T1 y los dos perfiles; probar asignación, desconexión, telemetría local, reintento, reconexión y revocación.
  - Hecho cuando: ambos sentidos convergen sin duplicados y las comprobaciones negativas de tenant, cliente y Edge deniegan el acceso indebido.
- [ ] **T9. Documentar y contrastar la matriz final (25 min).** RF-1–6
  - 2026-12-26. `mvn -N license:check` correcto (75 OK, 1 desconocido, ninguno ausente). Al terminar seguían activos los siete contenedores originales y no quedaban contenedores ni redes `nf003`. Solo hay contexto Docker local con kernel WSL2. Pendientes: Linux nativo, arranques manuales y ejecución integral del script de CI en checkout limpio.
  - Puerta CI `bash msa/verify-msa.sh` y manual en `docker-edge/README.md`. WSL2 Ubuntu 24.04, Maven/JDK 17, Docker 29.9.2, Compose v5.6.1. Reactor `clean install -DskipTests -Ddockerfile.skip=true -Dmaven.gitcommitid.skip=true` 39/39; ejecución separada de imágenes con `-Ddockerfile.skip=false`. SHA-256 DEB `ebbd5aee30bb0f61b768b0b578cb5d134fa0ae7237a7ba4ddf73c31a7f942367`. Pruebas auxiliares Python 8/8. No equivale al recorrido completo de CI.
  - Documentar CI, comandos, diagnóstico de puertos y limpieza manual. Ejecutar las puertas del plan §4 sobre los artefactos finales.
  - Hecho cuando: las cuatro combinaciones tienen informes con pruebas ejecutadas y sin fallos ni omisiones, consta arranque manual en ambos sistemas y se verifica la conservación de recursos ajenos. Registrar cualquier bloqueo sin cerrar la tarea.

## Evidencia de ejecución

| Entorno | postgres | hybrid | Arranque manual |
|---|---|---|---|
| Linux nativo | Pendiente | Pendiente | Pendiente |
| WSL | 2/2 | 2/2 | Automatizado 2/2; manual pendiente |

Pareja final WSL (2026-12-26, sin fallos ni omisiones en las ejecuciones verdes): Edge `0.0.1` sobre `9280e2514a`, Server `0.7.2-DEV` de `c5d8b690`. IDs SHA-256:

- `tb-edge`: `a0b5f5352a00ce8747203eae01397447da6167f6645f1e662a4f5d1393b8c02c`.
- `tb-edge-node`: `096b9ddf915eb292f01adce71162182ea3552c8bc643fbc51da00e68592f374d`.
- Server: `c31c178eb5f3e5cbbf9da245a8e46448a11755b353a99390db698d001a5325b1`.
