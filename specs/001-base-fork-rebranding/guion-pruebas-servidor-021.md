# Guion de pruebas Edge contra NodeForIA actual (spec 021)

Objetivo: que el repositorio Edge compruebe el código publicado del servidor tras la spec 021, sin usar producción, etiquetas mutables ni un mock como evidencia. El resultado debe registrar por separado lo que pasa en Edge local y la interoperabilidad real; un fallo del servidor no convierte en verde un caso no ejecutado.

## 1. Estado exacto del servidor a probar

- Rama publicada de la spec: `origin/021-sincronizacion-edge-sin-conexion`, commit `9086ee973ddc0a4ae1d885813cfe256ff6a2d683`.
- `origin/develop`: commit `ef829130644855b519bb36473a7e6b4d96babd0b` (incluye la fusión de la spec 021; solo añade documentación SDD respecto de la rama anterior).
- Versión Maven: `0.7.2-DEV`.
- La imagen validada localmente el 18/12/2026 se construyó desde el commit de código `c5d8b6909c59a4e51fbc46243aa1a3952498c744` (su contenido de producto está incluido en `9086ee973`; el historial se consolidó después en un único commit): JAR ejecutable SHA-256 `4bfce19d2a712bf5915dfc989df38c6cd8b6e91572053643c67c00788f779c57`, imagen `sha256:c31c178eb5f3e5cbbf9da245a8e46448a11755b353a99390db698d001a5325b1`. Si esa imagen no está disponible en el daemon local, reconstruirla desde `9086ee973` o `ef8291306` y registrar el digest nuevo; no usar una etiqueta como identidad.
- Edge NodeForIA de aceptación final (spec 001, T10): DEB `0.0.1-1`, revisión Git `1deded73e580b1f354997ca3bdb061783ef275cd`, SHA-256 `8d5ed8cf3ad028d9aeadfcdb0c84df09efdacb7a070c2843331ae2732af608da`. Incluye la compatibilidad RPC/SCADA y la normalización de widgets sincronizados.
- Control histórico de comparación: commit `019ecc53d212f6021bb905ef560989039c108c76`, imagen `sha256:7b3dee8a22a05b0d4a3989a3510562ac88d054cefb5c0643a959b756de4eb2ff`.
- Edge de control histórico: DEB `tb-edge-4.3.1.9.deb`, SHA-256 `1ab4d17ccee19eaad89a7152953374ea85dda423e001fb62cfaa702ecfffdb3c`. Es referencia documental de T1, no requisito de cierre de T10.
- Precedente del fork Edge: DEB `0.0.1` empaquetado desde la revisión `6195df0734326718b96bb24c6c7efd050c174ece`, SHA-256 `cc5ac433cc7781f69f3c32431c49a3a324ce735f644e92bdcac59fa9199dff1a`; usar el DEB que corresponda a la revisión que se declare en el ensayo y calcular su SHA-256 antes de empezar.

Comandos de preflight en el checkout del servidor:

```bash
git fetch origin
git checkout 9086ee973ddc0a4ae1d885813cfe256ff6a2d683
git rev-parse HEAD
grep -n '<version>0.7.2-DEV</version>' pom.xml | head
```

Si ya existe una imagen construida, acreditar su contenido y no solo el nombre:

```bash
docker image inspect nodeforia/nf-node:0.7.2-DEV \
  --format '{{.Id}} {{json .Config.Labels}}'
```

Para reconstruir desde fuente en un entorno aislado (JDK 25 para compilar, Node/Yarn para la UI, Docker disponible), usar el procedimiento del servidor `documentation/COMPILACION_Y_PRUEBAS_ES.md`: desde la raíz `mvn clean install -DskipTests -Ddockerfile.skip=false`. Para una reconstrucción mínima cuando las imágenes base ya están construidas, empaquetar el JAR y una imagen derivada sustituyendo el JAR extraído y `data/` por los del commit; en ambos casos anotar commit, SHA-256 del JAR y digest de la imagen. No publicar la imagen ni tocar el Compose de producción.

## 2. Entorno aislado y datos ficticios

1. Crear una red Docker interna desechable para servidor, PostgreSQL y Edge; publicar solo los puertos locales estrictamente necesarios (por ejemplo `127.0.0.1`).
2. Usar PostgreSQL 16 desechable y una base restaurada o instalada con `INSTALL_TB=true`. Para la prueba de caducidad, usar solo datos ficticios.
3. Levantar el servidor NodeForIA con la imagen acreditada; esperar login REST correcto y comprobar que la UI incluida corresponde al mismo artefacto.
4. Registrar antes del ensayo: revisión Git, digest de servidor, SHA-256 del DEB Edge, estado inicial (Edge registrado, dispositivo asignado, credenciales ficticias, regla persistida, telemetría y SVG de prueba), y variables de red. No incluir tokens ni contraseñas en la evidencia.
5. Tener un segundo ámbito aislado (otro cliente o tenant) para los checks negativos de RF-4/RF-8.

