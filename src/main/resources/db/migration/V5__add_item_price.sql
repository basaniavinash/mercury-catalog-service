ALTER TABLE mercury.items ADD COLUMN unit_price NUMERIC;

UPDATE mercury.items SET unit_price = 10 WHERE unit_price IS NULL;

ALTER TABLE mercury.items ALTER COLUMN unit_price SET NOT NULL;