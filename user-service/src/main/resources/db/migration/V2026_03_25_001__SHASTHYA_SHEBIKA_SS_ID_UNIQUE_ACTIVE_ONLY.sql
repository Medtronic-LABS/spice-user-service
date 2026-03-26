-- SS ID must be unique per SK only among active, non-deleted rows.
-- This allows a deactivated SS to keep the same ss_id while a new active SS reuses that slot (e.g. SS01).

DROP INDEX IF EXISTS uk_shasthya_shebika_ss_id_unique_per_sk;

CREATE UNIQUE INDEX uk_shasthya_shebika_ss_id_unique_per_sk
  ON shasthya_shebika (shasthya_kormi_id, ss_id)
  WHERE is_deleted = false AND is_active = true;
