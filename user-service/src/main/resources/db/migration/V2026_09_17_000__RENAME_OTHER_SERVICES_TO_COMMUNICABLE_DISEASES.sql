-- V2026_09_17_000__RENAME_OTHER_SERVICES_TO_COMMUNICABLE_DISEASES.sql
-- Purpose: Rename the "Other Services" clinical_workflow entry to "Communicable Diseases".
-- Idempotent: Safe to run multiple times without side effects.

WITH actor AS (
    SELECT COALESCE(
        (
            SELECT id
            FROM public."user"
            WHERE lower(username) = lower('superuser@test.com')
              AND is_deleted = false
            ORDER BY id
            LIMIT 1
        ),
        1
    ) AS actor_id
)
UPDATE public.clinical_workflow
SET name = 'Communicable Diseases',
    updated_by = actor.actor_id,
    updated_at = CURRENT_TIMESTAMP
FROM actor
WHERE workflow_name = 'other_services'
  AND name <> 'Communicable Diseases';
