# Constitución de nodeforia-edge

1. **Simplicidad.** Extender primero el módulo que ya resuelve el problema. Justificar en el plan cualquier servicio o dependencia adicional.
2. **La spec manda.** Cada cambio funcional responde a un requisito de la spec activa. Resolver las dudas que alteren el comportamiento antes de implementar.
3. **Interfaz.** Mantener presentación e interacción en `ui-ngx/`. Usar los mecanismos de traducción existentes para textos visibles. La interfaz puede orientar al usuario; el servidor debe comprobar los permisos.
4. **Backend.** Mantener las reglas de negocio fuera de los controladores y el acceso a datos en la capa de persistencia. Para cambios de sincronización, especificar qué ocurre sin conexión, al reconectar y al recibir un evento repetido.
5. **Pruebas como puerta.** Cada requisito debe tener una comprobación reproducible. Ejecutar las pruebas relevantes del módulo y, si cambia un contrato compartido, verificar también sus consumidores antes de dar el cambio por validado.
6. **Datos de usuario.** Preservar el aislamiento entre tenants y la telemetría existente. Documentar la compatibilidad con datos previos cuando cambie el esquema o el protocolo. Usar datos ficticios en specs y pruebas.
7. **Idioma.** Redactar las specs y decisiones SDD en español. Mantener identificadores y terminología del código en inglés, y los textos de la interfaz en los recursos de idioma correspondientes.

8. **Paridad verificable.** Mantener los identificadores de spec y RF de NodeForIA. La referencia de servidor, su revisión y la evidencia local deben poder distinguirse. Una diferencia necesaria por alcance Edge se documenta y aprueba; no se elimina silenciosamente el requisito.
9. **Compatibilidad y permisos.** Preservar contratos REST, identificadores, datos persistidos y mensajes Edge–nube, o definir una migración compatible y probarla sobre copia restaurada. Acreditar aislamiento por tenant, cliente y Edge con pruebas negativas. Para estados replicados, probar desconexión, reintento, revocación y convergencia antes del cierre.
10. **Entregas.** Desarrollar cada spec en su rama `NNN-nombre`, con cambios verificables por tarea y squash hacia `develop` al cerrar. Publicar o desplegar requiere autorización. El identificador SDD se comparte con el servidor; la versión de artefacto y protocolo sigue el ciclo de Edge. No ejecutar el incremento ni el upgrade de NodeForIA como sustituto del de Edge.
