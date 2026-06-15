-- Mobile followUpDetails payload fields for call_register_detail
ALTER TABLE call_register_detail
    ADD COLUMN IF NOT EXISTS call_type VARCHAR(255),
    ADD COLUMN IF NOT EXISTS follow_up_id BIGINT,
    ADD COLUMN IF NOT EXISTS is_synced BOOLEAN DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS is_willing_to_visit_uhc BOOLEAN,
    ADD COLUMN IF NOT EXISTS is_wrong_number BOOLEAN DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS reference_id BIGINT;
