-- Script completo PostgreSQL del proyecto
DROP TABLE IF EXISTS sale_item;
DROP TABLE IF EXISTS sale;
DROP TABLE IF EXISTS inventory_movement;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS horse;
DROP TABLE IF EXISTS access_user;

CREATE TABLE access_user (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    role VARCHAR(40) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE horse (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    father VARCHAR(100) NOT NULL,
    mother VARCHAR(100) NOT NULL,
    preferred_distance VARCHAR(20) NOT NULL CHECK (preferred_distance IN ('CORTAS', 'MILLAS', 'MEDIAS', 'LARGAS')),
    preferred_track VARCHAR(20) NOT NULL CHECK (preferred_track IN ('CESPED', 'TIERRA')),
    coat_color VARCHAR(60) NOT NULL,
    birth_date DATE,
    unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price > 0),
    created_by_user_id BIGINT NOT NULL REFERENCES access_user(id),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE product (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description VARCHAR(300),
    unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price > 0),
    stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by_user_id BIGINT NOT NULL REFERENCES access_user(id),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE inventory_movement (
    id BIGSERIAL PRIMARY KEY,
    product_id BIGINT NOT NULL REFERENCES product(id),
    movement_type VARCHAR(20) NOT NULL CHECK (movement_type IN ('ENTRADA', 'SALIDA', 'AJUSTE')),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    reason VARCHAR(240),
    performed_by_user_id BIGINT NOT NULL REFERENCES access_user(id),
    movement_date TIMESTAMPTZ NOT NULL
);

CREATE TABLE sale (
    id BIGSERIAL PRIMARY KEY,
    customer_name VARCHAR(120) NOT NULL,
    total NUMERIC(12,2) NOT NULL CHECK (total >= 0),
    created_by_user_id BIGINT NOT NULL REFERENCES access_user(id),
    sale_date TIMESTAMPTZ NOT NULL
);

CREATE TABLE sale_item (
    id BIGSERIAL PRIMARY KEY,
    sale_id BIGINT NOT NULL REFERENCES sale(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES product(id),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price > 0),
    subtotal NUMERIC(12,2) NOT NULL CHECK (subtotal >= 0)
);

INSERT INTO access_user (username, email, role, active, created_at)
VALUES
    ('admin', 'admin@inventario.com', 'ADMIN', true, now()),
    ('vendedor1', 'vendedor1@inventario.com', 'SELLER', true, now());

INSERT INTO product (name, category, description, unit_price, stock, active, created_by_user_id, created_at)
VALUES
    ('Shampoo Equino Pro', 'Higiene', 'Shampoo para pelaje sensible', 35.50, 50, true, 1, now()),
    ('Suplemento Articular', 'Suplemento', 'Apoyo de articulaciones para caballos de carrera', 120.00, 25, true, 1, now());
