# Plan Edge 012 — Componente personalizado

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `application/`, `ui-ngx/` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Conservar el contrato de CUSTOM_COMPONENT, las fuentes declaradas y los límites de ejecución del renderer. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Verificar que preview y PDF producen la misma salida con datos permitidos y rechazan referencias ajenas y contenido no autorizado. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
