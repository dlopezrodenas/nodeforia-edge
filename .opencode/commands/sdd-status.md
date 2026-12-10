---
description: SDD · Dónde estamos. Uso - /sdd-status [NNN-nombre] (sin argumento lista todas las specs)
agent: plan
---
Lee MEMORY.md.
Si NO se ha indicado spec ($1 vacío): lista cada carpeta de specs/ con su fase y estado
(una línea por spec) y dime cuál es la activa. Ignora las plantillas (*-template.md).
Si se ha indicado ($1): lee specs/$1/ (spec.md, plan.md y tasks.md, los que existan) y
dime en pocas líneas:
1. En qué fase del flujo SDD está esta spec y su estado.
2. Tareas hechas y pendientes (x de y).
3. El siguiente paso exacto, con el comando /sdd-* que debo ejecutar.
No modifiques ningún archivo.
