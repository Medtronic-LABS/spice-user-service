-- Migration script to create user_branch junction table (Phase 1: Branch/AM/DM implementation)
-- Tags users (SK, PO, FO, Area Manager, Divisional Manager) to one or more branches.

CREATE TABLE user_branch (
  id SERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  branch_id BIGINT NOT NULL,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT user_branch_user_fk FOREIGN KEY (user_id) REFERENCES "user"(id),
  CONSTRAINT user_branch_branch_fk FOREIGN KEY (branch_id) REFERENCES branch(id),
  CONSTRAINT user_branch_unique UNIQUE (user_id, branch_id)
);

CREATE INDEX idx_user_branch_user ON user_branch(user_id);
CREATE INDEX idx_user_branch_branch ON user_branch(branch_id);
CREATE INDEX idx_user_branch_active ON user_branch(is_active, is_deleted);