## 3. Matriz obligatoria de pruebas

Los casos marcados con **S** pueden ejecutarse contra el backend del servidor en el checkout `9086ee973` como control de regresión adicional:

```bash
export MAVEN_OPTS="-Xmx1024m"
export NODE_OPTIONS="--max_old_space_size=4096"
export SUREFIRE_JAVA_OPTS="-Xmx1200m -Xss256k -XX:+ExitOnOutOfMemoryError"
```

```bash
# DAO y nodo de regla
mvn -B -pl dao,rule-engine/rule-engine-components \
  -Drule-engine.tests.skip=false -Dsurefire.failIfNoSpecifiedTests=false \
  -DforkCount=1 -Dparallel=none \
  -Dtest=EdgePendingChangeServiceTest,EdgeEventServiceTest,TbMsgPushToEdgeNodeTest test
```

```bash
# Integración PostgreSQL: dispositivo, telemetría, alcance y avisos
mvn -B -pl application -DforkCount=1 -Dparallel=none \
  -Dtest=DeviceEdgeTest,TelemetryEdgeTest,EdgeSectionScopeServiceTest,NotificationRuleApiTest#testExpiredAutomaticChangeUsesOnlyTheAuthorizedExplicitOperator+testEdgeConnectionRuleTargetsOnlyTheConfiguredOperator test
```

Con broker Kafka 3.9.1 aislado en `localhost:19092`, repetir la pareja de dispositivo/telemetría con:

```bash
mvn -B -pl application -DforkCount=1 -Dparallel=none \
  -Dqueue.type=kafka -Dqueue.kafka.bootstrap.servers=localhost:19092 \
  -Dtest=DeviceEdgeTest,TelemetryEdgeTest test
```

Recuentos de referencia ya obtenidos en `9086ee973`/`ef8291306`: DAO 8/8, nodo de regla 5/5, aplicación PostgreSQL 28/28 y Kafka 12/12. Un resultado vacío u omitido no cuenta como verde.

### C1. Conexión y campos editables (RF-1, RF-6)

Con Edge `4.3.1.9EDGE` (y después el DEB `0.0.1` si está disponible) ya sincronizado:

- Cambiar con conexión nombre, etiqueta, descripción, perfil, firmware, software, transporte MQTT y, cuando aplique, `gateway` y `overwriteActivityTime`.
- Comprobar que Edge recibe los cambios y que el servidor registra auditoría `UPDATED` de la operación.
- Mantener el mismo UUID de dispositivo en ambos extremos.

### C2. Corte y recuperación automática de dispositivo (RF-1, RF-3, RF-6)

1. Cortar solo el enlace RPC Edge–servidor; esperar a que NodeForIA marque el Edge como inactivo.
2. Editar mientras está desconectado: nombre nuevo, etiqueta nueva, descripción nueva, y si están disponibles perfil/firmware/software/transporte MQTT.
3. Reconectar sin pulsar **Sync Edge**.
4. Esperar y verificar que el mismo UUID recibe el nombre vigente y los demás campos editados. El control `019ecc53d` no los recuperaba; el candidato sí.
5. Repetir un cambio con al menos dos revisiones durante el corte y una entrega antigua duplicada; el valor final debe ser el más reciente y no debe duplicarse la entidad.
6. Comprobar que **Sync Edge** sigue disponible y que una edición conectada posterior conserva la auditoría.

### C3. Atributos compartidos con propagación explícita (RF-2, RF-3)

Preparar una regla real en la cadena efectiva del dispositivo ficticio: `Attributes Updated` (`ATTRIBUTES_UPDATED`) de ámbito `SHARED_SCOPE` hacia el nodo existente **Push to Edge** para el Edge asignado. No añadir otro productor; si no existe la regla, el control negativo debe demostrar que el atributo no se recupera automáticamente.

1. Con Edge conectado, escribir `umbralAlarma=30` en atributos compartidos y verificar `30` en Edge. Si no llega conectado, detener este caso.
2. Cortar RPC y esperar la desconexión en NodeForIA. Escribir `35`; comprobar `35` en NodeForIA y que Edge sigue en `30`.
3. Reconectar sin **Sync Edge** antes de que expire la retención; verificar que el mismo dispositivo pasa a `35`.
4. Repetir con revisiones consecutivas (por ejemplo `10 → 20 → 30`) durante el corte y con una entrega tardía de `20`; el resultado final en Edge debe ser `30`, sin volver a `20`.
5. Control negativo: otra clave sin rama `Push to Edge` no debe aparecer automáticamente tras reconectar.

