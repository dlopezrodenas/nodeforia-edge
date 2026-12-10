# 12 — Integración de widgets y snapshots de dashboard

Estado: arquitectura propuesta a partir de inspección; adaptadores de Reporting aún no implementados.

## Lo que existe

`ui-ngx/src/app/shared/models/widget.models.ts` contiene `WidgetTypeDescriptor` (HTML, CSS, controllerScript y recursos), `Datasource`, `DataKey`, `WidgetConfig` y `Widget`: preservar settings, unidades, decimales y estilos admitidos. `modules/home/components/widget/widget.component.ts` construye WidgetContext y subscriptions, inicializa servicios de datos y destruye subscriptions al cerrar. No es un componente de impresión autónomo.

`core/api/widget-subscription.ts`, `entity-data-subscription.ts`, componentes dashboard y modelos de timewindow resuelven presentación y suscripciones existentes. `lib/chart/time-series-chart.ts` y `latest-chart.ts` inicializan ECharts con renderer SVG: existe camino vectorial reutilizable. La configuración Reporting actual `timeSeriesChart` es un bloque específico, no equivale a insertar cualquier widget dashboard.

## Reutilización propuesta

| Área | Clasificación | Cambio necesario |
| --- | --- | --- |
| Descriptor/WidgetConfig/DataKey | REUSE/EXTEND | Adaptar subconjunto seguro, IDs/revisión estables y validación de recursos |
| Componentes y estilos de gráficos existentes | REUSE | Mismas unidades, decimales, leyendas, colores y formateadores seguros |
| WidgetContext y subscriptions | EXTEND | Adaptador de datos finitos congelados; no mantener WebSocket realtime durante export |
| DashboardComponent y layouts | REUSE/EXTEND | Modo export determinista, viewport/estado explícitos, render de elementos lazy |
| Host de render con protocolo ready/error | NEW COMPONENT | Render aislado, sin acciones ni navegación y con timeout |
| Resolver de datos Reporting | REUSE común | Los widgets consumen dataset autorizado del mismo pipeline preview/final |

Reutilizar descriptor no autoriza ejecutar controllerScript arbitrario. El catálogo inicial permite widgets internos auditados; scripts personalizados, funciones de usuario y recursos remotos requieren tratamiento explícito posterior. RPC, botones de comando y acciones mutadoras están excluidos del render. Un dashboard con un widget no compatible debe dar diagnóstico; no ejecutarlo para mejorar fidelidad.

## Modelo propuesto y snapshot de configuración

Bloque widget: ID estable, referencia a tipo y revisión, configuración permitida, bindings hacia DataSources canónicos, dimensiones, theme y periodo heredado/propio. Bloque dashboardSnapshot: dashboardId, revisión/configuración congelada de ejecución, estado del dashboard, viewport, escala, background/theme, y override de periodo. La variante «un widget del dashboard» referencia widgetId dentro del dashboard validado. Los nombres de campos definitivos se centralizan en `04-domain-model.md`; estos son requisitos semánticos.

No guardar credenciales ni resultados binarios en ReportDefinition. Template fija intención; cada job congela configuración/materiales y rango efectivo, registra fingerprint y vuelve a autorizar referencias. Si el dashboard cambió o un widget desapareció, informar revisión/diagnóstico en vez de seleccionar otro elemento. Resolver aliases dinámicos bajo el principal de ejecución; no confiar en IDs anidados.

Periodos: report como default; propia ventana del widget/dashboard solo con modo explícito. Traducir realtime a intervalo absoluto al comenzar ejecución; todos los bloques heredados comparten instante de referencia. Overrides Rule Chain se aplican antes de resolver datos usando IDs estables y allowlist; el frontend muestra el resultado efectivo sin alterar la plantilla.

## Opciones de render

| Opción | Fidelidad e integración | CPU/RAM, despliegue y riesgo | Decisión |
| --- | --- | --- | --- |
| Host HTML/JS con Chromium del pipeline PDF | Mayor reutilización de componentes Angular y layout real | Navegador pesado; pool acotado, aislamiento, timeout, red denegada por defecto | PRIMARY para dashboards y widgets auditados |
| SVG o PNG producido por el host anterior | SVG conserva vectores en gráficos compatibles; PNG soporta canvas y contenido mixto | Captura añade coste y PNG depende de resolución; sanitizar SVG y limitar píxeles | SECONDARY/estrategia de incrustación, no motor paralelo |
| Reimplementar gráficos server-side | Adecuado solo a gráficos especializados con contrato simple | Menos UI runtime pero duplica settings/formatters y fidelidad | Rechazado como motor general |

