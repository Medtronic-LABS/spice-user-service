CREATE TABLE complication (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  status BOOLEAN,
  display_order INT,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE diagnosis (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  description VARCHAR,
  display_order INT,
  type VARCHAR,
  gender VARCHAR,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  "value" VARCHAR
);

CREATE TABLE comorbidity (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  status BOOLEAN,
  display_order INT,
  type varchar,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE current_medication (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  type VARCHAR,
  status BOOLEAN,
  display_order INT,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE lifestyle (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  type VARCHAR,
  answers jsonb,
  is_answer_dependent BOOLEAN,
  display_order INT,
  display_values jsonb,
  json_display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE medical_compliance (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  status BOOLEAN,
  display_order INT,
  is_child_exists BOOLEAN,
  display_values jsonb,
  parent_compliance_id BIGINT, FOREIGN KEY (parent_compliance_id) REFERENCES medical_compliance(id),
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE physical_examination (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  description VARCHAR,
  display_order INT,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  "type" varchar NULL
);

CREATE TABLE complaints (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  type varchar,
  display_values jsonb,
  parent_compliance_id BIGINT, FOREIGN KEY (parent_compliance_id) REFERENCES medical_compliance(id),
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE frequency (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  type VARCHAR,
  duration INT,
  period VARCHAR,
  risk_level VARCHAR,
  display_order INT,
  title VARCHAR,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE nutrition_lifestyle (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order int,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE risk_algorithm(
  id SERIAL PRIMARY KEY,
  risk_algorithm jsonb,
  country_id BIGINT, FOREIGN KEY (country_id) REFERENCES country(id),
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  display_order int,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE reason(
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  type VARCHAR,
  display_order INT,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  "value" varchar,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE unit (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  type VARCHAR,
  description VARCHAR,
  display_values jsonb,
  display_order INT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE public.frequency_type (
	id SERIAL PRIMARY KEY,
	name varchar NULL,
  display_order int,
  display_values jsonb,
	created_by int8,
	updated_by int8,
	created_at timestamptz DEFAULT CURRENT_TIMESTAMP,
	updated_at timestamptz DEFAULT CURRENT_TIMESTAMP,
	is_active bool DEFAULT true,
	is_deleted bool DEFAULT false
);

CREATE TABLE message (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  category VARCHAR,
  type VARCHAR,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  "value" varchar
);