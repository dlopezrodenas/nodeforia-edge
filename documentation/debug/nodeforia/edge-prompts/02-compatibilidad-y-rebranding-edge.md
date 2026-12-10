# Prompt Compatibilidad Y Rebranding Edge

> Licencia compartida: este contenido se distribuye bajo Apache-2.0 como trabajo derivado de NodeForIA y extendido por NodeForIA.

```text
Quiero que revises un cambio de NodeForIA con foco en compatibilidad con Edge y rebranding.

Contexto obligatorio:
- Edge todavía conserva partes visibles y técnicas de ThingsBoard.
- Antes de proponer rebranding nuevo en Edge, debes localizar qué rebranding del servidor ya está hecho y aún falta replicar.
- La prioridad inicial es cerrar la brecha de branding y compatibilidad entre servidor y Edge.

Analiza:
- diferencias de branding entre servidor NodeForIA actual y Edge actual
- nombres visibles del producto
- textos, títulos, login, menús, ayudas y documentación
- assets, logos, favicons e iconografía
- nombres contractuales que Edge pueda consumir
- instrucciones de instalación o upgrade de Edge
- diferencias entre branding visible y nombres técnicos internos

Comprueba específicamente:
- `application/src/main/data/json/edge/instructions/`
- `ui-ngx/src/app/modules/home/pages/edge/`
- `common/edge-api/`
- referencias visibles a marca anterior

Entrega:
1. lista de archivos a revisar
2. brecha actual servidor vs Edge en branding
3. cambios obligatorios en Cloud
4. cambios obligatorios en Edge
5. restos de marca antigua
6. riesgos si se rebrandeara solo una parte
7. checklist final de verificación
```
