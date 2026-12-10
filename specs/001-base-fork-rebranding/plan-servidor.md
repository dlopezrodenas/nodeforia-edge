# Plan 001 — Base del fork y rebranding
## Archivos y responsabilidades
- `pom.xml` (raíz) — reactor Maven con groupId `tech.nodeforia`, módulos y versión `0.4.x-DEV`. Cubre: RF-1, RF-4.
- `application/src/main/resources/nodeforia.yml` — configuración principal incluida la sección `ui.branding.*`. Cubre: RF-2.
- `license-header-template-nodeforia.txt` — plantilla de cabecera Apache-2.0 propia usada por el plugin license. Cubre: RF-3.
- `common/data/src/main/java/org/nodeforia/server/common/data/**` y resto de módulos — fuentes renombrados de `org.thingsboard` a `tech.nodeforia`. Cubre: RF-1, RF-4.
- `ui-ngx/src/**` (assets, locales `es_ES`/`en_US`, título, login) — branding visible NodeForIA. Cubre: RF-2.
- `ui-ngx/src/app/modules/home/components/widget/lib/scada/scada-symbol.models.ts` — conserva `xmlns:nf="https://nodeforia.io/svg"` como referencia técnica interna. Cubre: RF-5.
## Decisiones técnicas
- **Renombrado de paquetes 1:1**: `org.thingsboard.*` → `tech.nodeforia.*` conservando estructura de subpaquetes. *Alternativa descartada:* reorganizar módulos; rompería merges con upstream.
- **Branding por configuración (`ui.branding.*`)**: permite personalización por despliegue sin rebuild. *Alternativa descartada:* branding hardcodeado en la UI; exigiría recompilar para cada cliente.
- **Plugin maven-license con plantilla propia**: validación y formato automático (`mvn license:format`). *Alternativa descartada:* cabeceras manuales; inmantenible en un monorepo de este tamaño.
## Estrategia de tests
- `mvn clean install -DskipTests` — verifica que el renombrado compila en todos los módulos. Cubre: RF-1, RF-4.
- `mvn license:format` + fase de validación — cabeceras correctas. Cubre: RF-3.
- `cd ui-ngx && yarn build:prod` y arranque manual comprobando login/home con marca NodeForIA y `ui.branding.*`. Cubre: RF-2.
- Tests rápidos de regresión: `mvn test -pl='!application,!dao,!ui-ngx,!msa/js-executor,!msa/web-ui' -T4`. Cubre: RF-4.
## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| `pom.xml` + renombrado de módulos | RF-1, RF-4 |
| `nodeforia.yml` (`ui.branding.*`) + assets/locales UI | RF-2 |
| `license-header-template-nodeforia.txt` + plugin license | RF-3 |
| Conservación de namespace SCADA `xmlns:nf` | RF-5 |
