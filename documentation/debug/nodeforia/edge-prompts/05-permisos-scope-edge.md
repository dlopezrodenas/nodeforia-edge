# Prompt Permisos Y Scope Edge

> Licencia compartida: este contenido se distribuye bajo Apache-2.0 como trabajo derivado de NodeForIA y extendido por NodeForIA.

```text
Quiero que revises permisos y alcance funcional con impacto en Edge para NodeForIA.

Contexto obligatorio:
- Las reglas de permisos y scope del servidor son la referencia funcional.
- Edge puede no haber heredado todavía esos cambios.
- La primera fase obligatoria es portar a Edge las reglas ya implementadas y validadas en servidor antes de introducir excepciones nuevas.

Debes verificar:
- brecha de permisos servidor vs Edge
- roles involucrados
- customer user vs tenant admin
- scope por secciones
- herencia descendente
- prohibición de acceso ascendente
- visibilidad de datos sincronizados al Edge

Casos mínimos a cubrir:
- usuario en sección padre ve hijos
- usuario en sección hija no ve padre
- usuario en dos hermanas ve unión de ambas ramas
- entidad multisección visible solo si comparte scope con el usuario
- dashboards con `sectionAssignments` correctos por customer
- sincronización Edge no debe exponer entidades fuera de scope

Revisa:
- `CustomerUserPermissions`
- `SectionAssignmentService`
- controllers de users, dashboards, devices, assets y entity views
- servicios Edge que construyen o filtran eventos

Entrega:
1. matriz de permisos
2. brecha de permisos entre servidor y Edge
3. reglas de acceso efectivas
4. lagunas de seguridad
5. cambios backend requeridos
6. pruebas de regresión obligatorias
```
