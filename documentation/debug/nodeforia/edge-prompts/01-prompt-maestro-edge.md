# Prompt Maestro Edge

> Licencia compartida: este contenido se distribuye bajo Apache-2.0 como trabajo derivado de NodeForIA y extendido por NodeForIA.

Usa este prompt como plantilla base cuando una tarea tenga impacto potencial en Edge.

```text
Quiero que analices esta tarea con impacto potencial en NodeForIA Edge.

Contexto obligatorio:
- Edge sigue todavía más cerca de ThingsBoard que del servidor NodeForIA actual.
- Antes de diseñar nada nuevo en Edge, debes identificar qué mejoras ya existen en servidor y aún no se han portado.
- La fase 1 obligatoria es igualar Edge con el comportamiento ya implementado en servidor.

Objetivo:
- confirmar si el cambio afecta Cloud, Edge o ambos
- identificar primero la brecha servidor actual vs Edge actual
- identificar contratos, entidades, permisos, UI o sync afectados
- proponer implementación compatible con NodeForIA
- indicar tests mínimos necesarios

Debes revisar como mínimo:
- diferencias funcionales entre servidor actual y Edge actual
- sincronización Cloud <-> Edge
- fetchers / processors / gRPC / proto si aplica
- rebranding visible y nombres expuestos si aplica
- secciones, sectionIds o sectionAssignments si aplica
- permisos y visibilidad por customer user / tenant admin / edge scope
- impacto en frontend y navegación si aplica

Entregables obligatorios:
1. matriz de brecha servidor vs Edge
2. matriz de impacto Cloud vs Edge
3. archivos backend a tocar
4. archivos frontend a tocar
5. cambios de contratos o payloads
6. riesgos de desalineación con Edge
7. tests unitarios, integración y black-box recomendados
8. checklist de validación manual

Si detectas que el cambio altera una regla funcional ya establecida, actualiza también la carpeta `documentation/debug/nodeforia/edge-prompts/`.
```
