# Plan Edge 002 — Secciones de cliente

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `common/data/`, `dao/`, `application/`, `common/edge-api/`, `ui-ngx/` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Contrastar árbol, multisección y asignaciones por cliente con el modelo y los eventos locales. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Con dos clientes y dos Edge, comprobar altas, cambios de padre y bajas durante desconexión; tras reconectar, el árbol converge sin fugas ni duplicados. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
