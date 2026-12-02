-- Retrofit sk_po for PO-centric, effective-dated SK <-> PO mapping.
--
-- PREREQUISITE -- READ BEFORE RUNNING AGAINST ANY ENVIRONMENT:
--   sk_po is published to a lakehouse subscriber that publishes UPDATE/DELETE (the reason
--   V2026_08_06_001__SET_SK_PO_REPLICA_IDENTITY.sql exists). The subscriber's sk_po table must
--   ALREADY carry the ten columns added below and be re-keyed to the new `id` primary key before
--   this migration runs. Postgres logical replication requires every published column to exist on
--   the subscriber; running this first stalls the subscription.
--
-- Column set and types follow user_village (V2026_09_22_000), which was retrofitted the same way,
-- and ss_sub_village (V2026_02_10_002 / V2026_09_22_001) for the effective-dating convention.

-- 1. Surrogate key + audit, state and effective-date columns.
ALTER TABLE public.sk_po
    ADD COLUMN IF NOT EXISTS id             BIGSERIAL,
    ADD COLUMN IF NOT EXISTS created_by     BIGINT,
    ADD COLUMN IF NOT EXISTS updated_by     BIGINT,
    ADD COLUMN IF NOT EXISTS created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS updated_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS is_active      BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS is_deleted     BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS effective_from TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS effective_to   TIMESTAMP WITH TIME ZONE,
    ADD COLUMN IF NOT EXISTS deleted_at     TIMESTAMP WITH TIME ZONE;

-- 2. Primary key on the surrogate column.
--    Guarded so a re-run on a partially migrated database does not fail (ADD CONSTRAINT has no
--    IF NOT EXISTS form).
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'pk_sk_po' AND conrelid = 'public.sk_po'::regclass
    ) THEN
        ALTER TABLE public.sk_po ADD CONSTRAINT pk_sk_po PRIMARY KEY (id);
    END IF;
END $$;

-- 3. Move the replica identity onto the new PK BEFORE sk_po_unique or sk_id are touched.
--    DEFAULT = the primary key. The table stays usable for UPDATE/DELETE under the lakehouse
--    publication, which is the failure mode V2026_08_06_001 was written to avoid. It cannot be set
--    to NOTHING: the publication publishes UPDATE/DELETE.
ALTER TABLE public.sk_po REPLICA IDENTITY DEFAULT;

-- 4. Resolve any SK held by more than one PO before the one-open-mapping-per-SK index is created.
--    sk_po_unique prevents duplicate (sk_id, po_id) PAIRS, not an SK mapped to two different POs.
--    The seeded rows in V2026_07_06_001 contain no such case, but rows written through the SK form
--    since then could. There is no reliable "latest" to keep automatically (the pre-migration table
--    has no timestamps), so this aborts rather than guessing; resolve with the programme team and
--    close the losing rows explicitly, then re-run.
DO $$
DECLARE
    duplicate_sk_ids TEXT;
BEGIN
    SELECT string_agg(sk_id::TEXT, ', ' ORDER BY sk_id) INTO duplicate_sk_ids
    FROM (
        SELECT sk_id FROM public.sk_po
         WHERE sk_id IS NOT NULL
         GROUP BY sk_id
        HAVING COUNT(DISTINCT po_id) > 1
    ) AS duplicates;

    IF duplicate_sk_ids IS NOT NULL THEN
        RAISE EXCEPTION
            'sk_po: these sk_id values are mapped to more than one po_id and must be resolved '
            'before uk_sk_po_unique_open_sk can be created: %', duplicate_sk_ids;
    END IF;
END $$;

-- 5. Drop the pair-unique constraint. With soft delete it would reject re-mapping an SK to a PO it
--    was previously mapped to, and it does not constrain marker rows anyway (NULLs are distinct in
--    a multi-column unique constraint).
ALTER TABLE public.sk_po
    DROP CONSTRAINT IF EXISTS sk_po_unique;

-- 6. Only now can sk_id become nullable: a replica-identity index column must be NOT NULL, so this
--    had to wait for steps 3 and 5. NULL sk_id = a "marker" row recording a PO with no SKs, which
--    is what keeps SK-less POs visible in ncd.sk_po_mapping.
ALTER TABLE public.sk_po
    ALTER COLUMN sk_id DROP NOT NULL;

-- 7. One open mapping per SK -- across all POs, not just within one.
--    Rows closed by deactivation or deletion do not hold the slot, so an SK whose PO was
--    deactivated can be re-tagged immediately.
CREATE UNIQUE INDEX IF NOT EXISTS uk_sk_po_unique_open_sk
    ON public.sk_po (sk_id)
    WHERE sk_id IS NOT NULL AND effective_to IS NULL;

-- 8. One open marker row per PO (nothing else prevents duplicate (po_id, NULL) rows).
CREATE UNIQUE INDEX IF NOT EXISTS uk_sk_po_unique_open_marker
    ON public.sk_po (po_id)
    WHERE sk_id IS NULL AND effective_to IS NULL;

-- 9. Supporting index for the open-row lookups the service layer does on every PO read/write.
CREATE INDEX IF NOT EXISTS idx_sk_po_open
    ON public.sk_po (po_id, sk_id)
    WHERE effective_to IS NULL;
