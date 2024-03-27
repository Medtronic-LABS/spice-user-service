CREATE TABLE obstetric_examination (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  type VARCHAR,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE pregnancy_history (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  type VARCHAR,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE presenting_complaints_anc (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  type VARCHAR,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Eye Exam', 1, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Oral exam', 2, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Cardiovascular', 3, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Respiratory system', 4, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Foot exam', 5, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Neurological Exam', 6, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Pallor', 7, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Pitting edema', 8, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Unusually thin', 9, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Unusually large abdomen', 10, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Transverse/oblique lie',11, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Breach presentation', 12, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Fetal movements present', 13, 'ANC', 1, 1);
INSERT INTO obstetric_examination (name, display_order, type, created_by, updated_by)
VALUES ('Other', 14, 'ANC', 1, 1);

INSERT INTO pregnancy_history (name, display_order, type, created_by, updated_by)
VALUES ('Sickle Cell Disease', 1, 'ANC', 1, 1);
INSERT INTO pregnancy_history (name, display_order, type, created_by, updated_by)
VALUES ('Ebola Virus Disease Survivor', 2, 'ANC', 1, 1);
INSERT INTO pregnancy_history (name, display_order, type, created_by, updated_by)
VALUES ('Disability', 3, 'ANC', 1, 1);
INSERT INTO pregnancy_history (name, display_order, type, created_by, updated_by)
VALUES ('Cervical Cancer', 4, 'ANC', 1, 1);
INSERT INTO pregnancy_history (name, display_order, type, created_by, updated_by)
VALUES ('Other', 5, 'ANC', 1, 1);

INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Focal weakness', 1, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Shortness of breath on activity', 2, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Difficulty in breathing', 3, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Cough', 4, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Loss of consciousness', 5, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Foot complaints', 6, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Palpitations (heart racing)', 7, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Recurrent dizziness', 8, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Fainting', 9, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Blurring of vision', 10, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Leg swelling', 11, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Swelling in hands/feet/face', 12, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Nausea', 13, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Abdominal pain', 14, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Vaginal bleeding', 14, 'ANC', 1, 1);
INSERT INTO presenting_complaints_anc (name, display_order, type, created_by, updated_by)
VALUES ('Other', 15, 'ANC', 1, 1);