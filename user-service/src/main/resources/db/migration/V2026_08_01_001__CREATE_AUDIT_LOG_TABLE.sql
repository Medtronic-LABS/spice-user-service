-- UHIS-1526: New row-per-entity-change audit table.
-- Additive only. The legacy per-column `audit` table is left untouched and both
-- run in parallel during rollout (see ticket retirement plan).
CREATE TABLE IF NOT EXISTS audit_log (
  id           BIGSERIAL PRIMARY KEY,
  entity       VARCHAR NOT NULL,
  entity_id    BIGINT  NOT NULL,
  action       VARCHAR NOT NULL,                                   -- CREATE / UPDATE / DELETE
  tenant_id    BIGINT,
  changed_by   BIGINT,                                             -- NULL = no user context (distinct from job/system users)
  changeset_id UUID,                                               -- reserved: groups multi-entity changes in one txn (stamping deferred)
  changes      JSONB   NOT NULL DEFAULT '{}'::jsonb,               -- { "field": { "old": <typed>, "new": <typed> } }
  changed_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

-- Primary access path: per-record change history ordered by time.
CREATE INDEX IF NOT EXISTS idx_audit_log_entity_history ON audit_log (entity, entity_id, changed_at);

-- Optional GIN index for field-level querying inside `changes`. Enable only if the
-- read layer (separate ticket) needs to filter by changed field.
-- CREATE INDEX IF NOT EXISTS idx_audit_log_changes_gin ON audit_log USING GIN (changes);
