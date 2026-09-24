-- Preserve SK-to-village assignments when Hibernate replaces the collection.
ALTER TABLE user_village
    ADD COLUMN IF NOT EXISTS id BIGSERIAL,
    ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS created_by BIGINT,
    ADD COLUMN IF NOT EXISTS updated_by BIGINT,
    ADD COLUMN IF NOT EXISTS effective_from TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS effective_to TIMESTAMP WITH TIME ZONE;

ALTER TABLE user_village
    ADD CONSTRAINT pk_user_village PRIMARY KEY (id);

CREATE INDEX IF NOT EXISTS idx_user_village_active_history
    ON user_village(user_id, village_id, is_active, is_deleted);

CREATE OR REPLACE FUNCTION close_user_village_assignment()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO user_village (
        user_id, village_id, is_active, is_deleted, created_at, updated_at,
        created_by, updated_by, effective_from, effective_to
    ) VALUES (
        OLD.user_id, OLD.village_id, FALSE, TRUE, OLD.created_at, CURRENT_TIMESTAMP,
        OLD.created_by, OLD.updated_by, OLD.effective_from, CURRENT_TIMESTAMP
    );
    RETURN OLD;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_close_user_village_assignment ON user_village;
CREATE TRIGGER trg_close_user_village_assignment
BEFORE DELETE ON user_village
FOR EACH ROW
WHEN (OLD.is_active = TRUE AND OLD.is_deleted = FALSE)
EXECUTE FUNCTION close_user_village_assignment();
