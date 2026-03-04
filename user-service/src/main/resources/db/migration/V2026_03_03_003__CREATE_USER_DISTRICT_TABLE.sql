-- Migration script to create user_district table (Phase 1: Branch/AM/DM implementation)
-- Assigns Area Manager and Divisional Manager to districts; they see facilities/users within these districts.

CREATE TABLE user_district (
  id SERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  district_id BIGINT NOT NULL,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT user_district_user_fk FOREIGN KEY (user_id) REFERENCES "user"(id),
  CONSTRAINT user_district_district_fk FOREIGN KEY (district_id) REFERENCES district(id),
  CONSTRAINT user_district_unique UNIQUE (user_id, district_id)
);

CREATE INDEX idx_user_district_user ON user_district(user_id);
CREATE INDEX idx_user_district_district ON user_district(district_id);
CREATE INDEX idx_user_district_active ON user_district(is_active, is_deleted);
