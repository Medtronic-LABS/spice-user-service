CREATE TABLE presenting_compliants (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  age_condition VARCHAR,
  value VARCHAR,
  type VARCHAR,
  display_values jsonb,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Headache', 1, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Abdominal Pain', 2, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Difficulty in breathing', 3, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Chest pain', 4, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Body swelling', 5, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Joint/back ache', 6, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Injury/Cut/bruise', 7, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Eye pain/discharge/itchiness/difficulty seeing', 8, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Skin rash/itchiness', 9, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Burns', 10, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Geniral pain/swelling/discharge/bleeding', 11, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Pain on passing urine', 12, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Toothache/gum swelling', 13, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('None', 14, '>5Y', 1, 1);
INSERT INTO presenting_compliants (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Other', 15, '>5Y', 1, 1);

CREATE TABLE systemic_examinations (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  age_condition VARCHAR,
  value VARCHAR,
  type VARCHAR,
  display_values jsonb,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Eye Exam', 1, '>5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Oral exam', 2, '>5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Cardiovascular', 3, '>5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Respiratory system', 4, '>5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Abdominal Pelvic', 5, '>5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Foot exam', 6, '>5Y', 1, 1);
INSERT INTO systemic_examinations (name, display_order, age_condition, created_by, updated_by) 
VALUES ('Neurological Exam', 7, '>5Y', 1, 1);

CREATE TABLE disease_category (
  id SERIAL PRIMARY KEY,
  name VARCHAR,
  display_order INT,
  value varchar,
  type VARCHAR,
  display_values jsonb,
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
  value varchar,
  display_values jsonb,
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
  form_input VARCHAR,
  type varchar,
  display_values jsonb,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false
);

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


insert into api_role_permission(method, api, service_name, roles) VALUES('GET', '/static-data/static-meta-data', 'spiceservice', '{"SUPER_USER"}');

CREATE TABLE dosage_frequency (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255),
    description VARCHAR(255),
    display_order BIGINT DEFAULT 0,
    quantity BIGINT,
    display_values jsonb,
    created_by BIGINT,
    updated_by BIGINT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_active BOOLEAN DEFAULT true,
    is_deleted BOOLEAN DEFAULT false
);