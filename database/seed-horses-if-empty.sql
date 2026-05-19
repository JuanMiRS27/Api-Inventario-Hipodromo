-- Ejecutar en PostgreSQL si la tabla horse está vacía pero ya existen usuarios (id admin = 1).
-- Ejemplo con Docker:
--   docker exec -i inventario-postgres psql -U inventario_user -d inventario_db < database/seed-horses-if-empty.sql

DO $$
BEGIN
  IF (SELECT COUNT(*)::int FROM horse) = 0 THEN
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
  END IF;
END $$;
