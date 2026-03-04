-- Migration script to create user_chiefdom junction table (Phase 1: Branch/AM/DM implementation)
-- Assigns Area Manager to Upazila (multiple); these upazilas can be from multiple districts.

CREATE TABLE user_chiefdom (
  id SERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  chiefdom_id BIGINT NOT NULL,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT user_chiefdom_user_fk FOREIGN KEY (user_id) REFERENCES "user"(id),
  CONSTRAINT user_chiefdom_chiefdom_fk FOREIGN KEY (chiefdom_id) REFERENCES chiefdom(id),
  CONSTRAINT user_chiefdom_unique UNIQUE (user_id, chiefdom_id)
);

CREATE INDEX idx_user_chiefdom_user ON user_chiefdom(user_id);
CREATE INDEX idx_user_chiefdom_chiefdom ON user_chiefdom(chiefdom_id);
CREATE INDEX idx_user_chiefdom_active ON user_chiefdom(is_active, is_deleted);
