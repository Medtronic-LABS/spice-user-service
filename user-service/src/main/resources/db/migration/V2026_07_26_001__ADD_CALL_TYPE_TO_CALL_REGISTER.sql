-- Persist mobile call-register list category (OVERDUE / MISSED_VISIT / LTF / SCREENED / REFERRED)
-- separately from AppointmentType so GET /call-register can echo the initiated callType.
ALTER TABLE call_register
    ADD COLUMN IF NOT EXISTS call_type VARCHAR(255);
