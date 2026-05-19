# API Inventario Equino - Roles y Dashboard por Modo

Backend Spring Boot + PostgreSQL + Docker con frontend web reactivo (vanilla JS).

## Modos del sistema
- `USER`: entorno usuario + 2 tiendas (caballos y productos) + carrito + recientes.
- `OPERADOR`: CRUD de productos, edición de caballos, entradas/salidas de inventario, dashboard con log.
- `ADMIN`: todo lo de operador + CRUD de usuarios + eliminación de caballos + subida de foto de caballo.

Sin login no se muestra el sistema: solo pantalla de `login/register`.

## Ejecutar
```bash
docker compose up --build -d
```

Frontend:
- `http://localhost:8080/`

Swagger:
- `http://localhost:8080/swagger-ui/index.html`

## Credenciales demo
- Admin: `admin@inventario.com` / `password`
- Operador: `operador@inventario.com` / `password`
- User: `user@inventario.com` / `password`

## Persistencia real
- PostgreSQL usa volumen Docker `apiinventario_postgres_data`.
- Script inicial solo para primer arranque del volumen: `database/init/01_init.sql`.
- La foto del caballo se guarda en BD (`bytea`), por lo que persiste al reiniciar API/containers.

## Endpoints
Ver resumen completo en [README_ENDPOINTS_RESUMEN.md](/C:/Users/Asus/IdeaProjects/ApiInventario/README_ENDPOINTS_RESUMEN.md).
