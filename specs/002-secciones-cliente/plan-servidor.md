# Plan 002 — Secciones jerárquicas de cliente
## Archivos y responsabilidades
- Proyecto del servidor: [NodeForIA Server](https://github.com/dlopezrodenas/platformIoTServer).
- `application/src/main/java/tech/nodeforia/server/controller/` (SectionController) — endpoints `/api/customer/{customerId}/sections` y `/sections/tree`. Cubre: RF-1, RF-2.
- `common/data/src/main/java/tech/nodeforia/server/common/data/` (modelo `Section`, `parentSectionId`) — entidad de datos de sección. Cubre: RF-1, RF-3.
- `dao/` — entidad JPA, DAO y validadores de secciones (integridad de jerarquía, sin ciclos). Cubre: RF-1, RF-3.
- `ui-ngx/src/app/core/http/section.service.ts` — cliente REST: `getCustomerSections` (paginado) y `getCustomerSectionsTree`. Cubre: RF-1, RF-2.
- `ui-ngx/src/app/modules/home/pages/customer/customer-sections-manager.component.ts` — gestor de secciones del customer (ruta `:customerId/sections`). Cubre: RF-1, RF-3.
- `ui-ngx/src/app/modules/home/pages/customer/customer-section-hierarchy.component.ts` — árbol jerárquico con visibilidad por permisos (`resolveVisibleSectionIds`). Cubre: RF-4.
- `ui-ngx/src/app/modules/home/pages/customer/sections-table-config.resolver.ts` — tabla paginada con nombre de padre y acciones de borrado. Cubre: RF-2, RF-3.
- `ui-ngx/src/app/shared/models/` (`buildSectionHierarchyIndex`, `buildSectionSelectOptions`, `collectSectionSelectionConflicts`) — utilidades puras de jerarquía y conflictos. Cubre: RF-5.
- Formularios de entidad (`device`, `asset`, `entity-view`, `user`, `edge` components) — selectores de secciones con detección de conflictos. Cubre: RF-5, RF-6.
## Funciones puras
- `buildSectionHierarchyIndex(sections)` → `{sectionMap, childrenMap}` para navegar el árbol.
- `buildSectionSelectOptions(sections, seleccionadas, etiquetaRaíz)` → opciones planas indentadas para selects.
- `collectSectionSelectionConflicts(idsSeleccionados, sections)` → conjunto de ids en conflicto ancestro/descendiente.
## Decisiones técnicas
- **Árbol completo en una llamada** (`sections/tree`) e índice en cliente. *Alternativa descartada:* carga lazy por nodo; multiplicaba peticiones y complejidad de conflictos.
- **Conflicto ancestro-descendiente validado en UI y backend.** *Alternativa descartada:* solo backend; mala UX al enterarse tras guardar.
- **Secciones como entidad propia del customer, no como atributo.** *Alternativa descartada:* atributos JSON en customer; sin integridad referencial ni permisos.
## Estrategia de tests
- `mvn test -pl dao -Dparallel=packages -DforkCount=4` y tests de controller en `application`. Cubre: RF-1, RF-3, RF-6.
- `cd ui-ngx && yarn test` sobre `section.service.spec.ts`, `section.component.spec.ts`, `customer-sections-manager.component.spec.ts`. Cubre: RF-2, RF-4, RF-5.
- Black-box: `cd msa/black-box-tests && mvn clean install -DblackBoxTests.skip=false` (escenarios de secciones jerárquicas y Edge). Cubre: RF-4, RF-6.
## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| Controller + DAO de secciones | RF-1, RF-2, RF-3 |
| `customer-sections-manager` + `sections-table-config.resolver` | RF-1, RF-2, RF-3 |
| `customer-section-hierarchy` + visibilidad | RF-4 |
| Utilidades de jerarquía y conflictos + formularios | RF-5 |
| Scope Edge y black-box | RF-6 |
