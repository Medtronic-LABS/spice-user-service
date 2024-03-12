ALTER TABLE offline_sync DROP COLUMN token;

ALTER TABLE offline_sync ADD COLUMN reference_id varchar;