### C4. Revocación, ámbito y aislamiento (RF-4, RNF-3)

- Con un cambio pendiente, rotar la credencial del Edge. La conexión con el secreto anterior debe rechazarse con `BAD_CREDENTIALS`; la credencial nueva debe poder recuperar el pendiente autorizado.
- Desasignar el dispositivo del Edge o mover el Edge a una sección fuera del ámbito y reconectar: el destino anterior no debe recibir el cambio pendiente.
- Intentar entregar o consultar un pendiente que referencia un dispositivo de otro tenant/cliente: debe quedar descartado o invisible; registrar cero lecturas y cero avisos para el ámbito ajeno.
- Comprobar que un Edge nunca inicializado no adquiere por esta corrección el tratamiento de reconexión.

### C5. Caducidad, avisos y sincronización manual (RF-7, RF-8)

Con datos ficticios y en la base aislada del servidor:

1. Crear dos cambios pendientes de un dispositivo (por ejemplo etiqueta y descripción) y un tercer cambio vigente (nombre).
2. Confirmar en `edge_pending_change` que los dos cambios están `PENDING`. Forzar solo las dos filas ficticias a caducar:
   ```sql
   UPDATE edge_pending_change
      SET expires_at = 0
    WHERE entity_id = '<UUID_DISPOSITIVO>'
      AND edge_id = '<UUID_EDGE>'
      AND status = 'PENDING'
      AND type = 'DEVICE';
   ```
   Verificar después que el cambio vigente sigue con plazo futuro.
3. Reconectar el Edge sin **Sync Edge**:
   - Solo llega el cambio vigente (nombre).
   - Etiqueta y descripción caducadas no se aplican.
   - Se crean dos avisos del autor autenticado, con título de caducidad y texto que indica que el cambio no se envió y que puede usarse la sincronización manual del Edge.
4. Reiniciar el servidor, reconectar de nuevo y verificar que los IDs de los dos avisos son exactamente los mismos (no se duplican). El segundo cliente/tenant debe ver cero avisos y no modificar el estado de lectura ajeno.
5. En la bandeja real, comprobar marcado como leído por teclado y `POST /api/edge/sync/{edgeId}` o el botón **Sync Edge**: la sincronización manual debe aplicar nombre y etiqueta/descripción caducados.
6. A 375 px, en tema claro y oscuro: verificar que las tarjetas no desbordan, usan `Inter` con fallback, no muestran botón que ejecute sincronización, tienen contraste AA y que `Tab`/`Shift+Tab`/`Enter` funcionan y `Escape` cierra el popover devolviendo el foco a la campana.

Valores de referencia del ensayo del 18/12: contraste 14,15:1 en claro y 12,97:1 en oscuro; tarjetas dentro de 14–361 px en viewport de 375 px; dos avisos con los mismos IDs tras reinicio; cero para el cliente ajeno.

### C6. Telemetría durante el corte (RF-5)

1. Con RPC cortado, guardar en Edge una muestra ficticia de telemetría (por ejemplo `22.5` con clave y timestamp conocidos).
2. Reconectar y verificar que NodeForIA recibe la muestra.
3. Reenviar la misma muestra con el mismo dispositivo, clave y timestamp; debe quedar un solo registro lógico.

### C7. Actualización y rollback (complemento de aceptación)

- Partir de una instalación desechable `0.6.0-DEV` con datos ficticios y al menos una fila `edge_pending_change`; ejecutar la imagen candidata con `UPGRADE_TB=true` y `FROM_VERSION=0.6.0-DEV`. Debe terminar con `Upgrade finished successfully`, versión de esquema `0.7.2` y fila pendiente conservada.
- Restaurar el backup previo en una copia separada y verificar que recupera el esquema y los datos originales.
- No sustituir el contenedor de producción ni borrar volúmenes reales.

## 4. Evidencia y criterio de cierre

Guardar en el expediente Edge de T10, sin credenciales:

- Commit y digest inmutable del servidor; versión del JAR y etiqueta de versión.
- SHA-256 del DEB Edge usado y versión de Edge.
- Comandos exactos de arranque/restauración, recuento de tests backend y resultado de cada caso C1–C7.
- JSON/registros de auditoría, número de muestras, IDs de avisos antes y después del reinicio, capturas de UI 375 px claro/oscuro y salida de consola/red sin tokens.
- Clasificación separada de cualquier fallo: local Edge, interoperabilidad, revocación, caducidad o rollback. Si falta imagen acreditada, entorno aislado o algún caso obligatorio, dejar T10 abierto y registrar el bloqueo.
