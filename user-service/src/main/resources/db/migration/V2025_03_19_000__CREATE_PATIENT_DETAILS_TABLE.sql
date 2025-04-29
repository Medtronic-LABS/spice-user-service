CREATE TABLE patient_status (
  id SERIAL PRIMARY KEY,
  patient_id varchar,
  patient_status varchar,
  member_id varchar,
  encounter_type varchar,
  encounter_name varchar,
  referred_reasons varchar[],
  type varchar,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);