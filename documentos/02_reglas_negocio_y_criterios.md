# Reglas de Negocio y Criterios de Aceptación

## Reglas de negocio
1. El `email` del usuario de acceso debe ser único.
2. Un caballo solo puede registrarse si el usuario creador existe.
3. La distancia permitida del caballo es: `CORTAS`, `MILLAS`, `MEDIAS`, `LARGAS`.
4. El tipo de pista permitido es: `CESPED`, `TIERRA`.
5. El stock inicial y los ajustes deben manejar cantidades mayores a 0 (salvo que sea valor persistido ya existente).
6. No se permite que el stock final de un producto sea negativo.
7. Una venta debe contener mínimo un ítem.
8. Cada ítem de venta debe tener cantidad mayor a 0.
9. Al registrar una venta, el sistema debe generar movimientos de inventario de tipo `SALIDA`.
10. Toda operación de inventario y venta debe quedar asociada a un usuario responsable.

## Criterios de aceptación por requisito
| Requisito | Criterio de aceptación |
|---|---|
| RF-01 | Dado un usuario válido, cuando se registra, entonces queda almacenado con ID y fecha de creación. |
| RF-02 | Dado un caballo con campos obligatorios y usuario existente, cuando se registra, entonces se almacena correctamente. |
| RF-03 | Dado que existen caballos, cuando se consulta el endpoint, entonces retorna la lista completa. |
| RF-04 | Dado un producto válido, cuando se registra, entonces se almacena con precio y stock. |
| RF-05 | Dado un producto existente, cuando se ajusta inventario, entonces se actualiza stock y se crea movimiento. |
| RF-06 | Dado un stock suficiente, cuando se crea una venta, entonces se descuenta inventario y se calcula total. |
| RF-07 | Dado que existen movimientos, cuando se consulta el endpoint, entonces se retorna su trazabilidad. |
| RF-08 | Dado un intento inválido (stock negativo, usuario inexistente, etc.), cuando se procesa, entonces retorna error de negocio 400. |
| RF-09 | Dado el backend levantado, cuando se accede a Swagger/Postman, entonces los endpoints están listos para pruebas. |
| RF-10 | Dado la arquitectura modular, cuando se ejecuta, entonces todos los módulos persisten en una sola BD PostgreSQL. |
