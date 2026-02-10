-- Migration script to create shasthya_shebika table
-- This table stores Shasthya Shebika (SS) entities assigned to Shastiya Kormi (SK) users
-- SS are community health volunteers, NOT system users

CREATE TABLE shasthya_shebika (
  id SERIAL PRIMARY KEY,
  name VARCHAR NOT NULL,
  phone_number VARCHAR,
  ss_id VARCHAR NOT NULL,                    -- SS01, SS02, etc. (from metadata)
  shasthya_kormi_id BIGINT NOT NULL,         -- FK to user(id) - the SK user
  tenant_id BIGINT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT shasthya_shebika_shasthya_kormi_fk 
    FOREIGN KEY (shasthya_kormi_id) REFERENCES "user"(id)
);

-- Partial unique index: Ensures same SS ID not assigned twice to same SK (for active records only)
-- This allows soft-deleted records while maintaining uniqueness for active records
CREATE UNIQUE INDEX uk_shasthya_shebika_ss_id_unique_per_sk 
  ON shasthya_shebika(shasthya_kormi_id, ss_id) 
  WHERE is_deleted = false;

-- Indexes for performance
CREATE INDEX idx_shasthya_shebika_sk_id ON shasthya_shebika(shasthya_kormi_id);
CREATE INDEX idx_shasthya_shebika_active ON shasthya_shebika(is_active, is_deleted);
CREATE INDEX idx_shasthya_shebika_tenant ON shasthya_shebika(tenant_id);

