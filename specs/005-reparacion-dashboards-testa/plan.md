# Plan Edge 005 — Recuperación de dashboards

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `application/src/main/data/resources/dashboards/`, `dao/`, `ui-ngx/` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Separar la reparación histórica de TestA de una migración de producto; trabajar sobre una copia representativa. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Recuperar widgets y alias conservando IDs, permisos y telemetría y comprobar que la siguiente sincronización no revierte la reparación. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
