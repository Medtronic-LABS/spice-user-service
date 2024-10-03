--Community unit

CREATE TABLE community_unit (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  parent_region_id BIGINT,
  country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

ALTER TABLE public.user ADD COLUMN community_unit_id BIGINT;

ALTER TABLE public.user ADD CONSTRAINT fk_community_unit FOREIGN KEY (community_unit_id) REFERENCES community_unit(id);

--Add culture id
--ALTER TABLE public.user
--ADD COLUMN culture_id BIGINT,
--ADD CONSTRAINT fk_culture_id
--FOREIGN KEY (culture_id) REFERENCES culture(id);

--Role level type change
ALTER TABLE public.role ALTER COLUMN level TYPE bigint USING level::bigint;

--Role
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('SUPER_USER', 1, 'Super User', 'web', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CFR_REGION_ADMIN', 10, 'CFR Region Admin', 'cfr_admin', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CFR_REPORT_ADMIN', 5, 'CFR Report Admin', 'cfr_admin', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CFR_USER_HEALTH_FACILITY_ADMIN', 10, 'CFR User Health Facility Admin', 'cfr_admin', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CFR_HEALTH_FACILITY_USER', 40, 'CFR Health Facility User', 'cfr_user', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('COMMUNITY_HEALTH_ASSISTANT', 40, 'Community Health Assistant', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('COMMUNITY_HEALTH_PROMOTER', 40, 'Community Health Promoter', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('SUPER_ADMIN', 5, 'Super Admin', 'web', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('REGION_ADMIN', 10, 'Region Admin', 'web', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('DISTRICT_ADMIN', 15, 'County Admin', 'web', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CHIEFDOM_ADMIN', 20, 'Sub County Admin', 'web', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('COMMUNITY_HEALTH_ASSISTANT', 40, 'Community Health Assistant', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CFR_DISTRICT_ADMIN', 15, 'CFR County Admin', 'cfr_admin', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CFR_CHIEFDOM_ADMIN', 20, 'CFR Sub County Admin', 'cfr_admin', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CFR_HEALTH_FACILITY_ADMIN', 25, 'CFR Health Facility Admin', 'cfr_admin', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CFR_QUICKSIGHT_SPICE_ADMIN', 40, 'Quicksight spice admin', 'cfr_quicksight_admin', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('CFR_QUICKSIGHT_TC_ADMIN', 40, 'CFR Quicksight TC Admin', 'cfr_quicksight_admin', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('REPORT_ADMIN', 0, 'Report Admin', 'cfr', 'SPICE INSIGHTS', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('HEALTH_FACILITY_ADMIN', 25, 'Health Facility Admin', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('HEALTH_COACH', 40, 'Health Coach', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('HEALTH_SCREENER', 40, 'Health Screener', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('COUNSELOR', 40, 'Counselor', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('PROVIDER', 40, 'Provider', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('HRIO', 40, 'HRIO', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('LAB_TECHNICIAN', 40, 'Lab Technician', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('NURSE', 40, 'Nurse', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('NUTRITIONIST', 40, 'Nutritionist', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('PHARMACIST', 40, 'Pharmacist', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('PHYSICIAN_PRESCRIBER', 40, 'Physician Prescriber', 'mob', 'SPICE', 1, 1);
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, created_by, updated_by)
VALUES('RED_RISK_USER', 40, NULL, 'mob', 'SPICE', 1, 1);

--Api role permission
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/user/roles-list', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/organization/create-country', '{SUPER_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/country/create', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/user/create', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'FHIR_MAPPER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/cultures', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/region/upload-file', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/region/download-file', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('GET', '/timezone', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'SPICE_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/healthfacility/list', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/community-units', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/healthfacility/user-add', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/user/admin-users', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/region-details', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/user/profile', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');

INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('GET', '/organization/details', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/district/district-list', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/locked-users', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/user/users/activate-deactivate', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'FHIR_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/organization/create-district', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/district/list', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/district/details', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/district/update', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/district/create', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/district/deactivate', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('PUT', '/district/activate', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/district/deactivate-list', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/user/update-active-status', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/user/get-by-tenants', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/organization/activate-deactivate', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'FHIR_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/organization/activate-deactivate', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/organization/activate-deactivate', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'FHIR_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('POST', '/user/update-active-status', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES('PUT','/organization/update', '{SUPER_ADMIN,REGION_ADMIN,DISTRICT_ADMIN,CHIEFDOM_ADMIN,HEALTH_FACILITY_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');

