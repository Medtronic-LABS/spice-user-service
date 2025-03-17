INSERT INTO "role" ("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types) VALUES('INSIGHTS_USER', 40, 'Insights User', 'insights', 'INSIGHTS', true, false, '{NON_COMMUNITY}');
INSERT INTO "role" ("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types) VALUES('INSIGHTS_DEVELOPER', 5, 'Insights Developer', 'insights', 'INSIGHTS', true, false, '{NON_COMMUNITY}');
INSERT INTO "role" ("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types) VALUES('INSIGHTS_SUPER_ADMIN', 5, 'Insights Super Admin', 'insights', 'INSIGHTS', true, false, '{NON_COMMUNITY}');

UPDATE "api_role_permission" SET roles = array_append(roles, 'INSIGHTS_DEVELOPER') WHERE type = 'API_PERMISSION' AND service_name IN ('USER_SERVICE', 'ADMIN_SERVICE');
UPDATE "api_role_permission" SET roles = array_append(roles, 'INSIGHTS_USER') WHERE type = 'API_PERMISSION' AND service_name IN ('USER_SERVICE', 'ADMIN_SERVICE');
UPDATE "api_role_permission" SET roles = array_append(roles, 'INSIGHTS_SUPER_ADMIN') WHERE type = 'API_PERMISSION' AND service_name IN ('USER_SERVICE', 'ADMIN_SERVICE');