Son estimaciones arquitectónicas, no mediciones. ECharts SVG ya usado reduce trabajo, pero no garantiza export para todos los widgets ni seguridad de SVG arbitrario. Licencias, imagen Docker y mantenimiento del navegador se resuelven conjuntamente con `08-pdf-rendering.md`; evitar un segundo pool exclusivo de preview. Comparar en PoC SVG vs PNG sobre fuentes, leyendas largas, transparencias y gráficos sin datos.

## Protocolo de ejecución y seguridad

```mermaid
sequenceDiagram
    participant E as Report Engine
    participant A as Autorización/DataResolver
    participant H as Host aislado
    participant R as Renderer común
    E->>A: Principal + referencias + periodo congelado
    A-->>E: Datos y configuración autorizados
    E->>H: Render manifest efímero y acotado
    H->>H: Montar layout y widgets auditados
    H->>H: Esperar datos, fuentes, imágenes y gráficos
    H-->>E: ready o error por bloque
    E->>R: DOM/SVG/PNG autorizado
    R-->>E: Artefacto preview o final
```

El host es un recurso interno dedicado: no hacer login como usuario ni transportar JWT de sesión en URL/localStorage. Token efímero de un uso o canal privado por job, limitado a manifest/recursos del job y separado por tenant/principal. El servicio revalida dashboard, todas las entidades resultantes de aliases, keys/attributes y recursos antes de materializar datos. El host no dispone de acceso general a API, red externa, ficheros ni endpoints de metadatos; abortar peticiones no permitidas. Separar contextos/procesos según política de aislamiento y nunca reutilizar cookies/storage entre jobs.

Mismo host y adapters para preview/final. El frontend editor solicita backend; Rule Chain solicita servicio backend y no simula navegación del usuario. El navegador worker es una implementación interna del renderer, no una dependencia de la sesión frontend.

Readiness propuesto: manifest aceptado, todos los widgets esperados montados, todas las consultas resueltas, fuentes/imágenes decodificadas, gráficos señalizan finalización y animación deshabilitada. `networkidle` solo no basta para WebSockets/animaciones/lazy content. Agregar señal propia `renderReady` con lista de errores y contadores. Timeout total y por widget, cancelación cooperativa seguida de terminación del contexto; limpiar temporales siempre. No permitir que un widget fallido bloquee infinitamente el documento. Política inicial: fallo explícito de generación; placeholder solo si definición autoriza tolerancia y output registra advertencia.

## Snapshots y paginación

MVP avanzado de snapshot: estado explícito del dashboard y viewport fijo de escritorio, tamaño máximo/píxeles/numero de widgets limitados. Renderizar también widgets fuera de viewport cuando layout los requiera, con mecanismo export que desactive lazy rendering; no asumir que screenshot fullPage materializa componentes ausentes. Una imagen de dashboard se adapta al área de página preservando proporción. Dashboards altos: dividir por límites de filas/layout en páginas con escala mínima legible; evitar cortes de gráfico. Scroll interno de tabla no equivale a exportar todas las filas: snapshot representa vista visual, tablas completas pertenecen a bloque table.

Tema resuelto explícitamente y persistido en manifiesto del job: theme actual heredado o elegido para documento, fuentes locales y background. Preview y final comparten viewport, escala, revisión, fuentes y datos congelados; si datos limitados cambian preview, mostrar advertencia de muestreo. Cache por autorización, versión de widget/dashboard, data fingerprint, rango, renderer, theme y dimensiones; invalidar al revocar permisos.

## Criterios y validaciones futuras

Abrir editor PDF desde `/reporting`, insertar gráfico temporal de device autorizado con temperature y unidades/decimales, y dashboard con dos gráficos y una tabla. Verificar valores/leyendas contra dashboard sobre el mismo rango absoluto y zona; comparar preview/final sobre dataset fijo. Widget sin datos debe producir estado vacío determinista; widget con error/timeout muestra diagnóstico con blockId. Dashboard de otro customer y alias inyectado deben fallar antes de consultar/renderizar datos.

Tests: contrato de adaptador (mapeo datasources/settings/periodo y teardown), E2E de selector y preview sin guardar, seguridad de IDs/dashboard/assets y scripts/URLs externos, regresión visual SVG/PNG y fuentes, performance de dashboard grande y concurrencia, cancelación al cambiar bloque, renderer caído y limpieza. Medir tiempo de arranque, render p95, RSS máximo y píxeles/output por job; establecer cuotas a partir del PoC, sin declarar capacidad antes de medir. Riesgos principales: scripts de widget, subscriptions ocultas, aliases dinámicos, render lazy, fidelidad de snapshot muy alto y dependencia de código frontend pesado.
