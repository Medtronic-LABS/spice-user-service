alter table health_facility add column org_unit_id VARCHAR;

ALTER TABLE clinical_workflow ADD COLUMN json_display_values JSONB;
ALTER TABLE clinical_workflow DROP COLUMN is_ncd_workflow;

alter table meta_code_details add column workflow VARCHAR;
alter table meta_code_details add column resource VARCHAR;
alter table meta_code_details add column observation_type VARCHAR;
alter table meta_code_details add column resource_property VARCHAR;
alter table meta_code_details add column resource_property_value VARCHAR;

alter table meta_code_details add column form_name VARCHAR;
alter table meta_code_details add column form_data_id VARCHAR;

DELETE from sms_template_values;
ALTER TABLE sms_template_values
ADD COLUMN created_by BIGINT NOT NULL,
ADD COLUMN updated_by BIGINT NOT NULL,
ADD COLUMN is_active BOOLEAN DEFAULT true,
ADD COLUMN is_deleted BOOLEAN DEFAULT false;

DELETE from email_template_value;
ALTER TABLE email_template_value
ADD COLUMN created_by BIGINT NOT NULL,
ADD COLUMN updated_by BIGINT NOT NULL,
ADD COLUMN created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
ADD COLUMN updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
ADD COLUMN is_active BOOLEAN DEFAULT true,
ADD COLUMN is_deleted BOOLEAN DEFAULT false;


alter table presenting_complaints add column age_condition VARCHAR;
alter table presenting_complaints add column display_values JSONB;

alter table systemic_examinations add column age_condition VARCHAR;

alter table disease_condition add column display_values JSONB;



alter table examination add column age_condition VARCHAR;
alter table examination add column display_values JSONB;


ALTER TABLE
    health_facility_program REPLICA IDENTITY FULL;

ALTER TABLE
    deleted_health_facility_program REPLICA IDENTITY FULL;


ALTER TABLE Reason ADD COLUMN value VARCHAR;

ALTER TABLE message ADD COLUMN value VARCHAR;

ALTER TABLE wgs_data
ADD COLUMN created_by BIGINT,
ADD COLUMN updated_by BIGINT,
ADD COLUMN created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
ADD COLUMN updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
ADD COLUMN is_active BOOLEAN DEFAULT true,
ADD COLUMN is_deleted BOOLEAN DEFAULT false;

ALTER TABLE user_report_log
ADD COLUMN created_by BIGINT,
ADD COLUMN updated_by BIGINT,
ADD COLUMN is_active BOOLEAN DEFAULT true;

ALTER TABLE health_facility_report_log
ADD COLUMN khis_status VARCHAR NULL,
ADD COLUMN khis_message VARCHAR NULL,
ADD COLUMN created_by BIGINT,
ADD COLUMN updated_by BIGINT,
ADD COLUMN is_active BOOLEAN DEFAULT true;

UPDATE wgs_data SET created_by = 1, updated_by = 1 WHERE created_by IS NULL OR updated_by IS NULL;
UPDATE user_report_log SET created_by = 1, updated_by = 1 WHERE created_by IS NULL OR updated_by IS NULL;
UPDATE health_facility_report_log SET created_by = 1, updated_by = 1 WHERE created_by IS NULL OR updated_by IS NULL;

ALTER TABLE wgs_data ALTER COLUMN created_by SET NOT NULL;
ALTER TABLE wgs_data ALTER COLUMN updated_by SET NOT NULL;

ALTER TABLE user_report_log ALTER COLUMN created_by SET NOT NULL;
ALTER TABLE user_report_log ALTER COLUMN updated_by SET NOT NULL;

ALTER TABLE health_facility_report_log ALTER COLUMN created_by SET NOT NULL;
ALTER TABLE health_facility_report_log ALTER COLUMN updated_by SET NOT NULL;
