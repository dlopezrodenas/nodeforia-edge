# 16 — Compatibilidad, migración y rollback

Diseño pendiente de implementación. `ReportTemplate.configuration` es JSON libre serializado a varchar; formato enum CSV/HTML/PDF; no hay schemaVersion explícito en DTO Java. **configuration.version:2 legacy no identifica ReportDefinition v2**: discriminante nuevo exclusivo `schemaVersion:2`. No inferir formato de bloques por número version antiguo.

## Estrategia aditiva

1. Inventariar plantillas por tenant, formato, type, claves version/schemaVersion, secciones y referencias; guardar exportación, tamaño y checksum. No se ha consultado una base de datos desplegada en este análisis: el volumen y variantes reales son desconocidos.
2. Añadir columnas/tablas de [05](05-data-model.md) con compatibilidad lectora; actualizar schema de instalación y ruta de upgrade `application/src/main/data/upgrade/basic/schema_update.sql`/`SqlDatabaseUpgradeService` según versión de lanzamiento. Las tablas Reporting ya figuran en `dao/src/main/resources/sql/schema-entities.sql`; no asumir que toda instalación histórica las tiene.
3. Activar lector dual: legacy sin schemaVersion conserva comportamiento/identidad; v2 valida esquema estricto. Importaciones futuras con schemaVersion desconocido fallan descriptivamente, sin descartar propiedades silenciosamente.
4. Convertidor dry-run determinista produce nueva revisión y diagnostics, conserva original completo, checksum y provenance. Aplicar por lotes tenant y registrar éxito/fallo reentrante por templateId/revisión/hash. No modificar original si conversión parcial.
5. Habilitar editor v2 para CSV/PDF por tenant bajo feature flag; legacy HTML sigue descargable y exportable. Conversión HTML→PDF requiere revisión visual y confirmación al guardar nueva revisión, no renombrar extensión.
6. Migrar outputs bytea al store en segundo paso: copiar, comprobar tamaño/checksum, actualizar referencia atómicamente; conservar bytes hasta finalizar ventana de rollback. No cargar toda la tabla en memoria.

## Mapeo de secciones

| Legacy | Destino propuesto | Tratamiento |
|---|---|---|
| text | richText de texto plano | escapar contenido; conservar variables reconocidas |
| table con columns/rows | tabla estática | preservar filas/alias/orden; evitar interpretar strings como fórmulas |
| entityTable | tabla de entidades/provider existente | conservar consulta y límites legacy hasta edición explícita |
| latestTelemetryTable | tabla latest/provider | no inventar periodo histórico |
| alarmTable | tabla de alarmas/provider existente | mantener filtros y periodo original |
| Otros tipos/JSON no reconocido | legacy encapsulado solo en revisión original | diagnóstico y edición asistida; bloquear conversión silenciosa |
| HTML generado | output legacy HTML | conservar MIME/extensión y descarga como attachment; no promover a PDF |
| CSV documental legacy | legacyCsv | mantener contrato anterior; CSV LONG nuevo exige selección de fuentes/periodo |

Templates legacy sin propietario/customer quedan tenant-scoped y owner desconocido; no asignar al último editor ni al primer customer. TENANT_ADMIN puede regularizar propiedad de forma auditada; CUSTOMER_ADMIN no obtiene acceso por migración. CreatedBy de GeneratedReport permite atribución histórica pero no basta para inferir customer histórico: resolver con evidencia fiable o conservar acceso administrativo restringido. Mantener usuarios TENANT_CONFIGURATOR y su política actual; no hay migración ni creación de roles.

API generate sin executionMode mantiene respuesta legacy; modo ASYNC y preview son adiciones explícitas. Mantener SUCCESS en GeneratedReportStatus legacy y COMPLETED en JobView. Conservar campos type/fileNamePattern/additionalInfo permitidos en exportación y copiar los no interpretados como metadata, nunca como autorización. Las variables desconocidas se reportan sin sustituir por valores inventados.

## Rollback y gates

Deshabilitar escritura/editor v2 y nuevos jobs; drenar/cancelar ejecuciones con limpieza de parciales. Volver al lector legacy usando revisión original y feature flags; no downgrade destructivo de esquema. Binario antiguo no debe recibir schemaVersion 2 ni nuevos enums JobType.REPORT: rollback binario requiere cortar consumidores nuevos y restaurar conjunto legacy compatible o mantener adaptador lector desplegado. Los reportes v2 permanecen almacenados para recuperación posterior; no declarar rollback completo si se pierden cambios v2.

Gate: pruebas de creación/lectura/export/import/generación legacy; fixture configuration.version:2 sin schemaVersion; CSV con comillas/unicode; HTML con contenido inválido; secciones desconocidas; name collision; referencias borradas; migración interrumpida y repetida; checksums de outputs; restauración de backup; aislamiento customer. Aprobación operativa requiere inventario real, backup restaurado en staging y ventana de retención acordada antes de aplicar migración productiva.
