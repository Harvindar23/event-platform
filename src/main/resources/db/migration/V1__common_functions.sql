-- Shared trigger function: keeps updated_at correct on every UPDATE,
-- including bulk/native UPDATE statements that bypass JPA lifecycle callbacks
-- (for example the atomic delivery claim query in M4).
-- Tables opt in with:
--   CREATE TRIGGER trg_<table>_updated_at BEFORE UPDATE ON <table>
--   FOR EACH ROW EXECUTE FUNCTION set_updated_at();
CREATE OR REPLACE FUNCTION set_updated_at() RETURNS trigger AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
