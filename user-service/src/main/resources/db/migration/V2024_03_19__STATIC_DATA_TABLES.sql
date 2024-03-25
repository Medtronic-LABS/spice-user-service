CREATE TABLE presenting_compliants (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  age_condition VARCHAR,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Headache', 1, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Abdominal Pain', 2, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Difficulty in breathing', 3, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Chest pain', 4, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Body swelling', 5, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Joint/back ache', 6, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Injury/Cut/bruise', 7, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Eye pain/discharge/itchiness/difficulty seeing', 8, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Skin rash/itchiness', 9, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Burns', 10, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Geniral pain/swelling/discharge/bleeding', 11, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Pain on passing urine', 12, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Toothache/gum swelling', 13, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('None', 14, 'ABOVE 5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Other', 15, 'ABOVE 5Y', 1, 1);

CREATE TABLE systemic_examinations (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  age_condition VARCHAR,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Eye Exam', 1, 'ABOVE 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Oral exam', 2, 'ABOVE 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Cardiovascular', 3, 'ABOVE 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Respiratory system', 4, 'ABOVE 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Abdominal Pelvic', 5, 'ABOVE 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Foot exam', 6, 'ABOVE 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Neurological Exam', 7, 'ABOVE 5Y', 1, 1);

CREATE TABLE patient_status (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO patient_status (name, display_order, created_by, updated_by) 
VALUES ('On Treatment', 1, 1, 1);
INSERT INTO patient_status (name, display_order, created_by, updated_by) 
VALUES ('Recovered', 2, 1, 1);
INSERT INTO patient_status (name, display_order, created_by, updated_by) 
VALUES ('Referred', 3, 1, 1);

CREATE TABLE medical_supplies (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);


INSERT INTO medical_supplies (name, display_order, created_by, updated_by) 
VALUES ('Glove, Examination, Dsiposable Piece', 1, 1, 1);
INSERT INTO medical_supplies (name, display_order, created_by, updated_by) 
VALUES ('Needle, Disposable, Piece', 2, 1, 1);
INSERT INTO medical_supplies (name, display_order, created_by, updated_by) 
VALUES ('Syringe, Disposable, Piece', 3, 1, 1);

CREATE TABLE disease_category (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO disease_category (name, display_order,  created_by, updated_by) 
VALUES ('Malaria', 1, 1, 1);
INSERT INTO disease_category (name, display_order,  created_by, updated_by) 
VALUES ('Eye', 2, 1, 1);
INSERT INTO disease_category (name, display_order,  created_by, updated_by) 
VALUES ('Infectious', 3, 1, 1);
INSERT INTO disease_category (name, display_order,  created_by, updated_by) 
VALUES ('Internal Medicine, NCD & Mental Health', 4, 1, 1);
INSERT INTO disease_category (name, display_order,  created_by, updated_by) 
VALUES ('Neonatal', 5, 1, 1);
INSERT INTO disease_category (name, display_order,  created_by, updated_by) 
VALUES ('Surgical', 6, 1, 1);
INSERT INTO disease_category (name, display_order,  created_by, updated_by) 
VALUES ('Other', 7, 1, 1);

CREATE TABLE disease_condition (
  id SERIAL PRIMARY KEY,
  disease_id BIGINT, FOREIGN KEY (disease_id) REFERENCES disease_category(id),
  name VARCHAR,
  display_order INT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (1, 'Malaria', 1, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (2, 'Eye Infection', 1, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (2, 'Eye condition(all types, except for eye infection)', 2, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Severe Malnutrition', 1, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'AFP (Acute Flaccid Paralysis)', 2, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Acute Viral Haemorragic Fever ', 3, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Cholera', 4, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Measles', 5, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Dysentry (Bloody Diarrhoea)', 6, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Rubella', 7, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Meningitis/Encephalitis', 8, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Buruli Ulcer', 9, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Yellow Fever', 10, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Typhoid Fever', 11, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Animal Bites (dogs and cats)', 12, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Snake bites', 13, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'AIDS (Acquired Immune Deficiency Syndrome)', 14, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'ARI treated in Facility with Antibiotic', 15, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'ARI treated in Facility without Antibiotic', 16, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Chicken Pox', 17, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Pneumonia treated in Facility without Antibiotic', 18, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Pneumonia treated in Facility with Antibiotic', 19, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Diarrhoea, watery - treated at facility with ORS and Zinc', 20, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Diarrhoea, watery - treated at facility with ORS only', 21, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Hepatitis (all types)', 22, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Leprosy', 23, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Mumps', 24, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Pelvic Inflammatory Disease (PID)', 25, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Sepsis', 26, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Skin Infection', 27, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'STI-Genital Discharge', 28, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'STI-Genital Ulcer', 29, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Tetanus', 30, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Tuberculosis (TB)', 31, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'UTI (Urinary Tract Infection)', 32, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Worm Infestation', 33, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Yaws', 34, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Onchocerciasis', 35, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Schistosomiasis', 36, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Trachoma', 37, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (3, 'Other infectious conditions', 38, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Adverse Drug Reaction', 1, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Anaemia', 2, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Sickle Cell Disease ', 3, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Cancer (all types) Cervical Cancer to be specified', 4, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Cardiovascular diseases (All types)', 5, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Chronic Respiratory Dieseases (asthma, COPD, others)', 6, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Epilepsy', 7, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Diabetes (Type 1 or Type 2)', 8, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Hypertension', 9, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Kidney disorders', 10, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Mental disorder (all types)', 11, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (4, 'Other NCD conditions', 12, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (5, 'Asphyxia', 1, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (5, 'Congenital Abnormality', 2, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (5, 'Prematurity ', 3, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (5, 'Hypothermia', 4, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (5, 'Respiratory Distress Syndrome', 5, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (5, 'Other', 6, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'Acute Abdomen', 1, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'Appendicitis', 2, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'Ear Nose and Throat (ENT) disorder', 3, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'Hernia', 4, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'Hydrocele', 5, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'Lymphodema', 6, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'Oral and dental conditions', 7, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'PUD (Peptic Ulcer Disease)', 8, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'RTA Wounds/Trauma', 9, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'Non RTA Wounds/Trauma', 10, 1, 1);
INSERT INTO disease_condition (disease_id, name, display_order,  created_by, updated_by) 
VALUES (6, 'Other Surgical conditions (Fistula can be captured here)', 11, 1, 1);

CREATE TABLE examination (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  age_condition VARCHAR,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE examination_qa (
  id SERIAL PRIMARY KEY,
  examination_id BIGINT, FOREIGN KEY (examination_id) REFERENCES examination(id),
  question VARCHAR,
  answer VARCHAR,
  display_order INT,
  answer_display_order INT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

CREATE TABLE counselled_on (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO counselled_on (name, display_order, created_by, updated_by) 
VALUES ('Exclusive Breast Feeding', 1, 1, 1);
INSERT INTO counselled_on (name, display_order, created_by, updated_by) 
VALUES ('Use of ITN', 2, 1, 1);
INSERT INTO counselled_on (name, display_order, created_by, updated_by) 
VALUES ('Keeping the young infant warm', 3, 1, 1);
INSERT INTO counselled_on (name, display_order, created_by, updated_by) 
VALUES ('Child Immunisation', 4, 1, 1);
INSERT INTO counselled_on (name, display_order, created_by, updated_by) 
VALUES ('On when to return', 5, 1, 1);

INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Eye Exam', 1, '2M < 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Oral exam', 2, '2M < 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Cardiovascular', 3, '2M < 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Respiratory system', 4, '2M < 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Abdominal Pelvic', 5, '2M < 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Foot exam', 6, '2M < 5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Neurological Exam', 7, '2M < 5Y', 1, 1);

INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Very Severe Disease (PSBI)', 1, '<2M', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Jaundice', 2, '<2M', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Diarrhoea', 3, '<2M', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Check for HIV Infection', 4, '<2M', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Feeding Problem (For all Breastfeeding)', 5, '<2M', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Feeding Problem (For all Non-Breastfeeding)', 6, '<2M', 1, 1);

INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('General Danger Signs', 1, '2M < 5Y', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Cough/Difficult Breathing', 2, '2M < 5Y', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Diarrhoea', 3, '2M < 5Y', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Fever', 4, '2M < 5Y', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Ear Problem', 5, '2M < 5Y', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Malnutrition/Anaemia', 6, '2M < 5Y', 1, 1);
INSERT INTO examination (name, display_order, age_condition, created_by, updated_by) 
VALUES ('HIV/AIDS RDT', 7, '2M < 5Y', 1, 1);



INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (1, 'Stopped feeding well or not feeding at all', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (1, 'Stopped feeding well or not feeding at all', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (1, 'Severe chest indrawing', 'Yes', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (1, 'Severe chest indrawing', 'No', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (1, 'Low body temperature (less than 35.5*C)', 'Yes', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (1, 'Low body temperature (less than 35.5*C)', 'No', 3, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (1, 'Umbilicus red or draining pus?', 'Yes', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (1, 'Umbilicus red or draining pus?', 'No', 4, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (1, 'Convulsions', 'Yes', 5, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (1, 'Convulsions', 'No', 5, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (1, 'Move only when stimulated or no movement when stimulated.', 'Yes', 6, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (1, 'Move only when stimulated or no movement when stimulated.', 'No', 6, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (1, 'Skin pustles?', 'Yes', 7, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (1, 'Skin pustles?', 'No', 7, 2, 1, 1);


INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (2, 'Yellow skin or face less than 24 hrs', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (2, 'Yellow skin or face less than 24 hrs', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (2, 'Jaundice appearing after 24 hrs of age and palms', 'Yes', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (2, 'Jaundice appearing after 24 hrs of age and palms', 'No', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (2, 'No jaundice', 'Yes', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (2, 'No jaundice', 'No', 3, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (2, 'Yellow palms and soles at any age', 'Yes', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (2, 'Yellow palms and soles at any age', 'No', 4, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (2, 'Soles not yellow', 'Yes', 5, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (2, 'Soles not yellow', 'No', 5, 2, 1, 1);

INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (3, 'How long?', '', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (3, 'Moves only when stimulated', 'Yes', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (3, 'Moves only when stimulated', 'No', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (3, 'Restless/irritable', 'Yes', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (3, 'Restless/irritable', 'No', 3, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (3, 'Skin Pinch', 'Goes back slowly', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (3, 'Skin Pinch', 'Goes back very slowly', 4, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (3, 'Blood in the stool', 'Yes', 5, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (3, 'Blood in the stool', 'No', 5, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (3, 'No movement when stimulated', 'Yes', 6, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (3, 'No movement when stimulated', 'No', 6, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (3, 'Sunken eyes', 'Yes', 7, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (3, 'Sunken eyes', 'No', 7, 2, 1, 1);

INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (4, 'Infant has +ve virological test', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (4, 'Infant has +ve virological test', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (4, 'Mother +ve and infant not tested', 'Yes', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (4, 'Mother +ve and infant not tested', 'No', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (4, 'Negative test for mother or child', 'Yes', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (4, 'Negative test for mother or child', 'No', 3, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (4, 'Mother +ve and child -ve', 'Yes', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (4, 'Mother +ve and child -ve', 'No', 4, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (4, 'Infant has +ve antibody test', 'Yes', 5, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (4, 'Infant has +ve antibody test', 'No', 5, 2, 1, 1);

INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'Any breastfeeding difficulty', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'Any breastfeeding difficulty', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'Switching breast frequently', 'Yes', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'Switching breast frequently', 'No', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'Receives other foods/drinks', 'Yes', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'Receives other foods/drinks', 'No', 3, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'Underweight', 'Yes', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'Underweight', 'No', 4, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'Attachment', 'Good', 5, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'Attachment', 'Poor', 5, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'No Feeding Problem', 'Not Under Weight', 6, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'No Feeding Problem', 'Under Weight', 6, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, '<8 breastfeeds in 24 hrs', 'Yes', 7, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, '<8 breastfeeds in 24 hrs', 'No', 7, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'Not increasing BF during illness', 'Yes', 8, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'Not increasing BF during illness', 'No', 8, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'Mouth ulcers/thrush', 'Yes', 9, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'Mouth ulcers/thrush', 'No', 9, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'Positioning', 'Good', 10, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'Positioning', 'Poor', 10, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (5, 'Suckling', 'Good', 11, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (5, 'Suckling', 'Poor', 11, 2, 1, 1);


INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (6, 'Giving inappropriate replacement feeds', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (6, 'Giving inappropriate replacement feeds', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (6, 'Milk incorrectly or unhygienically prepared', 'Yes', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (6, 'Milk incorrectly or unhygienically prepared', 'No', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (6, 'HIV positive mother mixing breast milk and other feeds', 'Yes', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (6, 'HIV positive mother mixing breast milk and other feeds', 'No', 3, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (6, 'Low weight for age', 'Yes', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (6, 'Low weight for age', 'No', 4, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (6, 'Giving insufficient replacement feeds', 'Yes', 5, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (6, 'Giving insufficient replacement feeds', 'No', 5, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (6, 'Using a feeding bottle', 'Yes', 6, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (6, 'Using a feeding bottle', 'No', 6, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (6, 'Bottle feeding', 'Yes', 7, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (6, 'Bottle feeding', 'No', 7, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (6, 'Thrush', 'Good', 7, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (6, 'Thrush', 'Poor', 7, 2, 1, 1);

INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (7, 'Unable to drink or breastfeed', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (7, 'Unable to drink or breastfeed', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (7, 'History of convulsion', 'Yes', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (7, 'History of convulsion', 'No', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (7, 'Lethargic or Unconscious', 'Yes', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (7, 'Lethargic or Unconscious', 'No', 3, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (7, 'Vomiting everything', 'Yes', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (7, 'Vomiting everything', 'No', 4, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (7, 'Convulsing now', 'Yes', 5, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (7, 'Convulsing now', 'No', 5, 2, 1, 1);


INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (8, 'Cough or diffcult breathing', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (8, 'Cough or diffcult breathing', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (8, 'Chest indrawing', 'Yes', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (8, 'Chest indrawing', 'No', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (8, 'Number of days of cough', '', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (8, 'Stridor', 'Yes', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (8, 'Stridor', 'No', 4, 2, 1, 1);

INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (9, 'Diarrhoea', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (9, 'Diarrhoea', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (9, 'Bloody Diarrhoea', 'Yes', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (9, 'Bloody Diarrhoea', 'No', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (9, 'Number of Days', '', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (9, 'Signs', 'Lethargic or unconscious', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (9, 'Signs', 'Restless/irritable', 4, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (9, 'Signs', 'Sunken eyes', 4, 3, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (9, 'Signs', 'Weak to drink', 4, 4, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (9, 'Signs', 'Eager/thristy', 4, 5, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (9, 'Signs', 'Skin pinch going back slowly', 4, 6, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (9, 'Signs', 'Skin pinch going back very slowly', 4, 7, 1, 1);

INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (10, 'Fever', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (10, 'Fever', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (10, 'Mother', '-ve', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (10, 'Mother', '+ve', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (10, 'Mother', 'NA', 2, 3, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (10, 'Signs', 'Measles in the last three months', 3, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (10, 'Signs', 'Stiff neck/Bulging fontnelle', 3, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (10, 'Signs', 'Generalized rash of measles', 3, 3, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (10, 'Signs', 'Cough/runny nose/red eyes', 3, 4, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (10, 'Signs', 'Mouth ulcer/pus draining eyes/corneal clouding', 3, 5, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (10, 'Number of days', '', 4, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (10, 'Microscopy', '+ve', 5, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (10, 'Microscopy', '-ve', 5, 2, 1, 1);

INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (11, 'Ear Pain', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (11, 'Ear Pain', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (11, 'Ear discharge', '+ve', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (11, 'Ear discharge', '-ve', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (11, 'Number of days', '', 3, 1, 1, 1);

INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (12, 'Appetite test', 'Yes', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (12, 'Appetite test', 'No', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (12, 'Signs', 'Pitting oedema of both feet', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (12, 'Signs', 'Pneumonia/Fever', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (12, 'Signs', 'Watery diarrhoea/dysentry', 2, 3, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (12, 'Signs', 'Palmor/pallor', 2, 4, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (12, 'Signs', 'Sever palmar/pallor', 2, 5, 1, 1);

INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (13, 'Mother', '-ve', 1, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (13, 'Mother', '+ve', 1, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (13, 'Mother', 'Unknown', 1, 3, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order, answer_display_order, created_by, updated_by) 
VALUES (13, 'Child', '-ve', 2, 1, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (13, 'Child', '+ve', 2, 2, 1, 1);
INSERT INTO examination_qa (examination_id, question, answer, display_order,answer_display_order, created_by, updated_by) 
VALUES (13, 'Child', 'Unknown', 2, 3, 1, 1);


insert into api_role_permission(method, api, service_name, roles) VALUES('GET', '/static-data/static-meta-data', 'spiceservice', '{"SUPER_USER"}');