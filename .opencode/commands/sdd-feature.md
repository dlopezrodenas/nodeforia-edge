---
description: SDD · Cambio pequeño sin spec completa. Uso - /sdd-feature <descripción>
agent: build
---
Cambio pequeño que no requiere el flujo SDD completo: $ARGUMENTS
1. Lee docs/constitution.md, AGENTS.md y MEMORY.md.
2. Describe en máximo 3 líneas QUÉ vas a cambiar y POR QUÉ. Espera mi aprobación
 explícita.
3. Implementa con tests primero (la comprobación del módulo indicada en el plan en rojo, luego código, luego verde).
4. Actualiza MEMORY.md con la decisión tomada.
5. Si al empezar detectas que NO es pequeño (toca más de 2 archivos, añade lógica
 nueva o cambia comportamiento visible), PARA y sugiere usar /sdd-spec.
