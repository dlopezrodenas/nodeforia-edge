# Plan 005 — Reparación de dashboards TestA

## Archivos y responsabilidades
- `documentation/debug/nodeforia/expedientes/2026-09-05-reparacion-dashboards-testa.md` — expediente de la intervención. Cubre: RF-5.
- Definiciones de dashboard afectadas (tabla `dashboard` del monolito) — restauración vía API/BD. Cubre: RF-1, RF-4.
- `docker/` (stack monolítico activo) — confirmar contenedor y volumen en uso. Cubre: RF-2, RF-3.

## Funciones puras
- N/A (operación sobre datos; no hay lógica de código nueva).

## Algoritmo (pseudocódigo)
1. Confirmar imagen monolítica activa y volumen de datos montado.
2. Inventariar dashboards TestA rotos y sus errores.
3. Restaurar definiciones válidas (configuración de widgets/alias) sin tocar entidades.
4. Verificar carga y renderizado en UI.
5. Verificar conteos de entidades/telemetría antes-después.
6. Registrar expediente con causa, pasos y resultado.

## Interfaz
- UI web: dashboards TestA cargan y muestran datos.
- API REST: `GET /api/dashboard/{id}` devuelve definición válida.

## Decisiones técnicas
- **Reparar en caliente sobre el volumen existente**: evita pérdida de datos y reinicialización. *Alternativa descartada:* recrear el stack desde cero — inaceptable por pérdida de datos de QA.
- **Restauración puntual de definiciones**: limita el blast radius. *Alternativa descartada:* restauración completa de backup — reintroduciría datos obsoletos.

## Estrategia de tests
- Verificación manual: apertura de cada dashboard TestA reparado y comprobación de datos.
- Verificación de integridad: conteos SQL antes/después sobre entidades y telemetría.

## Cobertura de RF
| Parte del plan | RF que cubre |
|---|---|
| Restauración de definiciones | RF-1, RF-4 |
| Reutilización de volumen activo | RF-2, RF-3 |
| Expediente de la intervención | RF-5 |
