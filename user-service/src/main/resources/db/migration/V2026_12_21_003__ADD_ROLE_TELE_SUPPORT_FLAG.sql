-- UHIS-3838: the roles that see the Tele Support dashboard KPIs, previously a hardcoded role-name list in
-- spice-service ScreeningServiceImpl. A new role opts in by setting is_tele_support = TRUE; it also needs its
-- api_role_permission rows (see V2026_12_18_001 and V2026_12_18_002).
--
-- The nurse diagnosis scope in the same class reads the existing is_non_community flag (V2026_12_09_000).

ALTER TABLE public."role"
    ADD COLUMN IF NOT EXISTS is_tele_support BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE public."role"
SET is_tele_support = TRUE
WHERE "name" IN ('NURSE', 'HE', 'CHCP', 'SHASTIYA_KORMI', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR')
  AND is_deleted = false;
