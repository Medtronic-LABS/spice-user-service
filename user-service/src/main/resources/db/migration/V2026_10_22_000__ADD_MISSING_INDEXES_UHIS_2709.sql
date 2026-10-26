-- UHIS-2709 (sub-task of UHIS-2708): add the indexes missing on the per-member
-- lookup path that sequential-scanned bhp_uhis_db_prod during the Nilphamari
-- RMNCH/NCD migrations (29-30 Sep 2026).
--
-- These are applied to prod ahead of this deploy with CREATE INDEX CONCURRENTLY
-- (see docs/sql/V2026_10_22_000_uhis_2709_prod_concurrently.sql). Index names here
-- match that script exactly so IF NOT EXISTS is a no-op on prod, and this migration
-- is what brings dev/training up to the same state.
--
-- CONCURRENTLY is deliberately absent: Flyway runs each migration inside a
-- transaction block and CREATE INDEX CONCURRENTLY cannot run there.

-- ---------------------------------------------------------------------------
-- health_facility_village: junction table with no PK and no index (V1__create_tables.sql:229).
-- Read on the health facility -> linked village path.
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_hf_village_hf ON health_facility_village (health_facility_id);
CREATE INDEX IF NOT EXISTS idx_hf_village_village ON health_facility_village (village_id);

-- ---------------------------------------------------------------------------
-- patient_status: looked up by member_id 4-5 times per assessment
-- (spice AssessmentServiceImpl closePatientStatus/savePatientStatus).
-- red_risk_notification: looked up by patient_id, filtered on status.
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_patient_status_member ON patient_status (member_id);
CREATE INDEX IF NOT EXISTS idx_red_risk_patient_status ON red_risk_notification (patient_id, status);

-- ---------------------------------------------------------------------------
-- sub_village: the existing sub_village_code_village_active_uidx leads on code,
-- so it cannot serve a lookup by village_id alone.
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_sub_village_village ON sub_village (village_id);

-- ---------------------------------------------------------------------------
-- "user" (fhir_id): /user/by-fhir-ids ran ~6/s in the NCD final load.
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_user_fhir_id ON "user" (fhir_id);

-- ---------------------------------------------------------------------------
-- user_supervisor / user_organization: FK columns with no supporting index
-- (user_organization has no PK either).
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_user_supervisor_user ON user_supervisor (user_id);
CREATE INDEX IF NOT EXISTS idx_user_supervisor_supervisor ON user_supervisor (supervisor_id);
CREATE INDEX IF NOT EXISTS idx_user_org_user ON user_organization (user_id);
CREATE INDEX IF NOT EXISTS idx_user_org_org ON user_organization (organization_id);

-- ---------------------------------------------------------------------------
-- country_customization: looked up by (country_id, category); the existing
-- indexes only cover tenant_id and (is_active, is_deleted).
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_country_cust_country_cat ON country_customization (country_id, category);

-- ---------------------------------------------------------------------------
-- "user" (upper(username)): Spring Data's ...IgnoreCase derived queries render as
-- upper(username) = upper(?), so the existing idx_user_username_lower on
-- LOWER(username) (V2026_08_10_001) is unusable for them.
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_user_username_upper ON "user" (upper(username));

-- Refresh planner statistics so the new indexes are costed correctly straight away.
ANALYZE health_facility_village;
ANALYZE patient_status;
ANALYZE sub_village;
ANALYZE "user";
