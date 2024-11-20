ALTER TABLE outbound_sms ALTER COLUMN form_data_id TYPE VARCHAR USING form_data_id::VARCHAR;

ALTER TABLE outbound_email ALTER COLUMN form_data_id TYPE VARCHAR USING form_data_id::VARCHAR;