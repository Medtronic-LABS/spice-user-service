-- The mobile app fetches a first-time sync as four independent calls (households, members,
-- pregnancy-info, follow-ups) rather than one combined payload, so a pre-generated file is now
-- held per user *per collection* instead of one file per user.
--
-- Each slice keeps its own generated_at, because each is refreshed (or skipped as unchanged)
-- independently and the app stores a separate watermark per slice.
ALTER TABLE public.pre_sync_file
    ADD COLUMN IF NOT EXISTS collection VARCHAR(64) NOT NULL DEFAULT 'ALL';

-- Uniqueness moves from username to (username, collection). Any row written before this
-- migration described the combined payload and is no longer servable by the per-collection
-- endpoints, so drop those rows rather than leaving them to be mistaken for a slice.
DELETE FROM public.pre_sync_file WHERE collection = 'ALL';

DROP INDEX IF EXISTS idx_pre_sync_file_username_unique;

CREATE UNIQUE INDEX IF NOT EXISTS idx_pre_sync_file_username_collection_unique
    ON public.pre_sync_file (username, collection);
