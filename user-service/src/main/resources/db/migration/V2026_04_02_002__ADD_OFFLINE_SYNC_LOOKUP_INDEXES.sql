-- Add indexes to optimize offline_sync lookups used by
-- /offline-sync/get-hh-data-by-referenceIds.

CREATE INDEX IF NOT EXISTS idx_offline_sync_type_reference_deleted
    ON public.offline_sync (type, reference_id, is_deleted);

CREATE INDEX IF NOT EXISTS idx_offline_sync_request_data_household_ref
    ON public.offline_sync ((request_data ->> 'householdReferenceId'));
