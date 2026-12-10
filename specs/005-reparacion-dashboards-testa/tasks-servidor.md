# Tasks 005 — Reparación de dashboards TestA

- [x] **T1. Confirmar imagen monolítica activa y volumen montado.** RF-2
 - Hecho cuando: `docker ps` muestra el contenedor monolítico con el volumen de datos correcto.
- [x] **T2. Inventariar dashboards TestA rotos y errores asociados.** RF-1
 - Hecho cuando: existe lista de dashboards afectados con el error de cada uno en el expediente.
- [x] **T3. Restaurar las definiciones de dashboard sin tocar entidades ni telemetría.** RF-1, RF-3
 - Hecho cuando: `GET /api/dashboard/{id}` devuelve definición válida para cada dashboard afectado.
- [x] **T4. Verificar carga y renderizado en la UI.** RF-4
 - Hecho cuando: cada dashboard TestA abre y muestra datos en navegador.
- [x] **T5. Verificar integridad de datos persistentes.** RF-2, RF-3
 - Hecho cuando: conteos de entidades y telemetría antes/después coinciden.
- [x] **T6. Redactar expediente 2026-09-05-reparacion-dashboards-testa.** RF-5
 - Hecho cuando: el expediente queda registrado en `documentation/debug/nodeforia/` con causa, pasos y verificación.
