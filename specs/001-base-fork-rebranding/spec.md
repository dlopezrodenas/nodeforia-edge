# Spec 001 — Base del fork y rebranding

Estado: aprobada

La aprobación y las decisiones de identidad y alcance documental se confirmaron en conversación. La implementación de Edge no está validada. `0d2340f54` se conserva únicamente como procedencia documental; las evidencias del servidor no son resultados de Edge. Para la aceptación de T10, se aprobó sustituir esa revisión por la versión actual del servidor NodeForIA, cuya identidad exacta debe verificarse y fijarse antes de la prueba. Véanse el [plan local](plan.md) y las [tareas locales](tasks.md).

## Contexto y objetivo

Dar a Edge una identidad propia, **NodeForIA**, sin interrumpir instalaciones, sincronización ni el uso de recursos existentes. Distinguir la marca visible y la identidad interna del fork de los nombres técnicos que forman parte de un contrato de compatibilidad. Conservar los IDs RF-1 a RF-5 de la referencia y explicitar la aceptación de Edge en RF-6 y RF-7.

## Usuarios

- Operadores de Edge, usuarios de la interfaz y equipos de mantenimiento y cumplimiento.

## Historias de usuario

- HU-1. Como mantenedor, quiero distinguir los componentes propios de los de upstream para poder integrar sus cambios.
- HU-2. Como operador, quiero personalizar la marca sin recompilar y seguir usando mi instalación existente.
- HU-3. Como responsable de cumplimiento, quiero verificar las cabeceras sin perder las atribuciones originales.
- HU-4. Como usuario, quiero reconocer NodeForIA desde el inicio de sesión.
- HU-5. Como mantenedor de Edge, quiero encontrar la evidencia histórica sin confundir los resultados del servidor con los nuestros.

## Requisitos funcionales

- RF-1: CUANDO se construye la distribución completa, EL SISTEMA compila todos los módulos con la identidad técnica propia aprobada, `tech.nodeforia`.
- RF-2: CUANDO un usuario abre el inicio de sesión o la interfaz autenticada, EL SISTEMA muestra el nombre y la imagen de marca configurados por el operador o, si no hay personalización, la marca NodeForIA.
- RF-3: SI un fuente propio sujeto a control carece de cabecera de licencia, ENTONCES EL SISTEMA rechaza la validación hasta corregirla.
- RF-4: MIENTRAS cambia la identidad interna del fork o se absorben cambios upstream, EL SISTEMA mantiene los límites de los módulos y los contratos existentes de API, sincronización y acceso a datos.
- RF-5: CUANDO se abre, guarda o sincroniza un símbolo SCADA existente, EL SISTEMA conserva su aspecto y sus metadatos técnicos, incluidos los enlaces de namespace que el símbolo utiliza.
- RF-6: CUANDO un operador actualiza una instalación existente, EL SISTEMA arranca con su configuración de arranque previa, conserva identificadores, telemetría y reglas guardadas y sincroniza con la versión actual del servidor NodeForIA fijada para la aceptación de T10, sin perder ni duplicar el efecto de eventos al reconectar o reintentar.
- RF-7: CUANDO se revisa el árbol de trabajo del proyecto tras el cambio de identidad, EL SISTEMA no contiene la denominación retirada en nombres ni en contenido, incluidos los documentos históricos, conserva la evidencia útil y los 142 pares de spec y RF de 001–017, y distingue su procedencia y estado de validación.

## Requisitos no funcionales

- Mantener atribuciones y avisos de licencia de upstream. La corrección automatizada de cabeceras debe ser idempotente y respetar los fuentes generados y de terceros.
- Mantener el aislamiento por tenant, cliente y Edge. La marca pública no expone secretos, datos de otros tenants ni ajustes privados.
- Mantener textos y alternativas accesibles en todos los idiomas ya soportados por Edge.

## Casos límite

- Personalización ausente, incompleta o no disponible: Edge sigue arrancando y los campos sin valor muestran sus valores predeterminados.
- Una regla persistida referencia una clase por su nombre anterior: la actualización no deja la regla ilegible ni inoperativa.
- Edge pierde conectividad o recibe un evento repetido: al reconectar converge sin pérdida ni efecto duplicado; una sesión revocada no recupera acceso.
- Un SVG existente trae su propio enlace de metadatos: no se reescribe para aplicar la marca. Un símbolo nuevo se puede guardar y reabrir en ambos extremos.
- Una evidencia de servidor aparece solo en un anexo: se conserva con su revisión y procedencia, sin trasladar su estado de cierre a Edge ni mantener la denominación retirada.
- Si no se puede acreditar la revisión y la imagen exactas de la versión actual del servidor NodeForIA, o no se dispone de ella en un entorno aislado, T10 queda pendiente. El `HEAD` local no acredita qué versión está desplegada.

## Fuera de alcance

- Cambios de negocio o publicación de apariencias compiladas de la spec 015.
- Renombrar imágenes Docker publicadas o tablas de base de datos existentes, reescribir el historial Git o ejecutar una actualización del servidor como si fuera de Edge.
- Implementar, aprobar o cerrar las otras specs: en esta entrega solo se coordina su consolidación documental.

## Criterios de finalización

- Construcción completa, pruebas de los módulos afectados y pruebas de licencia, marca y SCADA con evidencia de Edge.
- Prueba con una instalación Edge actualizada sobre copia restaurada y datos ficticios, contra una instancia real y aislada de la versión actual del servidor NodeForIA. Antes de probar, fijar la revisión y el identificador inmutable de la imagen del servidor; identificar ambos extremos y registrar resultados de conectividad, permisos y recuperación. La evidencia solo acredita la combinación exacta probada. No intervenir en producción ni desplegar sin autorización.
- Auditoría del árbol de trabajo sin coincidencias de la denominación retirada, con los 142 pares trazables y los enlaces locales válidos.

## Dudas abiertas

- Ninguna sobre las decisiones aprobadas. Cualquier incompatibilidad descubierta requiere aprobación antes de modificar el contrato.
