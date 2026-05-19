DROP TABLE IF EXISTS race_result;
DROP TABLE IF EXISTS race_registration;
DROP TABLE IF EXISTS race;
DROP TABLE IF EXISTS horse_ownership;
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

CREATE TABLE horse_ownership (
    id BIGSERIAL PRIMARY KEY,
    horse_id BIGINT NOT NULL UNIQUE REFERENCES horse(id) ON DELETE CASCADE,
    owner_user_id BIGINT NOT NULL REFERENCES access_user(id),
    acquired_from_user_id BIGINT REFERENCES access_user(id),
    acquired_type VARCHAR(20) NOT NULL CHECK (acquired_type IN ('CREACION', 'COMPRA')),
    acquired_price NUMERIC(12,2),
    acquired_at TIMESTAMPTZ NOT NULL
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

CREATE TABLE race (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(140) NOT NULL,
    description VARCHAR(500) NOT NULL,
    distance_type VARCHAR(20) NOT NULL CHECK (distance_type IN ('CORTAS', 'MILLAS', 'MEDIAS', 'LARGAS')),
    track_type VARCHAR(20) NOT NULL CHECK (track_type IN ('CESPED', 'TIERRA')),
    max_participants INTEGER NOT NULL CHECK (max_participants BETWEEN 2 AND 40),
    status VARCHAR(20) NOT NULL CHECK (status IN ('OPEN', 'CLOSED', 'FINISHED')),
    prize_first NUMERIC(12,2) NOT NULL CHECK (prize_first >= 0),
    prize_second NUMERIC(12,2) NOT NULL CHECK (prize_second >= 0),
    prize_third NUMERIC(12,2) NOT NULL CHECK (prize_third >= 0),
    visible_in_marketplace BOOLEAN NOT NULL DEFAULT TRUE,
    created_by_user_id BIGINT NOT NULL REFERENCES access_user(id),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE race_registration (
    id BIGSERIAL PRIMARY KEY,
    race_id BIGINT NOT NULL REFERENCES race(id) ON DELETE CASCADE,
    horse_id BIGINT NOT NULL REFERENCES horse(id),
    owner_user_id BIGINT NOT NULL REFERENCES access_user(id),
    registered_at TIMESTAMPTZ NOT NULL,
    UNIQUE (race_id, horse_id)
);

CREATE TABLE race_result (
    id BIGSERIAL PRIMARY KEY,
    race_id BIGINT NOT NULL UNIQUE REFERENCES race(id) ON DELETE CASCADE,
    first_horse_id BIGINT NOT NULL REFERENCES horse(id),
    second_horse_id BIGINT REFERENCES horse(id),
    third_horse_id BIGINT REFERENCES horse(id),
    awarded_first NUMERIC(12,2) NOT NULL CHECK (awarded_first >= 0),
    awarded_second NUMERIC(12,2) NOT NULL CHECK (awarded_second >= 0),
    awarded_third NUMERIC(12,2) NOT NULL CHECK (awarded_third >= 0),
    recorded_by_user_id BIGINT NOT NULL REFERENCES access_user(id),
    recorded_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_horse_user ON horse(created_by_user_id);
CREATE INDEX idx_horse_ownership_owner ON horse_ownership(owner_user_id);
CREATE INDEX idx_product_user ON product(created_by_user_id);
CREATE INDEX idx_inventory_product ON inventory_movement(product_id);
CREATE INDEX idx_inventory_user ON inventory_movement(performed_by_user_id);
CREATE INDEX idx_audit_role_date ON audit_log(role, action_date DESC);
CREATE INDEX idx_sale_user ON sale(created_by_user_id);
CREATE INDEX idx_sale_item_sale ON sale_item(sale_id);
CREATE INDEX idx_race_status ON race(status);
CREATE INDEX idx_race_registration_race ON race_registration(race_id);
CREATE INDEX idx_race_registration_owner ON race_registration(owner_user_id);

INSERT INTO access_user (username, email, password_hash, role, active, created_at)
VALUES
    ('admin', 'admin@inventario.com', '$2a$10$oLt6ZNTjD60/ggEhMQCI0O.Ou9M9Z1uObYGMhhJeQGVE/lii8D03G', 'ADMIN', true, now()),
    ('operador', 'operador@inventario.com', '$2a$10$oLt6ZNTjD60/ggEhMQCI0O.Ou9M9Z1uObYGMhhJeQGVE/lii8D03G', 'OPERADOR', true, now()),
    ('usuario', 'user@inventario.com', '$2a$10$oLt6ZNTjD60/ggEhMQCI0O.Ou9M9Z1uObYGMhhJeQGVE/lii8D03G', 'USER', true, now());

INSERT INTO horse (name, father, mother, preferred_distance, preferred_track, coat_color, birth_date, unit_price, created_by_user_id, created_at)
VALUES
    ('Rayo del Sur', 'Galileo', 'Dancing Rain', 'MEDIAS', 'CESPED', 'Bayo', '2019-04-12', 145000.00, 1, now()),
    ('Brisa Nocturna', 'Frankel', 'Sea the Stars', 'LARGAS', 'TIERRA', 'Negro', '2018-02-28', 98500.00, 1, now()),
    ('Cobre Real', 'Dubawi', 'Zenyatta', 'CORTAS', 'CESPED', 'Alazán', '2020-01-15', 52000.00, 1, now()),
    ('Estrella Fugaz', 'Sea the Stars', 'Enable', 'MILLAS', 'CESPED', 'Gris rodado', '2017-11-03', 118250.00, 1, now()),
    ('Trueno Verde', 'Frankel', 'Treve', 'MEDIAS', 'TIERRA', 'Castaño', '2019-07-22', 87200.00, 1, now()),
    ('Luna de Miel', 'Galileo', 'Rachel Alexandra', 'LARGAS', 'CESPED', 'Palomino', '2018-09-09', 132500.00, 1, now()),
    ('Viento Zul', 'Dubawi', 'Winx', 'CORTAS', 'TIERRA', 'Tordillo', '2021-03-18', 61500.00, 1, now()),
    ('Oro Fino', 'Frankel', 'Zarkava', 'MILLAS', 'CESPED', 'Bayo oscuro', '2016-05-30', 154000.00, 1, now()),
    ('Nieve Roja', 'Sea the Stars', 'Goldikova', 'MEDIAS', 'CESPED', 'Roano', '2019-12-01', 72800.00, 1, now()),
    ('Relámpago IV', 'Galileo', 'Black Caviar', 'CORTAS', 'CESPED', 'Negro azabache', '2020-08-14', 99250.00, 1, now()),
    ('Ceniza Dorada', 'Dubawi', 'Makybe Diva', 'LARGAS', 'TIERRA', 'Alazán claro', '2017-06-25', 80500.00, 1, now()),
    ('Tempestad', 'Frankel', 'Monomoy Girl', 'MILLAS', 'TIERRA', 'Castaño', '2018-10-11', 67800.00, 1, now()),
    ('Sol de Invierno', 'Sea the Stars', 'Beholder', 'MEDIAS', 'CESPED', 'Bayo', '2019-01-07', 112400.00, 1, now()),
    ('Garra del Este', 'Galileo', 'Songbird', 'CORTAS', 'TIERRA', 'Tordillo', '2021-05-19', 58900.00, 1, now()),
    ('Reina del Hipódromo', 'Dubawi', 'Enable', 'LARGAS', 'CESPED', 'Negro', '2015-04-04', 178500.00, 1, now()),
    ('Cometa Azul', 'Frankel', 'Zenyatta', 'MILLAS', 'CESPED', 'Gris', '2018-08-28', 71200.00, 1, now()),
    ('Furia Blanca', 'Sea the Stars', 'Rachel Alexandra', 'MEDIAS', 'TIERRA', 'Blanco', '2020-02-14', 94300.00, 1, now()),
    ('Sombra Veloz', 'Galileo', 'Black Caviar', 'CORTAS', 'CESPED', 'Alazán', '2019-09-30', 103600.00, 1, now()),
    ('Eco Salvaje', 'Dubawi', 'Winx', 'LARGAS', 'TIERRA', 'Bayo', '2017-12-12', 76500.00, 1, now()),
    ('Diamante Negro', 'Frankel', 'Treve', 'MILLAS', 'CESPED', 'Negro', '2018-03-03', 125800.00, 1, now());

INSERT INTO horse_ownership (horse_id, owner_user_id, acquired_from_user_id, acquired_type, acquired_price, acquired_at)
SELECT id, created_by_user_id, NULL, 'CREACION', unit_price, created_at
FROM horse;

INSERT INTO product (name, category, description, unit_price, stock, active, created_by_user_id, created_at)
VALUES
    ('Shampoo Equino Pro', 'Higiene', 'Shampoo hipoalergénico para pelaje sensible y brillo natural.', 35.50, 50, true, 1, now()),
    ('Suplemento Articular Glucosamina', 'Suplemento', 'Apoyo de articulaciones y cartílago para caballos en competición.', 120.00, 25, true, 1, now()),
    ('Concentrado Performance 20kg', 'Alimentación', 'Piensos balanceados alto energético para trabajo intenso.', 89.90, 40, true, 1, now()),
    ('Pasto Premium Envasado 15kg', 'Alimentación', 'Heno de festuca de primera calidad, bajo polvo.', 42.00, 60, true, 1, now()),
    ('Electrolytes Plus 2kg', 'Suplemento', 'Recuperación de sales tras ejercicio y días calurosos.', 55.75, 30, true, 1, now()),
    ('Aceite de linaza 5L', 'Suplemento', 'Omega 3 natural para piel y pelaje brillante.', 48.20, 35, true, 1, now()),
    ('Vendas de descanso (par)', 'Equipamiento', 'Tejido transpirable para estabulación y viaje.', 28.00, 80, true, 1, now()),
    ('Manta polar invierno 180g', 'Equipamiento', 'Aislamiento térmico sin rozaduras, tallas M–XL.', 135.00, 22, true, 1, now()),
    ('Brida cuero inglés', 'Equipamiento', 'Cuero curtido vegetal, riendas incluidas.', 210.00, 15, true, 1, now()),
    ('Protector tendón delantero', 'Equipamiento', 'Neopreno ventilado, cierre por velcro.', 45.90, 45, true, 1, now()),
    ('Desinfectante heridas 500ml', 'Veterinaria', 'Solución yodada suave para primeros auxilios.', 18.50, 100, true, 1, now()),
    ('Termómetro digital equino', 'Veterinaria', 'Lectura rápida con funda rígida.', 32.00, 40, true, 1, now()),
    ('Kit primeros auxilios equino', 'Veterinaria', 'Maleta con gasas, vendas y tijeras.', 75.00, 18, true, 1, now()),
    ('Herraduras aluminio (juego)', 'Herrajes', 'Ligeras para competición, varias medidas.', 95.00, 28, true, 1, now()),
    ('Clavos herrador caja 250 u', 'Herrajes', 'Acero templado estándar E.', 38.00, 50, true, 1, now()),
    ('Casco jinete homologado CE', 'Entrenamiento', 'Absorción de impactos, ventilación superior.', 85.00, 30, true, 1, now()),
    ('Guantes de silla piel', 'Entrenamiento', 'Agarre antideslizante, tallas S–L.', 42.00, 35, true, 1, now()),
    ('Cepillo curry suave', 'Higiene', 'Goma flexible para eliminar polvo sin irritar.', 12.90, 120, true, 1, now()),
    ('Acondicionador crin y cola', 'Higiene', 'Desenreda y fortalece sin residuos grasos.', 24.50, 55, true, 1, now()),
    ('Red de heno lenta', 'Alimentación', 'Reduce ansiedad y prolonga la ingestión.', 19.90, 70, true, 1, now()),
    ('Vitaminas B12 inyectable', 'Veterinaria', 'Uso bajo prescripción veterinaria, caja 10 ampollas.', 65.00, 12, true, 1, now()),
    ('Rodillos de vibración terapia', 'Entrenamiento', 'Recuperación muscular post-entreno.', 189.00, 8, true, 1, now()),
    ('Botiquín equino viaje compacto', 'Veterinaria', 'Ideal para transporte y competiciones.', 55.00, 25, true, 1, now()),
    ('Bálsamo cascos y coronas', 'Higiene', 'Hidrata pezuñas y combate grietas.', 22.00, 65, true, 1, now());

INSERT INTO inventory_movement (product_id, movement_type, quantity, reason, performed_by_user_id, movement_date)
SELECT id, 'ENTRADA', stock, 'Carga inicial demo', 1, now()
FROM product;
