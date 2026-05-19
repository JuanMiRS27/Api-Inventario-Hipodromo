# Resumen de Endpoints (Roles)

## Auth (público)
- `POST /api/v1/auth/register` (crea cuenta USER)
- `POST /api/v1/auth/login`
- `GET /api/v1/auth/me` (token requerido)

## Usuarios (ADMIN)
- `GET /api/v1/users`
- `POST /api/v1/users`
- `PUT /api/v1/users/{id}`
- `DELETE /api/v1/users/{id}`

## Caballos
- `GET /api/v1/horses` (`USER|OPERADOR|ADMIN`)
- `POST /api/v1/horses` (`OPERADOR|ADMIN`)
- `PUT /api/v1/horses/{id}` (`OPERADOR|ADMIN`)
- `DELETE /api/v1/horses/{id}` (`ADMIN`)
- `POST /api/v1/horses/{id}/photo` (`ADMIN`)
- `GET /api/v1/horses/{id}/photo` (`USER|OPERADOR|ADMIN`)

## Productos e inventario
- `GET /api/v1/products` (`USER|OPERADOR|ADMIN`)
- `POST /api/v1/products` (`OPERADOR|ADMIN`)
- `PUT /api/v1/products/{id}` (`OPERADOR|ADMIN`)
- `DELETE /api/v1/products/{id}` (`OPERADOR|ADMIN`)
- `POST /api/v1/products/{id}/stock-adjustments` (`OPERADOR|ADMIN`)
- `GET /api/v1/products/stock-adjustments` (`OPERADOR|ADMIN`)

## Ventas
- `POST /api/v1/sales` (`USER|OPERADOR|ADMIN`)
- `GET /api/v1/sales` (`OPERADOR|ADMIN`)

## Bitácora
- `GET /api/v1/audit-logs` (`OPERADOR|ADMIN`)
