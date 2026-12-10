# Plan Edge 003 — Microservicios y black-box

Estado: propuesta para contraste. [Diseño y trazabilidad originales](plan-servidor.md).

1. Comparar `msa/`, `docker-edge/`, `pom.xml` con los puntos de integración del plan de servidor. Registrar ruta y símbolo reales por RF; distinguir implementado, parcial, ausente y exclusivo del servidor.
2. Mapear los servicios del servidor a los desplegables reales tb-edge, tb-edge-node y web-ui; identificar los que solo residen en nube. Documentar diferencias de contrato y acordarlas antes de implementar.
3. Levantar el compose de Edge en un entorno desechable y verificar acceso, persistencia tras reinicio y enlace con NodeForIA. Registrar versión de ambos extremos, datos de prueba y resultado en [tasks.md](tasks.md).
