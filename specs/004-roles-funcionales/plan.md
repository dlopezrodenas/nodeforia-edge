# Plan Edge 004 — Roles funcionales

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `common/data/`, `application/`, `ui-ngx/` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Contrastar los siete roles, capabilities y el claim userRole con las autoridades actuales de Edge. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Validar por API y sesión local un cambio de rol o cliente y su revocación tras sincronizar; un menú oculto no acredita autorización. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
