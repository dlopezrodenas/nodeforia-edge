# Plan 003 — Reparación de microservicios y black-box
## Archivos y responsabilidades
- `msa/vc-executor/` (Dockerfile y empaquetado) — runtime Java presente en la imagen y arranque del servicio. Cubre: RF-1, RF-2.
- `msa/nf-node/` (Dockerfile, assembly/classpath) — classpath correcto sin rutas explotadas. Cubre: RF-1, RF-3.
- `msa/web-ui/`, `msa/js-executor/` (Dockerfiles) — imágenes que construyen y arrancan tras el rebranding. Cubre: RF-1.
- `msa/black-box-tests/` (pom y configuración de tests) — suite black-box con una réplica por servicio. Cubre: RF-4.
- `docker/` (docker-compose del stack usado por black-box) — HAProxy publicado con puertos accesibles para los tests. Cubre: RF-4.
- `docker/` scripts y documentación de compose — compatibilidad WSL (rutas, flags, line endings). Cubre: RF-5.
- `docker/cassandra` / perfiles NoSql — arranque y tests contra Cassandra. Cubre: RF-6.
## Decisiones técnicas
- **Fallar en build, no en arranque**: los problemas de classpath/empaquetado se detectan al construir la imagen. *Alternativa descartada:* healthchecks que reintentan; esconden el defecto real.
- **HAProxy como único punto de entrada público en black-box.** *Alternativa descartada:* exponer cada servicio suelto; no refleja el despliegue real.
- **Una réplica por servicio en black-box.** *Alternativa descartada:* multi-réplica; añade no determinismo sin cubrir objetivos de esta iteración.
- **Scripts de compose únicos y compatibles WSL.** *Alternativa descartada:* variantes por SO; doble mantenimiento.
## Estrategia de tests
- `mvn clean install -DskipTests -Ddockerfile.skip=false` — construye todas las imágenes. Cubre: RF-1, RF-2, RF-3.
- `cd msa/black-box-tests && mvn clean install -DblackBoxTests.skip=false` — escenarios E2E vía HAProxy, incluido perfil Cassandra. Cubre: RF-4, RF-6.
- Arranque manual del stack con `docker compose` en WSL y en Linux nativo comprobando logs de cada servicio. Cubre: RF-5.
## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| Dockerfiles msa (vc-executor, nf-node, web-ui, js-executor) | RF-1, RF-2, RF-3 |
| Compose + HAProxy público | RF-4 |
| Scripts compatibles WSL | RF-5 |
| Perfil Cassandra/NoSql en black-box | RF-6 |
