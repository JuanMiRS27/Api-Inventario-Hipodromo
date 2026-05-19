# Requisitos Funcionales - Sistema de Inventario Equino

| ID | Nombre del requisito | Descripción | Prioridad | Usuario con acceso |
|---|---|---|---|---|
| RF-01 | Gestión de usuarios | Registrar y consultar usuarios que acceden al sistema con rol y estado activo. | Alta | Admin |
| RF-02 | Registro de caballos | Registrar caballos de carrera con aptitudes: padre, madre, distancia preferida, tipo de pista y color de pelaje. | Alta | Admin, Operador |
| RF-03 | Consulta de caballos | Consultar listado de caballos registrados y sus datos genealógicos/de aptitud. | Alta | Admin, Operador, Analista |
| RF-04 | Gestión de productos de cuidado | Crear y consultar productos de la tienda de cuidado del caballo con precio y stock. | Alta | Admin, Operador tienda |
| RF-05 | Ajustes de inventario | Registrar entradas/salidas/ajustes de stock para productos, con motivo y usuario responsable. | Alta | Admin, Operador tienda |
| RF-06 | Registro de ventas | Crear ventas con múltiples ítems, calcular total y descontar stock automáticamente. | Alta | Admin, Vendedor |
| RF-07 | Trazabilidad de movimientos | Consultar movimientos de inventario generados por ajustes y por ventas. | Media | Admin, Auditor |
| RF-08 | Integridad de datos | Impedir stock negativo, impedir ventas sin ítems y validar existencia de usuario y producto. | Alta | Sistema |
| RF-09 | API documentada | Exponer endpoints REST documentados para frontend y Postman. | Media | Desarrollador, QA |
| RF-10 | Base de datos central | Operar en arquitectura tipo microservicios lógicos (modular) con una sola BD PostgreSQL compartida. | Alta | Sistema |
