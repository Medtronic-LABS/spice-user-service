CREATE TABLE patient_psychology (
  id SERIAL PRIMARY KEY,
  counselor_assessment VARCHAR,
  referred_by BIGINT, FOREIGN KEY (referred_by) REFERENCES "user"(id),
  referred_date timestamptz,
  assessed_by BIGINT, FOREIGN KEY (referred_by) REFERENCES "user"(id),
  assessed_date timestamptz,
  clinician_note VARCHAR,
  is_viewed BOOLEAN,
  patient_visit_id BIGINT, FOREIGN KEY (patient_visit_id) REFERENCES patient_visit(id),
  patient_track_id BIGINT, FOREIGN KEY (patient_track_id) REFERENCES patient_tracker(id),
  tenant_id BIGINT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO "role" ("name", "level", created_by, updated_by) VALUES('COUNSELOR', NULL, 1, 1);
