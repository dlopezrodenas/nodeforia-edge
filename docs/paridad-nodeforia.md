# Paridad de especificaciones NodeForIA ↔ Edge

Referencia: `nodeforia` en `0d2340f54`. Las 17 especificaciones están importadas. En Edge están validadas 001 (pareja de T10) y 002 (pareja coordinada de T9). Los IDs RF se conservan dentro de su spec. El ejemplo 000 no es una entrega.

| Spec | Ámbito | Punto de partida Edge |
|---|---|---|
| [001-base-fork-rebranding](../specs/001-base-fork-rebranding/spec.md) | Identidad del fork | pom.xml, application/, ui-ngx/, packaging/ |
| [002-secciones-cliente](../specs/002-secciones-cliente/spec.md) | Secciones de cliente | [RF-1..6 validados](../specs/002-secciones-cliente/tasks.md) con dos Edge y Server coordinado `dbb12c96…` |
| [003-reparacion-msa](../specs/003-reparacion-msa/spec.md) | Microservicios y black-box | msa/, docker-edge/, pom.xml |
| [004-roles-funcionales](../specs/004-roles-funcionales/spec.md) | Roles funcionales | common/data/, application/, ui-ngx/ |
| [005-reparacion-dashboards-testa](../specs/005-reparacion-dashboards-testa/spec.md) | Recuperación de dashboards | application/src/main/data/resources/dashboards/, dao/, ui-ngx/ |
| [006-planificador-ux-i18n](../specs/006-planificador-ux-i18n/spec.md) | Planificador | application/, dao/, ui-ngx/ |
| [007-reporting-mvp](../specs/007-reporting-mvp/spec.md) | Reporting MVP | application/, dao/, ui-ngx/ |
| [008-reporting-sdd-v2](../specs/008-reporting-sdd-v2/spec.md) | Reporting v2 | application/, dao/, rule-engine/, ui-ngx/ |
| [009-reporting-editor-pdf](../specs/009-reporting-editor-pdf/spec.md) | Editor PDF | ui-ngx/, application/ |
| [010-reporting-tablas-datos](../specs/010-reporting-tablas-datos/spec.md) | Tablas de datos | application/, dao/, ui-ngx/ |
| [011-reporting-graficas-etiquetas](../specs/011-reporting-graficas-etiquetas/spec.md) | Gráficas y etiquetas | application/, ui-ngx/ |
| [012-reporting-componente-personalizado](../specs/012-reporting-componente-personalizado/spec.md) | Componente personalizado | application/, ui-ngx/ |
| [013-reporting-rediseno-paridad](../specs/013-reporting-rediseno-paridad/spec.md) | Paridad de reporting | application/, dao/, ui-ngx/ |
| [014-documentacion-edge-arneses](../specs/014-documentacion-edge-arneses/spec.md) | Guías y arneses | docs/, specs/, .opencode/, TEST_FAST.md |
| [015-menu-roles-y-personalizacion](../specs/015-menu-roles-y-personalizacion/spec.md) | Menú y apariencia | ui-ngx/, application/ |
| [016-gateways-clientes](../specs/016-gateways-clientes/spec.md) | Gateways por cliente | application/src/main/data/resources/dashboards/, application/, dao/, ui-ngx/ |
| [017-transport-lorawan](../specs/017-transport-lorawan/spec.md) | Transporte LoRaWAN | common/transport/, common/data/, dao/, application/, ui-ngx/, docker-edge/ |

## Cómo usar los documentos

Cada carpeta contiene la spec, el plan y las tareas de Edge. `plan-servidor.md` y `tasks-servidor.md` son fotografías del servidor; sus rutas, comandos y casillas marcadas no describen este checkout. Las referencias históricas que no se distribuyen aquí se consultan en el checkout del servidor NodeForIA en la revisión indicada.

Orden recomendado: comenzar con el contraste documental 014 y la identidad/arranque (001/003), después alcance y permisos (002/004), y verificar aislamiento 016 antes de habilitar sus entradas en 015. Para reporting, relacionar el planificador 006 con 007–013: el MVP es entrada de migración, no el contrato final. En 017, acordar ownership y sincronización antes de desplegar el transporte.

Referencias: [handoff Edge](../documentation/debug/nodeforia/edge-prompts/EDGE_HANDOFF_ES.md), [guía visual](../documentation/debug/nodeforia/GUIA_ESTETICA_FRONTEND_ES.md) y [diseño de reporting](../documentation/sdd/reporting/00-overview.md). Son documentos del servidor, no instrucciones de despliegue sobre una instalación activa.
