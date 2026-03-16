-- Division entity: level between Country and District (e.g. Bangladesh Divisions).
-- Ref: DIVISION_ENTITY_AND_UPLOAD_DESIGN.md

CREATE TABLE division (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  code VARCHAR(100),
  country_id BIGINT NOT NULL,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT division_country_fk FOREIGN KEY (country_id) REFERENCES country(id)
);

CREATE INDEX idx_division_country ON division(country_id);
CREATE INDEX idx_division_active ON division(is_active, is_deleted);
