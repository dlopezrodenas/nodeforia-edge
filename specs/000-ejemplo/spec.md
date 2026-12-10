# Spec 000 — Verificar el modelo compartido

Estado: ejemplo de formato; no es una entrega de producto.

Como colaborador que modifica `common/data`, quiero comprobar ese módulo desde la raíz antes de ejecutar suites más amplias.

- RF-1: CUANDO ejecuto `mvn -pl common/data -am test` con el entorno de compilación preparado, Maven incluye el módulo y las dependencias necesarias del reactor.
- RF-2: SI falla un test seleccionado, ENTONCES el comando debe terminar con error.

Fuera de alcance: validar la interfaz, empaquetar el servidor y ejecutar las suites de integración de `application/`.
