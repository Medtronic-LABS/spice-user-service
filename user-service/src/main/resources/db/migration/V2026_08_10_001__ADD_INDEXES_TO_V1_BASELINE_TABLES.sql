-- Backfill missing indexes on V1__create_tables.sql baseline tables.
-- These tables predate the idx_<table>_<col> / idx_<table>_active convention
-- introduced around V2026_03_03__CREATE_BRANCH_TABLE.sql and only ever had
-- primary keys.

-- ---------------------------------------------------------------------------
-- call_register / call_register_detail: CHW daily worklist (highest traffic)
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_call_register_patient ON call_register(patient_id);
CREATE INDEX IF NOT EXISTS idx_call_register_member ON call_register(member_id);
CREATE INDEX IF NOT EXISTS idx_call_register_household ON call_register(household_id);
CREATE INDEX IF NOT EXISTS idx_call_register_village ON call_register(village_id);
CREATE INDEX IF NOT EXISTS idx_call_register_referred_site ON call_register(referred_site_id);
CREATE INDEX IF NOT EXISTS idx_call_register_type ON call_register(type);
CREATE INDEX IF NOT EXISTS idx_call_register_is_completed ON call_register(is_completed);
CREATE INDEX IF NOT EXISTS idx_call_register_created_by ON call_register(created_by);
CREATE INDEX IF NOT EXISTS idx_call_register_next_visit_date ON call_register(next_visit_date);
CREATE INDEX IF NOT EXISTS idx_call_register_encounter_date ON call_register(encounter_date);
CREATE INDEX IF NOT EXISTS idx_call_register_screening_date ON call_register(screening_date_time);
CREATE INDEX IF NOT EXISTS idx_call_register_next_bp_assessment ON call_register(next_bp_assessment_date);
CREATE INDEX IF NOT EXISTS idx_call_register_next_bg_assessment ON call_register(next_bg_assessment_date);
CREATE INDEX IF NOT EXISTS idx_call_register_next_medical_review ON call_register(next_medical_review_date);
CREATE INDEX IF NOT EXISTS idx_call_register_updated_at ON call_register(updated_at);
CREATE INDEX IF NOT EXISTS idx_call_register_active ON call_register(is_active, is_deleted);
-- Composite covering the common worklist filter shape (village + type + open rows)
CREATE INDEX IF NOT EXISTS idx_call_register_worklist
    ON call_register(village_id, type, is_completed, is_deleted);

CREATE INDEX IF NOT EXISTS idx_call_register_detail_call_register ON call_register_detail(call_register_id);
CREATE INDEX IF NOT EXISTS idx_call_register_detail_call_date ON call_register_detail(call_date);
CREATE INDEX IF NOT EXISTS idx_call_register_detail_active ON call_register_detail(is_active, is_deleted);

-- ---------------------------------------------------------------------------
-- household_member_link: VARCHAR-keyed link table, no indexes, no FK constraints
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_household_member_link_household ON household_member_link(household_id);
CREATE INDEX IF NOT EXISTS idx_household_member_link_member ON household_member_link(member_id);
CREATE INDEX IF NOT EXISTS idx_household_member_link_patient ON household_member_link(patient_id);
CREATE INDEX IF NOT EXISTS idx_household_member_link_active ON household_member_link(is_active, is_deleted);

-- ---------------------------------------------------------------------------
-- user_village / user_role: junction tables with zero indexes (not even a PK).
-- user_role backs Role loading via User.roles on nearly every authenticated request.
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_user_village_user ON user_village(user_id);
CREATE INDEX IF NOT EXISTS idx_user_village_village ON user_village(village_id);
CREATE INDEX IF NOT EXISTS idx_user_role_user ON user_role(user_id);
CREATE INDEX IF NOT EXISTS idx_user_role_role ON user_role(role_id);

-- ---------------------------------------------------------------------------
-- Core admin entities (FK + tenant + active/deleted)
-- ---------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_user_country ON "user"(country_id);
CREATE INDEX IF NOT EXISTS idx_user_timezone ON "user"(timezone_id);
CREATE INDEX IF NOT EXISTS idx_user_culture ON "user"(culture_id);
CREATE INDEX IF NOT EXISTS idx_user_tenant ON "user"(tenant_id);
CREATE INDEX IF NOT EXISTS idx_user_active ON "user"(is_active, is_deleted);

CREATE INDEX IF NOT EXISTS idx_village_country ON village(country_id);
CREATE INDEX IF NOT EXISTS idx_village_district ON village(district_id);
CREATE INDEX IF NOT EXISTS idx_village_chiefdom ON village(chiefdom_id);
CREATE INDEX IF NOT EXISTS idx_village_health_facility ON village(health_facility_id);
CREATE INDEX IF NOT EXISTS idx_village_tenant ON village(tenant_id);
CREATE INDEX IF NOT EXISTS idx_village_active ON village(is_active, is_deleted);

CREATE INDEX IF NOT EXISTS idx_health_facility_district ON health_facility(district_id);
CREATE INDEX IF NOT EXISTS idx_health_facility_chiefdom ON health_facility(chiefdom_id);
CREATE INDEX IF NOT EXISTS idx_health_facility_country ON health_facility(country_id);
CREATE INDEX IF NOT EXISTS idx_health_facility_tenant ON health_facility(tenant_id);
CREATE INDEX IF NOT EXISTS idx_health_facility_active ON health_facility(is_active, is_deleted);
CREATE INDEX IF NOT EXISTS idx_health_facility_fhir_id ON health_facility(fhir_id);

CREATE INDEX IF NOT EXISTS idx_district_country ON district(country_id);
CREATE INDEX IF NOT EXISTS idx_district_tenant ON district(tenant_id);
CREATE INDEX IF NOT EXISTS idx_district_active ON district(is_active, is_deleted);

CREATE INDEX IF NOT EXISTS idx_chiefdom_country ON chiefdom(country_id);
CREATE INDEX IF NOT EXISTS idx_chiefdom_district ON chiefdom(district_id);
CREATE INDEX IF NOT EXISTS idx_chiefdom_tenant ON chiefdom(tenant_id);
CREATE INDEX IF NOT EXISTS idx_chiefdom_active ON chiefdom(is_active, is_deleted);

-- Explicit tenant_id filters in WorkflowCustomizationRepository / CountryCustomizationRepository
CREATE INDEX IF NOT EXISTS idx_workflow_customization_tenant ON workflow_customization(tenant_id);
CREATE INDEX IF NOT EXISTS idx_workflow_customization_active ON workflow_customization(is_active, is_deleted);
CREATE INDEX IF NOT EXISTS idx_country_customization_tenant ON country_customization(tenant_id);
CREATE INDEX IF NOT EXISTS idx_country_customization_active ON country_customization(is_active, is_deleted);

-- Expression indexes matching LOWER(column) LIKE search predicates on admin screens.
-- Leading-wildcard LIKE still cannot use these alone; they help equality/prefix and
-- keep the planner from wrapping a bare column when LOWER() is present.
CREATE INDEX IF NOT EXISTS idx_user_first_name_lower ON "user" (LOWER(first_name));
CREATE INDEX IF NOT EXISTS idx_user_last_name_lower ON "user" (LOWER(last_name));
CREATE INDEX IF NOT EXISTS idx_user_username_lower ON "user" (LOWER(username));
-- email already has idx_user_email_unique on LOWER(email) (V2026_03_12_003)
CREATE INDEX IF NOT EXISTS idx_village_name_lower ON village (LOWER(name));
CREATE INDEX IF NOT EXISTS idx_health_facility_name_lower ON health_facility (LOWER(name));
