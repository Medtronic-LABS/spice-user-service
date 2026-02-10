-- Migration script to create ss_sub_village junction table
-- This table manages the many-to-many relationship between SS and sub-villages
-- Business rule: One SS can be assigned to multiple sub-villages, but each sub-village can only be assigned to one active SS

CREATE TABLE ss_sub_village (
  id SERIAL PRIMARY KEY,
  shasthya_shebika_id BIGINT NOT NULL,       -- FK to shasthya_shebika(id)
  sub_village_id BIGINT NOT NULL,            -- FK to sub_village(id)
  tenant_id BIGINT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT ss_sub_village_ss_fk 
    FOREIGN KEY (shasthya_shebika_id) REFERENCES shasthya_shebika(id),
  CONSTRAINT ss_sub_village_sub_village_fk 
    FOREIGN KEY (sub_village_id) REFERENCES sub_village(id)
);

-- Partial unique index: Ensures one active SS per sub-village
-- This allows: One SS → Multiple sub-villages (one-to-many)
-- This prevents: Multiple SS → One sub-village (one-to-one constraint)
CREATE UNIQUE INDEX uk_ss_sub_village_unique_active 
  ON ss_sub_village(sub_village_id) 
  WHERE is_deleted = false AND is_active = true;

-- Indexes for performance
CREATE INDEX idx_ss_sub_village_ss_id ON ss_sub_village(shasthya_shebika_id);
CREATE INDEX idx_ss_sub_village_sub_village_id ON ss_sub_village(sub_village_id);
CREATE INDEX idx_ss_sub_village_active ON ss_sub_village(is_active, is_deleted);

