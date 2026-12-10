# Plan Edge 016 — Gateways por cliente

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `application/src/main/data/resources/dashboards/`, `application/`, `dao/`, `ui-ngx/` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Separar propiedad, capacidades de gestión y asignación exclusiva del tenant; incluir RPC y descarga de extensiones. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Dos clientes intentan leer y operar el mismo gateway antes y después de reasignarlo: comprobar UI, API y RPC tras sincronizar. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
