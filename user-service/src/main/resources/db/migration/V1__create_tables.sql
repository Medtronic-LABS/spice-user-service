CREATE TABLE organization (
  id SERIAL PRIMARY KEY,
  form_data_id BIGINT,
  name VARCHAR,
  sequence BIGINT,
  form_name VARCHAR,
  parent_organization_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE country (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  phone_number_code VARCHAR,
  region_code VARCHAR ,
  unit_measurement VARCHAR ,
  tenant_id BIGINT,
  created_by BIGINT, 
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE timezone (
  id SERIAL PRIMARY KEY,
  description VARCHAR,
  abbreviation VARCHAR,
  "offset" VARCHAR,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE district(
    id SERIAL PRIMARY KEY,
    name VARCHAR,
    code VARCHAR,
    country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
    tenant_id BIGINT,
    created_by BIGINT ,
    updated_by BIGINT ,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE chiefdom(
    id SERIAL PRIMARY KEY,
    name VARCHAR,
    code VARCHAR,
    country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
    district_id BIGINT, FOREIGN KEY (district_id) REFERENCES district(id),
    tenant_id BIGINT,
    created_by BIGINT ,
    updated_by BIGINT ,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE health_facility(
    id SERIAL PRIMARY KEY,
    name VARCHAR,
    type VARCHAR,
    address VARCHAR,
    phu_focal_person_name VARCHAR,
    phu_focal_person_number VARCHAR,
    latitude VARCHAR,
    longitude VARCHAR,
    postal_code VARCHAR,
    language VARCHAR,
    city_name VARCHAR,
    code VARCHAR,
    district_id BIGINT, FOREIGN KEY (district_id) REFERENCES district(id),
    chiefdom_id BIGINT, FOREIGN KEY (chiefdom_id) REFERENCES chiefdom(id),
    country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
    tenant_id BIGINT,
    fhir_id VARCHAR,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    org_unit_id varchar NULL
);

CREATE TABLE village(
    id SERIAL PRIMARY KEY,
    name VARCHAR,
    code VARCHAR,
    type VARCHAR,
    country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
    district_id BIGINT, FOREIGN KEY (district_id) REFERENCES district(id),
    chiefdom_id BIGINT, FOREIGN KEY (chiefdom_id) REFERENCES chiefdom(id),
    health_facility_id BIGINT, FOREIGN KEY (health_facility_id) REFERENCES health_facility(id),
    tenant_id BIGINT,
    created_by BIGINT ,
    updated_by BIGINT ,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE culture (
    id SERIAL PRIMARY KEY,
    name varchar,
    code varchar,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint,
    updated_by bigint,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE "user" (
    id SERIAL PRIMARY KEY,
    first_name VARCHAR,
    last_name VARCHAR,
    middle_name VARCHAR,
    gender VARCHAR,
    phone_number VARCHAR,
    address VARCHAR,
    username VARCHAR,
    password VARCHAR,
    is_blocked BOOLEAN,
    blocked_date timestamptz,
    country_code VARCHAR,
    forget_password_token VARCHAR,
    forget_password_short_token VARCHAR,
    forget_password_time TIMESTAMP WITH TIME ZONE DEFAULT (CURRENT_TIMESTAMP),
    forget_password_count INT,
    invalid_login_attempts INT,
    last_logged_in TIMESTAMP WITH TIME ZONE,
    suite_access varchar[],
    invalid_login_time timestamptz DEFAULT (CURRENT_TIMESTAMP),
    invalid_reset_time timestamptz DEFAULT (CURRENT_TIMESTAMP),
    is_password_reset_enabled BOOLEAN,
    password_reset_attempts INT,
    country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
    timezone_id BIGINT, FOREIGN KEY (timezone_id) REFERENCES timezone(id),
    culture_id BIGINT, FOREIGN KEY (culture_id) REFERENCES culture(id),
    tenant_id BIGINT,
    fhir_id VARCHAR,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE role (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  level VARCHAR,
  display_name VARCHAR,
  suite_access_name VARCHAR,
  group_name VARCHAR,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE user_role (
  user_id BIGINT, FOREIGN KEY (user_id) REFERENCES "user"(id),
  role_id BIGINT, FOREIGN KEY (role_id) REFERENCES role(id)
);

CREATE TABLE user_organization (
  user_id BIGINT, FOREIGN KEY (user_id) REFERENCES "user"(id),
  organization_id BIGINT, FOREIGN KEY (organization_id) REFERENCES organization(id)
);

CREATE TABLE user_village (
  user_id BIGINT, FOREIGN KEY (user_id) REFERENCES "user"(id),
  village_id BIGINT, FOREIGN KEY (village_id) REFERENCES village(id)
);

CREATE TABLE user_supervisor (
  id SERIAL PRIMARY KEY,
  user_id BIGINT, FOREIGN KEY (user_id) REFERENCES "user"(id),
  supervisor_id BIGINT, FOREIGN KEY (user_id) REFERENCES "user"(id),
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);


CREATE TABLE user_token (
  id SERIAL PRIMARY KEY,
  user_id BIGINT,
  auth_token VARCHAR,
  client VARCHAR,
  app_version VARCHAR,
  last_logged_in TIMESTAMP WITH TIME ZONE,
  last_logged_out TIMESTAMP WITH TIME ZONE,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE health_facility_village(
  health_facility_id BIGINT, FOREIGN KEY (health_facility_id) REFERENCES health_facility(id),
  village_id BIGINT, FOREIGN KEY (village_id) REFERENCES village(id)
);

CREATE TABLE api_role_permission (
    id SERIAL PRIMARY KEY,
    method VARCHAR,
    api VARCHAR,
    roles VARCHAR[],
    type VARCHAR,
    service_name VARCHAR
);

CREATE TABLE clinical_workflow(
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  module_type VARCHAR,
  workflow_name VARCHAR,
  display_order BIGINT,
  conditions jsonb,
  view_screens VARCHAR[], 
  is_default BOOLEAN,
  country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  is_ncd_workflow BOOLEAN,
  json_display_values jsonb
);

CREATE TABLE health_facility_clinical_workflow(
  health_facility_id BIGINT, FOREIGN KEY (health_facility_id) REFERENCES health_facility(id),
  clinical_workflow_id BIGINT, FOREIGN KEY (clinical_workflow_id) REFERENCES clinical_workflow(id)
);

CREATE TABLE health_facility_customized_workflow(
  health_facility_id BIGINT, FOREIGN KEY (health_facility_id) REFERENCES health_facility(id),
  customized_workflow_id BIGINT, FOREIGN KEY (customized_workflow_id) REFERENCES clinical_workflow(id)
);

CREATE TABLE workflow_customization (
  id SERIAL PRIMARY KEY,
  country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
  district_id BIGINT, FOREIGN KEY (district_id) REFERENCES district(id),
  workflow VARCHAR,
  type VARCHAR,
  category VARCHAR,
  form_input VARCHAR,
  clinical_workflow_id BIGINT, FOREIGN KEY (clinical_workflow_id) REFERENCES clinical_workflow(id),
  tenant_id BIGINT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE menu(
  id SERIAL PRIMARY KEY,
  role_name VARCHAR,
  menu jsonb,
  meta VARCHAR[],
  meta_forms VARCHAR[],
  json_display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO role(
	name, level, display_name, suite_access_name, group_name, created_by, updated_by)
	VALUES ('SUPER_USER', 1, 'Super user', 'admin', 'SPICE', 1, 1);

INSERT INTO role(
    name, level, display_name, suite_access_name, group_name, created_by, updated_by)
    VALUES ('JOB_USER', 2, 'Job user', 'job', 'SPICE', 1, 1);

INSERT INTO timezone(description, "offset", abbreviation) VALUES ('Indian Time', '+05:30', 'IST');

INSERT INTO public."user"(
	first_name, last_name, phone_number, username, password, is_blocked, country_code, forget_password_count, invalid_login_attempts, suite_access, is_password_reset_enabled, password_reset_attempts, country_id, timezone_id)
	VALUES ('test', 'user', '8522432431', 'superuser@test.com', '', false, null, 0, 0, Array['admin', 'insights', 'cfr'], false , 0, null, 1);

INSERT INTO public.user_role(
	user_id, role_id)
	VALUES (1, 1);

UPDATE "user" SET password = PGP_SYM_ENCRYPT('REMOVED', 'REMOVED');

CREATE TABLE form_meta (
    id SERIAL PRIMARY KEY,
    form_input VARCHAR,
    form_type VARCHAR,
    clinical_workflow_id BIGINT, FOREIGN KEY (clinical_workflow_id) REFERENCES clinical_workflow(id),
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint,
    updated_by bigint,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE symptom (
    id SERIAL PRIMARY KEY,
    name VARCHAR,
    type VARCHAR,
    disease_type VARCHAR,
    value VARCHAR,
    categories jsonb,
    category VARCHAR,
    display_order BIGINT,
    display_values jsonb,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint,
    updated_by bigint,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP

);

CREATE TABLE meta_code_details (
    id SERIAL PRIMARY KEY,
    name varchar,
    codes jsonb,
    text VARCHAR,
    workflow VARCHAR,
    resource VARCHAR,
    observation_type VARCHAR,
    resource_property VARCHAR,
    resource_property_value VARCHAR,
    form_data_id varchar,
    form_name varchar
);


create TABLE medication(
	  id SERIAL PRIMARY KEY,
    name varchar,
    classification_id bigint,
    brand_id bigint,
    dosage_form_id bigint,
    brand_name varchar,
    classification_name varchar,
    dosage_form_name varchar,
    country_id bigint,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint,
    updated_by bigint,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    codes jsonb
);

create TABLE classification(
	  id SERIAL PRIMARY KEY,
    name varchar,
	  display_order varchar,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint,
    updated_by bigint,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

create TABLE brand(
	  id SERIAL PRIMARY KEY,
    name varchar,
	  display_order varchar,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint,
    updated_by bigint,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

create TABLE dosage_form(
	  id SERIAL PRIMARY KEY,
    name varchar,
	  display_order varchar,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint,
    updated_by bigint,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    display_values jsonb NULL
);

create TABLE country_classification(
	country_id bigint, FOREIGN KEY (country_id) REFERENCES country(id),
	classification_id bigint, FOREIGN KEY (classification_id) REFERENCES classification(id)
);

create TABLE classification_brand(
	brand_id bigint, FOREIGN KEY (brand_id) REFERENCES brand(id),
	classification_id bigint, FOREIGN KEY (classification_id) REFERENCES classification(id)
);

create TABLE health_facility_type(
	  id SERIAL PRIMARY KEY,
    name varchar,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint,
    updated_by bigint,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE public.offline_sync (
	id SERIAL PRIMARY KEY,
	request_data jsonb NULL,
	"type" VARCHAR(255),
	request_id VARCHAR(255),
	request_time TIMESTAMP WITH TIME ZONE,
	fhir_id VARCHAR(255),
	app_version VARCHAR(255),
	status VARCHAR(255),
	retry_attempts int4 DEFAULT 0 NULL,
	error_message VARCHAR,
	reference_id VARCHAR(255),
	device_id VARCHAR,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE offline_sync_log (
	id SERIAL PRIMARY KEY,
	request_data jsonb NULL,
	app_version VARCHAR(255),
	last_sync_time TIMESTAMP WITH TIME ZONE,
	user_id BIGINT, FOREIGN KEY (user_id) REFERENCES "user"(id),
	status VARCHAR(255),
	error_message VARCHAR,
	device_id VARCHAR,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE call_register (
    id SERIAL PRIMARY KEY,
    patient_id VARCHAR(255),
    patient_status VARCHAR(255),
    reason VARCHAR(255),
    encounter_type VARCHAR(255),
    household_id VARCHAR(255),
    member_id VARCHAR(255),
    type VARCHAR(255),
    encounter_id VARCHAR(255),
    encounter_name VARCHAR(255),
    village_id VARCHAR(255),
    referred_site_id VARCHAR(255),
    next_visit_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    encounter_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    called_at BIGINT,
    attempts BIGINT DEFAULT 0,
    visits BIGINT DEFAULT 0,
    is_wrong_number BOOLEAN DEFAULT false,
    is_completed BOOLEAN DEFAULT false,
    is_initiated BOOLEAN DEFAULT false,
    screening_date_time TIMESTAMP WITH TIME ZONE,
    next_bp_assessment_date TIMESTAMP WITH TIME ZONE,
    next_bg_assessment_date TIMESTAMP WITH TIME ZONE,
    next_medical_review_date TIMESTAMP WITH TIME ZONE,
    first_interaction_mode VARCHAR(255),
    last_interaction_mode VARCHAR(255),
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE call_register_detail (
    id SERIAL PRIMARY KEY,
    call_register_id BIGINT,
    call_date TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    attempts BIGINT,
    duration double precision,
    status VARCHAR(255),
    reason VARCHAR(255),
    patient_status VARCHAR(255),
    latitude VARCHAR(255),
    longitude VARCHAR(255),
    visited_facility_id VARCHAR(255),
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    FOREIGN KEY (call_register_id) REFERENCES call_register(id)
);

CREATE TABLE cql_result (
	id SERIAL PRIMARY KEY NOT NULL,
	resource_id varchar NOT NULL,
	patient_id varchar NULL,
	member_id varchar NULL,
	results json NOT NULL,
	village_id varchar NULL,
	created_by int8 NOT NULL,
	updated_by int8 NOT NULL,
	created_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
	updated_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
	is_active bool DEFAULT true NOT NULL,
	is_deleted bool DEFAULT false NOT NULL,
	is_latest bool NOT NULL
);

CREATE TABLE country_role (
    id SERIAL PRIMARY KEY,
    country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
	  role_id BIGINT, FOREIGN KEY (role_id) REFERENCES role(id),
	  display_name varchar,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint,
    updated_by bigint,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS user_preferences (
	id SERIAL PRIMARY KEY,
    type character varying NOT NULL,
	preference jsonb NULL,
    user_id BIGINT,
    created_by bigint NOT NULL,
    updated_by bigint NOT NULL,
    created_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamp with time zone NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_active boolean DEFAULT true,
    is_deleted boolean DEFAULT false
);
CREATE TABLE IF NOT EXISTS lab_test_customization (
    id SERIAL PRIMARY KEY,
    test_name varchar NULL,
    unique_name varchar NULL,
   	form_input varchar NULL,
   	country_id int8 NULL,
   	tenant_id int8 NULL,
   	created_by int8 NULL,
   	updated_by int8 NULL,
   	created_at timestamp DEFAULT CURRENT_TIMESTAMP NULL,
   	updated_at timestamp DEFAULT CURRENT_TIMESTAMP NULL,
   	is_active bool DEFAULT true NULL,
   	is_deleted bool DEFAULT false NULL,
   	codes jsonb
);

create table model_questions (
    id SERIAL PRIMARY KEY, 
    name VARCHAR,
    display_order int,
    is_default BOOLEAN,
    is_mandatory BOOLEAN,
    "type" VARCHAR,
    workflow varchar,
    display_values jsonb,
    country_id BIGINT, FOREIGN KEY(country_id) REFERENCES country(id),
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true
);

CREATE TABLE model_answers (
    id SERIAL PRIMARY KEY,
    name VARCHAR, 
    display_order int,
    is_default BOOLEAN,
    is_mandadory BOOLEAN,
    question_id BIGINT, FOREIGN KEY(question_id) REFERENCES model_questions(id),
    value int,
    display_values jsonb,
    created_by BIGINT NOT NULL,
    updated_by BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_deleted BOOLEAN DEFAULT false,
    is_active BOOLEAN DEFAULT true
);

CREATE TABLE form_meta_ui (
    id SERIAL PRIMARY KEY,
    components jsonb,
    form_name VARCHAR,
    is_active  BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    created_by bigint NOT NULL,
    updated_by bigint NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE program (
  id SERIAL PRIMARY KEY,
  name VARCHAR NOT NULL,
  country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
  tenant_id BIGINT,
  created_by int8 NOT NULL,
  updated_by int8 NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active bool DEFAULT true NULL,
  is_deleted bool DEFAULT false NULL
);

CREATE TABLE outbound_sms (
	id SERIAL PRIMARY KEY,
	username VARCHAR,
	form_data_id BIGINT,
	retry_attempts INT DEFAULT 0,
	phone_number VARCHAR,
	body VARCHAR,
	is_processed BOOLEAN DEFAULT false,
	notification_id BIGINT,
	tenant_id BIGINT,
	created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outbound_email (
    id SERIAL PRIMARY KEY,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    tenant_id bigint,
    is_processed BOOLEAN,
    "to" VARCHAR,
    retry_attempts int,
    form_data_id bigint,
    form_name VARCHAR,
    type VARCHAR,
    body VARCHAR,
    subject VARCHAR,
    cc VARCHAR,
    bcc VARCHAR,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE sms_template (
	id SERIAL PRIMARY KEY,
	body VARCHAR,
	type VARCHAR,
	created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE sms_template_values (
	id SERIAL PRIMARY KEY,
	key VARCHAR,
	sms_template_id int, FOREIGN KEY (sms_template_id) REFERENCES sms_template(id),
	created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE email_template (
  id SERIAL PRIMARY KEY,
  type VARCHAR,
  vm_content VARCHAR,
  body VARCHAR,
  title VARCHAR,
  app_url VARCHAR,
  app_type VARCHAR,
  subject VARCHAR
);

CREATE TABLE email_template_value (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  email_template_id BIGINT,
  FOREIGN KEY (email_template_id) REFERENCES email_template(id)
);

CREATE TABLE shedlock (
   name VARCHAR not null,
   lock_until VARCHAR not null,
   locked_at  VARCHAR not null,
   locked_by  VARCHAR not null,
   PRIMARY KEY (name)
);

CREATE TABLE presenting_complaints (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  age_condition VARCHAR,
  value VARCHAR,
  display_values jsonb,
  type VARCHAR,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE health_facility_program (
    health_facility_id BIGINT, FOREIGN KEY (health_facility_id) REFERENCES health_facility(id),
    program_id BIGINT, FOREIGN KEY (program_id) REFERENCES program(id)
);

CREATE TABLE deleted_health_facility_program (
    health_facility_id BIGINT, FOREIGN KEY (health_facility_id) REFERENCES health_facility(id),
    program_id BIGINT, FOREIGN KEY (program_id) REFERENCES program(id)
);

CREATE TABLE red_risk_notification (
	id serial4 NOT NULL,
	status varchar NULL,
	encounter_id varchar NULL,
	member_id varchar NULL,
	patient_id varchar NULL,
	tenant_id int8 NULL,
	created_by int8 NULL,
	updated_by int8 NULL,
	created_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
	updated_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
	is_active bool DEFAULT true NULL,
	is_deleted bool DEFAULT false NULL
);

CREATE TABLE systemic_examinations (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  age_condition VARCHAR,
  value VARCHAR,
  type VARCHAR,
  display_values jsonb,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE disease_category (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  value varchar,
  type VARCHAR,
  display_values jsonb,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE disease_condition (
  id SERIAL PRIMARY KEY,
  disease_id BIGINT, FOREIGN KEY (disease_id) REFERENCES disease_category(id),
  name VARCHAR,
  display_order INT,
  value varchar,
  display_values jsonb,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE examination (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  age_condition VARCHAR,
  form_input VARCHAR,
  type varchar,
  display_values jsonb,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE dosage_frequency (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    description VARCHAR(255),
    display_order BIGINT DEFAULT 0,
    quantity BIGINT,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false,
    display_values jsonb NULL
);

CREATE TABLE obstetric_examination (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  type VARCHAR,
  value VARCHAR,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE meta (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  description VARCHAR,
  display_order INT,
  type VARCHAR,
  display_values jsonb,
  category VARCHAR,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  value varchar NULL
);

CREATE TABLE audit (
  id SERIAL PRIMARY KEY,
  entity VARCHAR,
  action VARCHAR,
  entity_id bigint,
  column_name VARCHAR,
  old_value VARCHAR,
  new_value VARCHAR,
  created_by VARCHAR NOT NULL,
  updated_by VARCHAR,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE patient_transfer (
  id SERIAL PRIMARY KEY,
  transfer_to BIGINT, FOREIGN KEY (transfer_to) REFERENCES "user"(id),
  transfer_by BIGINT, FOREIGN KEY (transfer_by) REFERENCES "user"(id),
  transfer_site BIGINT, FOREIGN KEY (transfer_site) REFERENCES health_facility(id),
  old_site BIGINT, FOREIGN KEY (old_site) REFERENCES health_facility(id),
  patient_fhir_id varchar,
  transfer_reason VARCHAR,
  transfer_status VARCHAR,
  reject_reason VARCHAR,
  old_program_id BIGINT,
  tenant_id BIGINT,
  is_show BOOLEAN DEFAULT true,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE FUNCTION update_virtual_id(in_tenant_id bigint)
 RETURNS bigint
 LANGUAGE plpgsql
AS $function$
    DECLARE out_virtualId bigint;
    BEGIN
       update organization set "sequence"  = sequence+1 where id = in_tenant_id;
      select "sequence" into out_virtualId from organization where id =  in_tenant_id;
    RETURN out_virtualId;
    EXCEPTION WHEN OTHERS THEN
    RAISE NOTICE 'Error in updating virtual id for patient';
    RETURN -1;
    END;
$function$
;

ALTER TABLE health_facility_program REPLICA IDENTITY FULL;

ALTER TABLE deleted_health_facility_program REPLICA IDENTITY FULL;

CREATE TABLE country_customization (
    id serial4 NOT NULL,
    form_input varchar NULL,
    "type" varchar NULL,
    category varchar NULL,
    is_default bool DEFAULT false NULL,
    tenant_id int8 NULL,
    country_id int8 NULL,
    created_by int8 NOT NULL,
    updated_by int8 NOT NULL,
    created_at timestamptz DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at timestamptz DEFAULT CURRENT_TIMESTAMP NULL,
    is_deleted bool DEFAULT false NULL,
    is_active bool DEFAULT true NULL,
    culture_id int8 NULL,
    clinical_workflow_id int8 NULL,
    CONSTRAINT country_customization_pkey PRIMARY KEY (id),
    CONSTRAINT country_customization_country_id_fkey FOREIGN KEY (country_id) REFERENCES public.country(id)
);

ALTER TABLE health_facility_customized_workflow REPLICA IDENTITY FULL;
