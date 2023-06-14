ALTER TABLE comorbidity ADD type varchar;
ALTER TABLE complaints ADD type varchar;
ALTER TABLE physical_examination ADD type varchar;
ALTER TABLE medication_country_detail DROP CONSTRAINT medication_unique_key;

