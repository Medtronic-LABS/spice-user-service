-- Add optional division_id to district for Division entity (Country -> Division -> District).
-- division_id nullable for backward compatibility (existing districts without division).
-- Ref: DIVISION_ENTITY_AND_UPLOAD_DESIGN.md

ALTER TABLE district ADD COLUMN division_id BIGINT;
ALTER TABLE district ADD CONSTRAINT district_division_fk
  FOREIGN KEY (division_id) REFERENCES division(id);
CREATE INDEX idx_district_division ON district(division_id);
