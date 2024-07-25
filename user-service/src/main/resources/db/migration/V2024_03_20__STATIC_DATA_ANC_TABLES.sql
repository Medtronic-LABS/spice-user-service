CREATE TABLE obstetric_examination (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  type VARCHAR,
  value VARCHAR,
  display_values jsonb,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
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

CREATE TABLE meta (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  description VARCHAR,
  display_order INT,
  type VARCHAR,
  display_values jsonb,
  category VARCHAR,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO public.meta (name,"type",category,display_order) VALUES
     ('Exclusive Breast Feeding','UnderTwoMonths','counselled_on',1),
     ('Use of ITN','UnderTwoMonths','counselled_on',2),
     ('Keeping the young infant warm','UnderTwoMonths','counselled_on',3),
     ('Child Immunisation','UnderTwoMonths','counselled_on',4),
     ('On when to return','UnderTwoMonths','counselled_on',5);

INSERT INTO public.meta (name,"type",category,display_order) VALUES
     ('Sickle Cell Disease','ANC','pregnancy_history',1),
     ('Ebola Virus Disease Survivor','ANC','pregnancy_history',2),
     ('Disability','ANC','pregnancy_history',3),
     ('Cervical Cancer','ANC','pregnancy_history',4),
     ('Other','ANC','pregnancy_history',5);

INSERT INTO public.meta (name,"type",category,display_order) VALUES
     ('Glove, Examination, Dsiposable Piece','AboveFiveYears','medical_supplies',1),
     ('Needle, Disposable, Piece','AboveFiveYears','medical_supplies',2),
     ('Syringe, Disposable, Piece','AboveFiveYears','medical_supplies',3);

INSERT INTO public.meta (name,"type",category,display_order) VALUES
     ('Free Health Care','AboveFiveYears','cost',1),
     ('Cost Recovery','AboveFiveYears','cost',2);

INSERT INTO public.meta (name,category,display_order) VALUES
     ('On Treatment','patient_status',1),
     ('Recovered','patient_status',2),
     ('Referred','patient_status',3);

INSERT INTO public.meta (name,category,display_order) VALUES
     ('A RhD positive (A+)','blood_group',1),
     ('A RhD negative (A-)','blood_group',2),
     ('B RhD positive (B+)','blood_group',3),
     ('B RhD negative (B-)','blood_group',4),
     ('O RhD positive (O+)','blood_group',5),
     ('AB RhD positive (AB+)','blood_group',6),
     ('AB RhD negative (AB-)','blood_group',7);
