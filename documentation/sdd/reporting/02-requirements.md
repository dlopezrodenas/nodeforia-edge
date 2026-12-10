# Requisitos y trazabilidad

Estado: propuesto. MUST significa requisito de aceptación de su fase; no todo MUST pertenece al MVP. Las referencias Sxx corresponden a secciones del encargo original.

| ID | Fuente | Requisito verificable | Prioridad / fase | Diseño |
| --- | --- | --- | --- | --- |
| REQ-01 | S2,24 | Crear como TENANT_ADMIN, TENANT_CONFIGURATOR y CUSTOMER_ADMIN dentro de su scope | MUST / MVP | 14 |
| REQ-02 | S3,4 | Aplicar branding activo a toolbar; ninguna clave cruda ni texto sin i18n | MUST / MVP | 07 |
| REQ-03 | S5,8 | Nuevas plantillas PDF/CSV; CSV con varios dispositivos y keys | MUST / MVP | 08,09 |
| REQ-04 | S6,7,16 | RELATIVE/ABSOLUTE/ALL_DATA, calendario, agregación, intervalos y overrides | MUST / MVP | 04,10 |
| REQ-05 | S9–13 | Documento por bloques, página, headings y texto enriquecido con estilos | MUST / MVP | 04,07,08 |
| REQ-06 | S13.1 | Selector autorizado de variables, telemetry y tres scopes de atributos | MUST / MVP | 04,10,11 |
| REQ-07 | S14 | Tablas timeseries con alias, formatos, columnas y null explícito | MUST / MVP | 04,10 |
| REQ-08 | S14.2 | Fórmulas seguras, whitelist, ciclos, tipos y errores controlados | MUST / Advanced | 04,10 |
| REQ-09 | S14.3 | Fuentes, anchos, bordes, unidades, decimales, zebra, colores de celdas | MUST / Advanced | 04,07 |
| REQ-10 | S15 | Widgets reutilizados con datasource/theme/leyenda y preview | MUST / Advanced | 12 |
| REQ-11 | S16 snapshot | Dashboard autorizado, async readiness, timeout y preview | MUST / Advanced | 12 |
| REQ-12 | S17–19 | Header/footer, variables de página, imágenes recurso y page breaks | MUST / MVP | 04,08 |
| REQ-13 | S20 | Preview niveles 1–4, sin guardar, mismo renderer y cancelación | MUST / MVP + Advanced para widgets/fórmulas | 11 |
| REQ-14 | S21 | Rule Chain llama servicio común con contexto seguro y overrides | MUST / Advanced | 13 |
| REQ-15 | S22,23 | Jobs, progreso, descarga, eliminación, regeneración, retención y cuotas | MUST / MVP | 05,06,15 |
| REQ-16 | S24,25 | API paginada, validada, auditada y autorización en toda operación | MUST / MVP | 06,14 |
| REQ-17 | S26 | Canvas/inspector, reorder, duplicar, borrar, undo/redo | MUST / MVP | 07 |
| REQ-18 | S26 | Drag/drop, copy/paste entre documentos con revalidación | SHOULD / Advanced | 07 |
| REQ-19 | S27 | Migración no destructiva, versión, fallback legacy y rollback | MUST / MVP | 16 |
| REQ-20 | S28,29 | Streaming, pools, límites, métricas y logs sin contenido sensible | MUST / MVP | 15 |
| REQ-21 | S30–45 | SDD, tareas completas, dependencias, waves, pruebas | MUST / esta entrega | 17–19 |
| REQ-22 | S8,10,14.3 | WIDE, papel Custom, reglas visuales condicionales avanzadas | COULD / Future | 04,09 |

## Presets y criterios globales

Periodo: todos los datos, 1 año, 6/3/1 meses, 2/1 semanas, 5/3/1 días, 12/6/1 horas, 30/5 minutos, Custom. La captura añade 1 minuto: incluirlo como SHOULD sin retirar opciones del texto. Mes/año son calendario en timezone explícita; no asumir 30/365 días.

Mapeo de los criterios numerados de S41: 1–4→REQ-01; 5–11→REQ-03/04/13; 12–20→REQ-05/06/07/12; 21→REQ-03/07; 22→REQ-08; 23–26→REQ-06/07/08/13; 27–28→REQ-10/11; 29–30→REQ-13; 31–35→REQ-15/16/17; 36→REQ-14; 37–40→REQ-01/16. Pruebas concretas y propietarios en 17 y 19.

## Reglas innegociables

No confiar en IDs del JSON ni permisos del frontend; no equiparar roles; no ejecutar eval; no cargar millones de muestras en RAM; no acoplar CSV a Chromium; no simular navegación UI desde Rule Chain; no destruir legacy. Preview limitado muestra truncamiento y periodo efectivos; nunca los oculta como resultado completo.
