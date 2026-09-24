-- UHIS-2542: a narrow role gating the migration-only impersonation-assertion endpoint
-- (POST /migration-assertion/{userId} on auth-service). Only a JOB_USER caller can reach that
-- endpoint at all; this role is what additionally lets that caller mint an assertion for an
-- arbitrary (including inactive) user id.
--
-- Deliberately NOT auto-granted to every current JOB_USER holder here: that would apply
-- identically and irreversibly in every environment this migration runs against, and would
-- silently extend to any future account that picks up JOB_USER for an unrelated reason (e.g. a
-- new async-processing service account), defeating the point of a narrow role (code review
-- feedback on PR #1385/UHIS-2542).
--
-- Grant this role explicitly, only to the specific account actually operating a migration run,
-- and revoke it again once that run is done:
--   INSERT INTO user_role(user_id, role_id)
--   SELECT u.id, r.id FROM "user" u, role r
--   WHERE u.username = '<the migration operator's exact JOB_USER username for this environment>'
--     AND r.name = 'MIGRATION_IMPERSONATOR';
--   -- ... run the migration ...
--   DELETE FROM user_role
--   WHERE role_id = (SELECT id FROM role WHERE name = 'MIGRATION_IMPERSONATOR')
--     AND user_id = (SELECT id FROM "user" WHERE username = '<same username>');
INSERT INTO role(
    name, level, display_name, suite_access_name, group_name, created_by, updated_by)
    VALUES ('MIGRATION_IMPERSONATOR', 2, 'Migration Impersonator', 'job', 'SPICE', 1, 1);
