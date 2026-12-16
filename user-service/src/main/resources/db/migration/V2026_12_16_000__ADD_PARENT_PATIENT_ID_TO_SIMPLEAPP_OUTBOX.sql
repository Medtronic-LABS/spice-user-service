-- ============================================================================================================
-- UHIS-2857: the patient each SimpleApp outbox row belongs to
-- ------------------------------------------------------------------------------------------------------------
-- The outbox names a resource (resource_type + resource_id) but not its patient, so finding the patient of a Condition,
-- Observation, Appointment or MedicationRequest row meant reading the resource from the FHIR store.
--   parent_patient_id  the FHIR id of the UHIS Patient, without a type prefix (like resource_id). A Patient row holds its
--                      own id.
-- Written by simple-integration-service's worker when it loads the resource. Information only: what is sent to SimpleApp
-- is always decided from the resource itself.
-- NULL: not picked up by the worker since this column exists (existing rows are not filled), or the resource could not be
-- loaded or names no patient.
--
-- Deploy before the simple-integration-service version that writes it.
--
-- Rollback (after simple-integration-service is rolled back):
--   DROP INDEX IF EXISTS simple_app_integration_outbox_parent_patient_idx;
--   ALTER TABLE simple_app_integration_outbox DROP COLUMN IF EXISTS parent_patient_id;
--   DELETE FROM flyway_schema_history WHERE version = '2026.12.16.000';
-- ============================================================================================================
ALTER TABLE simple_app_integration_outbox
    ADD COLUMN IF NOT EXISTS parent_patient_id character varying(100);

CREATE INDEX IF NOT EXISTS simple_app_integration_outbox_parent_patient_idx
    ON simple_app_integration_outbox (parent_patient_id);
