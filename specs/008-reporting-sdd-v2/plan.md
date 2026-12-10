# Plan Edge 008 — Reporting v2

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `application/`, `dao/`, `rule-engine/`, `ui-ngx/` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Mapear jobs durables, migración v1→v2, worker PDF aislado y CSV en streaming; decidir ubicación y recursos del worker en Edge. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Validar preview, generación y descarga, reinicio de un job y reintento sin publicar archivos parciales ni repetir la entrega. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
