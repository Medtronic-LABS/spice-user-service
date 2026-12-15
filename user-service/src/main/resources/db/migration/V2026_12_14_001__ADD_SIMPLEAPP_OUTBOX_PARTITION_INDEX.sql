-- ============================================================================================================
-- UHIS-2857: index for the SimpleApp outbox sync-status search by district
-- ------------------------------------------------------------------------------------------------------------
-- admin-service POST /simpleapp-integration/outbox/sync-status pages through simple_app_integration_outbox with
--   WHERE outbox_id > :after AND partition_id = :partition [AND ...] ORDER BY outbox_id LIMIT :limit
-- partition_id had no index, so a search by district walked the primary key, filtering until the page was full.
-- (partition_id, outbox_id) serves that page directly, in order.
--
-- Rollback:
--   DROP INDEX IF EXISTS simple_app_integration_outbox_partition_idx;
--   DELETE FROM flyway_schema_history WHERE version = '2026.12.14.001';
-- ============================================================================================================
CREATE INDEX IF NOT EXISTS simple_app_integration_outbox_partition_idx
    ON simple_app_integration_outbox (partition_id, outbox_id);
