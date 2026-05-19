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
