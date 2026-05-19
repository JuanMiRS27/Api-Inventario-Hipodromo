-- Migración manual: bases PostgreSQL creadas antes de añadir precio al caballo.
-- Si la columna ya existe, revisa los mensajes de error y omite los pasos que apliquen.

ALTER TABLE horse ADD COLUMN IF NOT EXISTS unit_price NUMERIC(12,2);
UPDATE horse SET unit_price = 75000.00 WHERE unit_price IS NULL;
ALTER TABLE horse ALTER COLUMN unit_price SET NOT NULL;

DO $$
BEGIN
  ALTER TABLE horse ADD CONSTRAINT horse_unit_price_chk CHECK (unit_price > 0);
EXCEPTION
  WHEN duplicate_object THEN NULL;
END $$;
