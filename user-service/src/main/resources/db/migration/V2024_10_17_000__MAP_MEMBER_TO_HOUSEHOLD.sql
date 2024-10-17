CREATE TABLE household_member_link (
  id SERIAL PRIMARY KEY,
  member_id VARCHAR,
  patient_id VARCHAR,
  village_id VARCHAR,
  household_id VARCHAR,
  name VARCHAR,
  status VARCHAR,
  is_show BOOLEAN DEFAULT true,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);