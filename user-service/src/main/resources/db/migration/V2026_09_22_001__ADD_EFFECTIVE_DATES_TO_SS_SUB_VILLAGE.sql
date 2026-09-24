-- Add explicit validity windows to SS/sub-village assignment history.
ALTER TABLE ss_sub_village
    ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS effective_from TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS effective_to TIMESTAMP WITH TIME ZONE;

UPDATE ss_sub_village
SET deleted_at = updated_at
WHERE is_deleted = true AND deleted_at IS NULL;

UPDATE ss_sub_village
SET effective_from = created_at
WHERE effective_from IS NULL;

UPDATE ss_sub_village
SET effective_to = COALESCE(deleted_at, updated_at)
WHERE effective_to IS NULL AND (is_deleted = true OR is_active = false);

ALTER TABLE ss_sub_village
    ALTER COLUMN effective_from SET NOT NULL;

DROP INDEX IF EXISTS uk_ss_sub_village_unique_active;
CREATE UNIQUE INDEX IF NOT EXISTS uk_ss_sub_village_unique_open
    ON ss_sub_village(sub_village_id)
    WHERE effective_to IS NULL;
