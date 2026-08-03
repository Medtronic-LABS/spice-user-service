-- Migration script to create user_division junction table
-- Assigns users to divisions; mirrors user_district / user_chiefdom pattern.

CREATE TABLE user_division (
  id SERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  division_id BIGINT NOT NULL,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT user_division_user_fk FOREIGN KEY (user_id) REFERENCES "user"(id),
  CONSTRAINT user_division_division_fk FOREIGN KEY (division_id) REFERENCES division(id),
  CONSTRAINT user_division_unique UNIQUE (user_id, division_id)
);

CREATE INDEX idx_user_division_user ON user_division(user_id);
CREATE INDEX idx_user_division_division ON user_division(division_id);
CREATE INDEX idx_user_division_active ON user_division(is_active, is_deleted);
