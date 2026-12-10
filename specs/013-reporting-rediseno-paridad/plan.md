# Plan Edge 013 — Paridad de reporting

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `application/`, `dao/`, `ui-ngx/` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Usar 007–012 como base; resolver precedencia de ventanas y zonas horarias entre ejecución, plantilla y bloque. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Comparar el mismo informe y ventana en servidor y Edge: preview, PDF, CSV y descarga; documentar diferencias de disponibilidad local. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
