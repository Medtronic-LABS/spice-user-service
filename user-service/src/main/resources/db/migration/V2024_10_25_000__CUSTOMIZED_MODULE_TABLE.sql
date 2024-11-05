CREATE TABLE customized_module(
  id SERIAL PRIMARY KEY,
  member_id VARCHAR NOT NULL,
  patient_id VARCHAR,
  clinical_workflow_id bigint references clinical_workflow(id),
  module_value jsonb,
  screen_type VARCHAR,
  tenant_id BIGINT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);