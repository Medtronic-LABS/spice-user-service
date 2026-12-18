-- UHIS-3797: web permission keys per role. The user profile call returns the keys of the logged-in
-- user's roles, and spice_web uses them to decide which screens and actions to show. They grant no API
-- access: that stays with api_role_permission, and every key here has matching API rows
-- (UHIS-3796, V2026_12_13_000), so a missing or extra key never exposes data on its own.
--
-- MULTI_DISTRICT_ADMIN ("DSO" in Bangladesh) is the first role to use keys; other roles keep their
-- authorisedRoles arrays in spice_web and have no rows here, so nothing changes for them. To take a
-- screen or action away from the role, soft-delete its row (is_active = false, is_deleted = true);
-- it disappears at the user's next login, with no code change.
--
-- Keys seeded for MULTI_DISTRICT_ADMIN:
--   REGION_VIEW, REGION_DOWNLOAD, REGION_UPLOAD   Region dashboard and list; Download; Upload
--   BRANCH_VIEW, BRANCH_EDIT                      Branch list and summary; Add and Edit (no delete key)
--   HEALTH_FACILITY_VIEW, HEALTH_FACILITY_EDIT    Health Facility list and summary; Add and Edit
--   USER_VIEW, USER_EDIT                          Users list; Add and Edit
--   MEDICATION_VIEW, LAB_TEST_VIEW                Medication and Lab Test list and details (view only)
-- No export keys: the Medication and Lab Test screens have no export action today.
--
-- Idempotent: the table and index are created only if missing, and an existing (role, key) row is left
-- as it is, so a row soft-deleted on purpose is not revived.

CREATE TABLE IF NOT EXISTS public.role_ui_permission (
    id             BIGSERIAL PRIMARY KEY,
    role_name      VARCHAR(100) NOT NULL,
    permission_key VARCHAR(100) NOT NULL,
    created_by     BIGINT,
    updated_by     BIGINT,
    created_at     TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active      BOOLEAN DEFAULT true,
    is_deleted     BOOLEAN DEFAULT false
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_role_ui_permission_role_key
    ON public.role_ui_permission (role_name, permission_key);

INSERT INTO public.role_ui_permission (role_name, permission_key)
SELECT 'MULTI_DISTRICT_ADMIN', permission_key
FROM (VALUES
    ('REGION_VIEW'),
    ('REGION_DOWNLOAD'),
    ('REGION_UPLOAD'),
    ('BRANCH_VIEW'),
    ('BRANCH_EDIT'),
    ('HEALTH_FACILITY_VIEW'),
    ('HEALTH_FACILITY_EDIT'),
    ('USER_VIEW'),
    ('USER_EDIT'),
    ('MEDICATION_VIEW'),
    ('LAB_TEST_VIEW')
) AS keys (permission_key)
ON CONFLICT (role_name, permission_key) DO NOTHING;
