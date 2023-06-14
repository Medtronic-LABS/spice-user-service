ALTER TABLE patient_symptom ADD patient_pregnancy_id BIGINT,
  ADD CONSTRAINT patient_symptom_patient_pregnancy_id
  FOREIGN KEY(patient_pregnancy_id) REFERENCES patient_pregnancy_details(id);

ALTER TABLE patient_pregnancy_details ADD COLUMN neonatal_outcomes VARCHAR;
ALTER TABLE patient_pregnancy_details ADD COLUMN maternal_outcomes VARCHAR;
ALTER TABLE patient_pregnancy_details ADD COLUMN attended_anc_clinic VARCHAR;
ALTER TABLE patient_pregnancy_details ADD COLUMN actual_delivery_date TIMESTAMP WITH TIME ZONE;
ALTER TABLE patient_pregnancy_details ADD COLUMN is_interested_to_enroll VARCHAR;
ALTER TABLE patient_pregnancy_details ADD COLUMN is_ipt_drug_provided VARCHAR;
ALTER TABLE patient_pregnancy_details ADD COLUMN is_iron_folate_provided VARCHAR;
ALTER TABLE patient_pregnancy_details ADD COLUMN is_mosquito_net_provided VARCHAR;
ALTER TABLE patient_pregnancy_details ADD COLUMN is_latest Boolean;

-- DROP Pregnancy ANC fields from patient_tracker
ALTER TABLE patient_tracker DROP COLUMN is_pregnant_anc;
ALTER TABLE patient_tracker DROP COLUMN weeks_of_Pregnancy;
ALTER TABLE patient_tracker DROP COLUMN last_menstrual_date_anc;
ALTER TABLE patient_tracker DROP COLUMN attended_anc_clinic;
ALTER TABLE patient_tracker DROP COLUMN estimated_delivery_date;
ALTER TABLE patient_tracker DROP COLUMN last_menstrual_period_date;
ALTER TABLE patient_tracker DROP COLUMN is_interested_to_enroll;
ALTER TABLE patient_tracker DROP COLUMN is_ipt_drug_provided;
ALTER TABLE patient_tracker DROP COLUMN is_iron_folate_provided;
ALTER TABLE patient_tracker DROP COLUMN is_mosquito_net_provided;



