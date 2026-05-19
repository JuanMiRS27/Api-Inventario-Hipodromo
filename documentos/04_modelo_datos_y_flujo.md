# Modelo de Entidades y Flujo

## Entidades principales
- `access_user`: usuarios del sistema.
- `horse`: caballos de carreras y aptitudes.
- `product`: productos de la tienda de cuidado.
- `inventory_movement`: entradas/salidas/ajustes de inventario.
- `sale`: cabecera de venta.
- `sale_item`: detalle de productos vendidos.

## Flujo de negocio correcto
1. Crear usuario de acceso.
2. Registrar caballos con usuario creador.
3. Registrar productos con stock inicial.
4. Ajustar inventario cuando se requiera (entrada/salida/ajuste).
5. Registrar venta:
   - Validar usuario vendedor.
   - Validar productos y stock disponible.
   - Calcular subtotales y total.
   - Guardar venta + ítems.
   - Descontar stock y registrar movimientos de salida.
6. Consultar reportes básicos por endpoints de listados.

## Relación de tablas
- `horse.created_by_user_id -> access_user.id`
- `product.created_by_user_id -> access_user.id`
- `inventory_movement.product_id -> product.id`
- `inventory_movement.performed_by_user_id -> access_user.id`
- `sale.created_by_user_id -> access_user.id`
- `sale_item.sale_id -> sale.id`
- `sale_item.product_id -> product.id`
