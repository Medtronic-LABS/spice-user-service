alter table public.offline_sync_log add column response_data JSONB;
alter table public.offline_sync_log add column method_name VARCHAR(255);
alter table public.offline_sync_log drop column user_id;
alter table public.offline_sync_log add column sync_mode VARCHAR(255);