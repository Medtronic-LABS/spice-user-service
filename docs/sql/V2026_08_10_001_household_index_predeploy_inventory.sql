-- Pre-deploy inventory for house_hold / household_member.
-- These tables are mapped by spice-service entities (TableConstants.HOUSEHOLD = "house_hold")
-- but have no CREATE TABLE in tracked Flyway migrations (predate Flyway tracking).
-- Run against the target database before concluding index status; add a follow-up
-- migration only if the indexes below are missing.

-- Existing indexes
SELECT
    c.relname AS table_name,
    i.relname AS index_name,
    pg_get_indexdef(ix.indexrelid) AS index_def
FROM pg_class c
JOIN pg_index ix ON ix.indrelid = c.oid
JOIN pg_class i ON i.oid = ix.indexrelid
JOIN pg_namespace n ON n.oid = c.relnamespace
WHERE n.nspname = 'public'
  AND c.relname IN ('house_hold', 'household_member')
ORDER BY c.relname, i.relname;

-- Column inventory (confirm FK / filter columns exist before creating indexes)
SELECT table_name, column_name, data_type
FROM information_schema.columns
WHERE table_schema = 'public'
  AND table_name IN ('house_hold', 'household_member')
ORDER BY table_name, ordinal_position;

-- Suggested indexes (apply via Flyway only after confirming columns exist and indexes are absent):
-- CREATE INDEX IF NOT EXISTS idx_house_hold_village ON house_hold(village_id);
-- CREATE INDEX IF NOT EXISTS idx_house_hold_tenant ON house_hold(tenant_id);
-- CREATE INDEX IF NOT EXISTS idx_house_hold_active ON house_hold(is_active, is_deleted);
-- CREATE INDEX IF NOT EXISTS idx_household_member_household ON household_member(household_id);
-- CREATE INDEX IF NOT EXISTS idx_household_member_tenant ON household_member(tenant_id);
-- CREATE INDEX IF NOT EXISTS idx_household_member_active ON household_member(is_active, is_deleted);
