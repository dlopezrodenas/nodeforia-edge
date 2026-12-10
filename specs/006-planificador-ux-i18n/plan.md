# Plan Edge 006 — Planificador

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `application/`, `dao/`, `ui-ngx/` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Definir dónde se ejecuta cada evento y conservar zona horaria, recurrencia e identidad de ejecución. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Desconectar y reconectar alrededor de un disparo programado; verificar el resultado acordado sin ejecutar dos veces GENERATE_REPORT. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
