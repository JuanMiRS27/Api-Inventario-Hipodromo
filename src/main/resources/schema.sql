DROP TABLE IF EXISTS sale_item;
DROP TABLE IF EXISTS sale;
DROP TABLE IF EXISTS inventory_movement;
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS horse;
DROP TABLE IF EXISTS access_user;

CREATE TABLE access_user (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(40) NOT NULL CHECK (role IN ('ADMIN', 'OPERADOR', 'USER')),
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
    photo BYTEA,
    photo_content_type VARCHAR(120),
    photo_file_name VARCHAR(180),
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
    photo BYTEA,
    photo_content_type VARCHAR(120),
    photo_file_name VARCHAR(180),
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

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(120) NOT NULL,
    role VARCHAR(40) NOT NULL,
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id BIGINT,
    details VARCHAR(260),
    action_date TIMESTAMPTZ NOT NULL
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

CREATE INDEX idx_horse_user ON horse(created_by_user_id);
CREATE INDEX idx_product_user ON product(created_by_user_id);
CREATE INDEX idx_inventory_product ON inventory_movement(product_id);
CREATE INDEX idx_inventory_user ON inventory_movement(performed_by_user_id);
CREATE INDEX idx_audit_role_date ON audit_log(role, action_date DESC);
CREATE INDEX idx_sale_user ON sale(created_by_user_id);
CREATE INDEX idx_sale_item_sale ON sale_item(sale_id);
