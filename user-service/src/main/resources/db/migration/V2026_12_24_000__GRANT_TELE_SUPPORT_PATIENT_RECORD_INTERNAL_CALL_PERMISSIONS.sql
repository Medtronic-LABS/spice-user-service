-- UHIS-4110: POST /tele-support/patient-record returns an empty lastTenClinicalInformation for HE and
-- Telecounselor users. These roles can call the API but not the internal calls it makes, and
-- spice-service swallows the failed assessment history fetch.
-- NURSE was also missing on /assessment/referral-facility-types.

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/member-assessment-history', ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[]
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/patient/patientDetails', ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[]
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/assessment/referral-facility-types', ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE'], 'API_PERMISSION', 'FHIR_MAPPER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR', 'NURSE']::varchar[]
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;

INSERT INTO public.api_role_permission
("method", api, roles, "type", service_name, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
VALUES
('POST', '/user/by-fhir-ids', ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR'], 'API_PERMISSION', 'USER_SERVICE', 1, 1,
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true, false)
ON CONFLICT (api, service_name, "method") DO UPDATE
SET roles = (
    SELECT ARRAY(
        SELECT DISTINCT unnest(
            COALESCE(public.api_role_permission.roles, ARRAY[]::varchar[])
            || ARRAY['HE', 'TECHNICAL_TELECOUNSELOR', 'NON_TECHNICAL_TELECOUNSELOR']::varchar[]
        )
    )
),
is_active = true,
is_deleted = false,
updated_at = CURRENT_TIMESTAMP;
