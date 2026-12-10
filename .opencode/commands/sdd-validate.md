---
description: SDD · Valida la spec RF por RF (pruebas y navegador)
agent: build
---
Recorre specs/$1/spec.md requisito por requisito. Para cada RF indica qué test
lo cubre y el resultado de la comprobación indicada en el plan.
Para los RF de interfaz, verifica en el navegador las interacciones que no cubran las pruebas.
Si algún RF no está cubierto o falla, dilo claramente. NO arregles nada todavía.
Después comprueba los criterios de finalización de la spec y que se ha respetado
docs/constitution.md.
