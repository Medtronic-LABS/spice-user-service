-- Ensure root-slash API permissions exist (required by current AuthenticationFilter role check).
-- Aligns minimal/template DB behavior with spice_uhis_db_v2.sql.

WITH desired_permissions AS (
    SELECT *
    FROM (
        VALUES
            ('GET',  '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','REPORT_ADMIN','FACILITY_REPORT_ADMIN','INSIGHTS_DEVELOPER','INSIGHTS_USER','INSIGHTS_SUPER_ADMIN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'ADMIN_SERVICE'),
            ('GET',  '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','REPORT_ADMIN','FACILITY_REPORT_ADMIN','INSIGHTS_DEVELOPER','INSIGHTS_USER','INSIGHTS_SUPER_ADMIN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'USER_SERVICE'),
            ('POST', '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','REPORT_ADMIN','FACILITY_REPORT_ADMIN','INSIGHTS_DEVELOPER','INSIGHTS_USER','INSIGHTS_SUPER_ADMIN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'USER_SERVICE'),
            ('PUT',  '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','REPORT_ADMIN','FACILITY_REPORT_ADMIN','INSIGHTS_DEVELOPER','INSIGHTS_USER','INSIGHTS_SUPER_ADMIN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'ADMIN_SERVICE'),
            ('GET',  '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','REPORT_ADMIN','FACILITY_REPORT_ADMIN','INSIGHTS_DEVELOPER','INSIGHTS_USER','INSIGHTS_SUPER_ADMIN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'ADMIN_SERVICE'),
            ('POST', '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('POST', '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'OFFLINE_SERVICE'),
            ('POST', '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'AUTH_SERVICE'),
            ('POST', '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'CQL_SERVICE'),
            ('GET',  '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'CQL_SERVICE'),
            ('PUT',  '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'SPICE_SERVICE'),
            ('PUT',  '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'FHIR_MAPPER_SERVICE'),
            ('POST', '/', ARRAY['CHW','HEALTH_FACILITY_ADMIN','SUPER_ADMIN','PROVIDER','CHA','SECHN','MCHA','PEER_SUPERVISOR','MID_WIFE','LAB_ASSISTANT','SRN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'FHIR_MAPPER_SERVICE'),
            ('POST', '/', ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'CFR_SERVICE'),
            ('GET',  '/', ARRAY['REPORT_ADMIN','FACILITY_REPORT_ADMIN','SHASTIYA_KORMI','REGION_ADMIN']::varchar[], 'CFR_SERVICE')
    ) AS t(method, api, roles, service_name)
), inserted AS (
    INSERT INTO public.api_role_permission
        (method, api, roles, service_name, type, created_by, updated_by, created_at, updated_at, is_active, is_deleted)
    SELECT
        d.method,
        d.api,
        d.roles,
        d.service_name,
        'API_PERMISSION',
        1,
        1,
        CURRENT_TIMESTAMP,
        CURRENT_TIMESTAMP,
        true,
        false
    FROM desired_permissions d
    WHERE NOT EXISTS (
        SELECT 1
        FROM public.api_role_permission a
        WHERE a.method = d.method
          AND a.api = d.api
          AND a.service_name = d.service_name
          AND a.type = 'API_PERMISSION'
          AND a.is_deleted = false
    )
    RETURNING id
)
UPDATE public.api_role_permission a
SET roles = ARRAY(
        SELECT DISTINCT role_name
        FROM unnest(COALESCE(a.roles, ARRAY[]::varchar[]) || d.roles) AS role_name
        ORDER BY role_name
    ),
    is_active = true,
    is_deleted = false,
    updated_by = 1,
    updated_at = CURRENT_TIMESTAMP
FROM desired_permissions d
WHERE a.method = d.method
  AND a.api = d.api
  AND a.service_name = d.service_name
  AND a.type = 'API_PERMISSION';
