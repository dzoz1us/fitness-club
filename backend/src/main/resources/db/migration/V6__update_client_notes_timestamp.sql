CREATE OR REPLACE FUNCTION set_client_notes_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_client_notes_updated_at
BEFORE UPDATE ON client_notes
FOR EACH ROW
EXECUTE FUNCTION set_client_notes_updated_at();