-- Migration script to create branch table (Phase 1: Branch/AM/DM implementation)
-- Division is out of scope; branch links to district and chiefdom (upazila) only.

CREATE TABLE branch (
  id SERIAL PRIMARY KEY,
  name VARCHAR NOT NULL,
  code VARCHAR NOT NULL,
  current_account_code VARCHAR NOT NULL,
  district_id BIGINT NOT NULL,
  chiefdom_id BIGINT,
  sk_position_count INT DEFAULT 0,
  ss_position_count INT DEFAULT 0,
  po_position_count INT DEFAULT 0,
  fo_position_count INT DEFAULT 0,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT branch_district_fk FOREIGN KEY (district_id) REFERENCES district(id),
  CONSTRAINT branch_chiefdom_fk FOREIGN KEY (chiefdom_id) REFERENCES chiefdom(id),
  CONSTRAINT branch_code_tenant_unique UNIQUE (code, tenant_id)
);

CREATE INDEX idx_branch_district ON branch(district_id);
CREATE INDEX idx_branch_chiefdom ON branch(chiefdom_id);
CREATE INDEX idx_branch_active ON branch(is_active, is_deleted);
CREATE INDEX idx_branch_tenant ON branch(tenant_id);
