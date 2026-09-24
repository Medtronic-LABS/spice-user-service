-- Tracks the pre-generated first-time-sync payload file held in S3 for each user.
-- One row per user (username is the cache key): generated_at doubles as the delta cursor for the
-- next nightly refresh and as the lastSyncTime served to the client, while the scope snapshot
-- (village_ids_hash / role_name / app_type) forces a full rebuild when a user's scope changes,
-- since no sequence of deltas can repair a baseline built under a different scope.
CREATE TABLE IF NOT EXISTS public.pre_sync_file (
    id SERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    user_id BIGINT,
    s3_key VARCHAR(511),
    generated_at TIMESTAMP WITH TIME ZONE,
    last_full_rebuild_at TIMESTAMP WITH TIME ZONE,
    village_ids_hash VARCHAR(255),
    role_name VARCHAR(255),
    app_type VARCHAR(255),
    status VARCHAR(255),
    error_message VARCHAR,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

-- The serve path looks the row up by username on every first sync, and the nightly job upserts by
-- username; uniqueness also enforces the one-file-per-user invariant the merge logic assumes.
CREATE UNIQUE INDEX IF NOT EXISTS idx_pre_sync_file_username_unique
    ON public.pre_sync_file (username);
