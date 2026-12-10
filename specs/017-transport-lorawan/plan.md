# Plan Edge 017 — Transporte LoRaWAN

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `common/transport/`, `common/data/`, `dao/`, `application/`, `ui-ngx/`, `docker-edge/` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Definir dueño de la integración con ChirpStack v4, tenant/application por identidad de servicio y continuidad de sesiones y contadores. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Con stack de prueba real verificar uplink, downlink y reasignación tras reconectar, sin doble envío, pérdida de fCnt ni exposición de claves o tramas entre clientes. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
