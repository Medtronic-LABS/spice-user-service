-- UHIS-3818: optimistic lock for Workflow Builder versions and drafts. spice-service's FormDefinition carries
-- @Version on this column, so a save, discard, publish or restore based on a row that someone else changed in the
-- meantime is refused (409) instead of overwriting it, e.g. a stale draft save turning a just-published row back
-- into a draft. Existing rows start at 0.
ALTER TABLE form_definition ADD COLUMN IF NOT EXISTS lock_version BIGINT NOT NULL DEFAULT 0;
