CREATE SCHEMA IF NOT EXISTS mercury;

CREATE TABLE mercury.items (
  id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  name TEXT NOT NULL,
  sku TEXT UNIQUE NOT NULL,
  description TEXT,
  category TEXT NOT NULL,
  available_qty INT NOT NULL CHECK (available_qty >= 0),
  created_at timestamptz NOT NULL DEFAULT now(),
  modified_at timestamptz NOT NULL DEFAULT now()
);