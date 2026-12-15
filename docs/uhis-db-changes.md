## UHIS - Bangladesh - DB Changes

### Overview
This document tracks the database seed/master-data changes added to support **UHIS6** requirements for the **Bangladesh – Community** app type.

### Flyway migrations added (user-service)
- **Path**: `user-service/user-service/src/main/resources/db/migration/`
- **Migrations**:
  - `V2026_08_18_001__ADD_LOCATION_CODE_PARENT_UNIQUE.sql` (UHIS-1872: partial unique indexes on location `(code, parent)`, including division `(code, country_id)`). **Must ship with spice-service `feature/uhis-1875`.** Same window: inventory → this Flyway → spice-service jar. **Pre-deploy:** [`docs/sql/V2026_08_18_001_location_code_parent_predeploy_inventory.sql`](sql/V2026_08_18_001_location_code_parent_predeploy_inventory.sql); rollout [`docs/LOCATION_CODE_PARENT_UNIQUE_ROLLOUT.md`](LOCATION_CODE_PARENT_UNIQUE_ROLLOUT.md). Indexes without upsert → admin raw DB / INVALID_FILE; upsert without indexes → duplicates still insert.
  - `V2026_08_07_001__ADD_DISTRICT_CODE_CONSTRAINTS.sql` (UHIS-1882/1892: district.code NOT NULL + numeric CHECK + unique CAST for FHIR partition_id). **Pre-deploy:** run read-only inventory [`docs/sql/V2026_08_07_001_district_code_predeploy_inventory.sql`](sql/V2026_08_07_001_district_code_predeploy_inventory.sql); rollout/owners [`docs/DISTRICT_CODE_CONSTRAINTS_ROLLOUT.md`](DISTRICT_CODE_CONSTRAINTS_ROLLOUT.md). Flyway abort on dirty data is intentional.
  - `V2026_02_04_000__UHIS6_BD_COMMUNITY_MASTER_DATA.sql` (from base branch)
  - `V2026_02_04_001__ADD_COUNTRY_ID_TO_HEALTH_FACILITY_TYPE.sql` (feature/uhis-34)
  - `V2026_02_04_002__MENU_COUNTRY_ID_SET_NULL.sql` (feature/uhis-34)
  - `V2026_02_04_003__SET_COUNTRY_ID_FOR_BD_HF_TYPES.sql` (feature/uhis-34)
  - `V2026_02_05_173434__CREATE_SUB_VILLAGE_TABLE.sql` (feature/uhis-41)
  - `V2026_02_06_001__ADD_EMAIL_IN_USER_ADD_NX_VISIT_IN_RX_BUDDY.sql`
  - `V2026_02_10_001__CREATE_SHASTHYA_SHEBIKA_TABLE.sql` (Shasthya Shebika SS assignment)
  - `V2026_02_10_002__CREATE_SS_SUB_VILLAGE_TABLE.sql` (Shasthya Shebika SS assignment)
  - `V2026_02_10_003__INSERT_SS_PREFIX_METADATA.sql` (Shasthya Shebika SS assignment)
  - `V2026_02_10_004__INSERT_SHASTIYA_KORMI_ROLE.sql` (Shasthya Shebika SS assignment)
  - `V2026_02_10_005__INSERT_SS_API_ROLE_PERMISSIONS.sql` (Shasthya Shebika SS assignment)
  - `V2026_02_17_001__ADD_SK_CHW__ROLES_TO_API_ROLE_PERMISSIONS.sql` (UHIS-104: Add CHW & SHASTIYA_KORMI roles to API permissions)
  - `V2026_02_17_002__FIX_APP_VERSION_METHOD_AND_ADD_ROLES_TO_SLASH_API.sql` (Fix app-version method & add roles to `/` API)

  - `V2026_02_18_000__INSERT_COUNTRY_ROLE_BANGLADESH_CHW.sql` (Bangladesh country-role mapping)
  - `V2026_12_01_000__CREATE_SIMPLEAPP_INTEGRATION_TABLES.sql` (UHIS-3461, UHIS ↔ SimpleApp integration: every integration table in its final form (10 tables) - outbox, patient and facility identity maps (the facility map carries the manual SimpleApp registration status `FAILURE` / `SUCCESS`), district gate and migration cutoff (`uhis_simpleapp_district`), backfill runs, SPICE patient link and SPICE facility link runs/rows, and `uhis_integration_capture_state` (how far simple-app-service's sweep of fhir-server's database got). No audit tables: gate/cutoff changes, facility mapping and registration changes and manual outbox reprocessing are written to the shared `audit_log` (entities `SimpleAppDistrict`, `SimpleAppFacilityIdentityMap`, `IntegrationOutbox`); patient mapping changes are not audited. simple-app-service (which now holds the whole integration; fhir-server has no SimpleApp code) connects with `DATABASE_URL` / `DATABASE_USERNAME` / `DATABASE_PASSWORD` (the user-service database) and never migrates it. Rollback statements in the header.)
  - `V2026_12_01_001__ADD_SIMPLEAPP_INTEGRATION_API_PERMISSIONS.sql` (UHIS-3461: SUPER_ADMIN permissions for admin-service's `/simpleapp-integration/...` operator APIs - district gates, backfills, SPICE links, SPICE facilities, unmapped facility export, facility SimpleApp registration.)
  - 
  - `V2026_03_14_001__CREATE_DIVISION_TABLE.sql` (Division entity: level between Country and District (e.g. Bangladesh Divisions)
  - `V2026_03_14_002__ADD_DISTRICT_DIVISION_FK.sql` (division_id to district for Division entity and supports backward compatibility)

  - **Branch, Area Manager & Divisional Manager (Phase 1 – UC-11, UC-12):**
  - `V2026_03_03_001__CREATE_BRANCH_TABLE.sql` (Branch table; no Division in scope)
  - `V2026_03_03_002__CREATE_USER_BRANCH_TABLE.sql` (User–branch junction: SK, PO, FO, AM, DM)
  - `V2026_03_03_003__CREATE_USER_DISTRICT_TABLE.sql` (User–district junction: Divisional Manager only)
  - `V2026_03_03_004__INSERT_AM_DM_PO_FO_ROLES.sql` (AREA_MANAGER, DIVISIONAL_MANAGER, PO, FO roles)
  - `V2026_03_03_005__INSERT_BRANCH_AM_DM_API_PERMISSIONS.sql` (Branch CRUD/list + update-branches, update-districts)
  - `V2026_03_03_006__CREATE_USER_CHIEFDOM_TABLE.sql` (User–chiefdom/upazila junction: Area Manager only)
  - `V2026_03_03_007__INSERT_USER_UPDATE_UPAZILAS_PERMISSION.sql` (POST /user/update-upazilas for AM)
  - `V2026_04_15_001__SYNC_CHILD_ILLNESS_TYPE_SYMPTOM.sql` (Sync childIllnessType symptoms & Bengali localizations)
  - `V2026_04_15_002__SEED_HOUSEHOLD_CONSENT_FORMS.sql` (Upsert household consent payloads with dynamic placeholders)
  - `V2026_04_16_001__SYNC_CHILD_ILLNESS_TYPE_OTHER_SYMPTOM.sql` (Add `Other` childIllnessType symptom with Bengali localization)
  - `V2026_04_17_001__UPDATE_HOUSEHOLD_CONSENT_FORMS.sql` (Update household consent text content and remove parentheses around CHW name placeholder)
  - `V2026_05_04_001__UPDATE_SHASTIYA_KORMI_MENU_VALUES_ADD_MY_PATIENTS.sql` (Add `My patients` menu option for SK role)

### Migration Details

#### V2026_02_04_000__UHIS6_BD_COMMUNITY_MASTER_DATA.sql
**Data inserted:**
- **`public.culture`**
  - Inserted `id = 3` with:
    - `name = 'Bangla'`
    - `code = 'bg'`
    - `app_types = '{COMMUNITY}'`

- **`public.health_facility_type`**
  - Inserted `id = 4` with `name = 'Community Clinic'`, `app_types = '{COMMUNITY}'`
  - Inserted `id = 5` with `name = 'Upazila Health Complex'`, `app_types = '{COMMUNITY}'`

#### V2026_02_04_001__ADD_COUNTRY_ID_TO_HEALTH_FACILITY_TYPE.sql
**Schema changes:**
  - Added `country_id` column (BIGINT) to `public.health_facility_type` table
  - Added foreign key constraint `fk_health_facility_type_country_id` referencing `public.country(id)`
  - Uses `IF NOT EXISTS` checks to ensure idempotency

#### V2026_02_04_002__MENU_COUNTRY_ID_SET_NULL.sql
**Data updates:**
  - Resets `country_id` to `NULL` for all existing records in `public.menu` table
  - Safe to run multiple times (idempotent)
  - Removes existing country assignments while maintaining the foreign key constraint

#### V2026_02_04_003__SET_COUNTRY_ID_FOR_BD_HF_TYPES.sql
**Data updates:**
  - Sets `country_id = 2` (Bangladesh) for health facility types with `id IN (4, 5)`
    - `id = 4`: Community Clinic
    - `id = 5`: Upazila Health Complex
  - Only updates records where `country_id IS NULL` or `country_id <> 2`
  - Includes safety check to ensure country with `id = 2` exists before updating

#### V2026_02_05_173434__CREATE_SUB_VILLAGE_TABLE.sql
**Schema changes:**
  - Created new `public.sub_village` table to support sub-village functionality
  - **Table structure:**
    - `id` (SERIAL PRIMARY KEY) - Auto-increment primary key
    - `name` (VARCHAR) - Sub village name
    - `code` (VARCHAR) - Sub village code (optional, can be auto-generated)
    - `type` (VARCHAR) - Sub village type (inherited from parent village)
    - `village_id` (BIGINT, FK) - Foreign key to `village(id)` (parent village reference)
    - `country_id` (BIGINT, FK) - Foreign key to `country(id)`
    - `district_id` (BIGINT, FK) - Foreign key to `district(id)`
    - `chiefdom_id` (BIGINT, FK) - Foreign key to `chiefdom(id)`
    - `tenant_id` (BIGINT) - Tenant identifier
    - `created_by` (BIGINT) - Creator user ID
    - `updated_by` (BIGINT) - Last updater user ID
    - `created_at` (TIMESTAMP WITH TIME ZONE) - Creation timestamp (default: CURRENT_TIMESTAMP)
    - `updated_at` (TIMESTAMP WITH TIME ZONE) - Last update timestamp (default: CURRENT_TIMESTAMP)
    - `is_active` (BOOLEAN) - Active status flag (default: true)
    - `is_deleted` (BOOLEAN) - Soft delete flag (default: false)
  - **Key features:**
    - Maintains hierarchical relationships (country → district → chiefdom → village → sub_village)
    - Supports multi-tenancy through `tenant_id`
    - Includes audit fields (`created_by`, `updated_by`, `created_at`, `updated_at`)
    - Supports soft delete through `is_deleted` flag
    - Note: Does NOT include `health_facility_id`, `member_sequence`, or `household_sequence` columns

#### V2026_02_06_001__ADD_EMAIL_IN_USER_ADD_NX_VISIT_IN_RX_BUDDY.sql
**Schema changes:**
  - **`public.user` table:**
    - Added `email` column (VARCHAR(255)) to store user email addresses
    - Uses `IF NOT EXISTS` check to ensure idempotency
    - Allows NULL values (optional field)
  - **`public.rx_buddy_follow_up` table:**
    - Added `next_visit_date` column (TIMESTAMP WITH TIME ZONE) to track scheduled next visit dates
    - Uses `IF NOT EXISTS` check to ensure idempotency
    - Allows NULL values (optional field)
  - **Purpose:**
    - Enables email-based user identification and communication
    - Supports scheduling and tracking of follow-up visits for Rx Buddy patients

#### V2026_02_10_001__CREATE_SHASTHYA_SHEBIKA_TABLE.sql
**Schema changes:**
  - Created new `public.shasthya_shebika` table to support Shasthya Shebika (SS) management
  - **Table structure:**
    - `id` (SERIAL PRIMARY KEY) - Auto-increment primary key
    - `name` (VARCHAR NOT NULL) - SS name
    - `phone_number` (VARCHAR) - SS phone number (optional)
    - `ss_id` (VARCHAR NOT NULL) - SS identifier (SS01, SS02, etc. from metadata)
    - `shasthya_kormi_id` (BIGINT NOT NULL, FK) - Foreign key to `user(id)` - the Shastiya Kormi (SK) user who manages this SS
    - `tenant_id` (BIGINT) - Tenant identifier
    - `created_by` (BIGINT NOT NULL) - Creator user ID
    - `updated_by` (BIGINT NOT NULL) - Last updater user ID
    - `created_at` (TIMESTAMP WITH TIME ZONE) - Creation timestamp (default: CURRENT_TIMESTAMP)
    - `updated_at` (TIMESTAMP WITH TIME ZONE) - Last update timestamp (default: CURRENT_TIMESTAMP)
    - `is_active` (BOOLEAN) - Active status flag (default: true)
    - `is_deleted` (BOOLEAN) - Soft delete flag (default: false)
  - **Key features:**
    - SS are community health volunteers, NOT system users
    - Each SS is assigned to a Shastiya Kormi (SK) user
    - Partial unique index ensures same SS ID not assigned twice to same SK (for active records only)
    - Supports multi-tenancy through `tenant_id`
    - Includes audit fields and supports soft delete

#### V2026_02_10_002__CREATE_SS_SUB_VILLAGE_TABLE.sql
**Schema changes:**
  - Created new `public.ss_sub_village` junction table to manage SS and sub-village assignments
  - **Table structure:**
    - `id` (SERIAL PRIMARY KEY) - Auto-increment primary key
    - `shasthya_shebika_id` (BIGINT NOT NULL, FK) - Foreign key to `shasthya_shebika(id)`
    - `sub_village_id` (BIGINT NOT NULL, FK) - Foreign key to `sub_village(id)`
    - `tenant_id` (BIGINT) - Tenant identifier
    - `created_by` (BIGINT NOT NULL) - Creator user ID
    - `updated_by` (BIGINT NOT NULL) - Last updater user ID
    - `created_at` (TIMESTAMP WITH TIME ZONE) - Creation timestamp (default: CURRENT_TIMESTAMP)
    - `updated_at` (TIMESTAMP WITH TIME ZONE) - Last update timestamp (default: CURRENT_TIMESTAMP)
    - `is_active` (BOOLEAN) - Active status flag (default: true)
    - `is_deleted` (BOOLEAN) - Soft delete flag (default: false)
  - **Key features:**
    - Business rule: One SS can be assigned to multiple sub-villages, but each sub-village can only be assigned to one active SS
    - Partial unique index enforces one active SS per sub-village constraint
    - Supports multi-tenancy through `tenant_id`
    - Includes audit fields and supports soft delete

#### V2026_02_10_003__INSERT_SS_PREFIX_METADATA.sql
**Data inserted:**
  - **`public.meta` table:**
    - Inserted SS ID prefix metadata values (SS01 to SS50) with:
      - `name` = 'SS01', 'SS02', ..., 'SS50'
      - `display_order` = 1, 2, ..., 50
      - `type` = 'Shasthya Shebika Prefix'
      - `created_by` = 1, `updated_by` = 1
    - Uses `ON CONFLICT DO NOTHING` to ensure idempotency
  - **Purpose:**
    - Provides SS ID prefix values (SS01-SS50) for SS assignment in the SS management UI
    - Format is SS01-SS50 (with leading zero) as per requirement

#### V2026_02_10_004__INSERT_SHASTIYA_KORMI_ROLE.sql
**Data inserted:**
  - **`public.role` table:**
    - Inserted `SHASTIYA_KORMI` role with:
      - `name` = 'SHASTIYA_KORMI'
      - `level` = 40 (mobile user level)
      - `display_name` = 'Shastiya Kormi'
      - `suite_access_name` = 'mob' (mobile access)
      - `group_name` = 'SPICE'
      - `is_active` = true
      - `is_deleted` = false
      - `app_types` = '{COMMUNITY}'
      - `created_by` = 1, `updated_by` = 1
    - Uses `WHERE NOT EXISTS` check to ensure idempotency (avoids duplicates if role already exists)
  - **Purpose:**
    - Adds role for Shastiya Kormi (SK) users who manage Shasthya Shebika (SS) assignments
    - SK users can assign SS to sub-villages and manage SS data

#### V2026_02_10_005__INSERT_SS_API_ROLE_PERMISSIONS.sql
**Data inserted:**
  - **`public.api_role_permission` table:**
    - Inserted API role permissions for SS management endpoints:
      - `POST /shasthya-shebika/create` - Roles: `{SUPER_ADMIN}` - Service: `ADMIN_SERVICE`
      - `PUT /shasthya-shebika/update` - Roles: `{SUPER_ADMIN}` - Service: `ADMIN_SERVICE`
      - `PUT /shasthya-shebika/remove` - Roles: `{SUPER_ADMIN}` - Service: `ADMIN_SERVICE`
      - `POST /shasthya-shebika/by-shasthya-kormi-id` - Roles: `{SUPER_ADMIN,SHASTIYA_KORMI}` - Service: `ADMIN_SERVICE`
      - `GET /shasthya-shebika/{id}/sub-villages` - Roles: `{SUPER_ADMIN,SHASTIYA_KORMI}` - Service: `ADMIN_SERVICE`
      - `GET /meta/get-ss-prefix` - Roles: `{SUPER_ADMIN,SHASTIYA_KORMI}` - Service: `SPICE_SERVICE`
    - All entries have `type` = 'API_PERMISSION'
  - **Purpose:**
    - Controls access to SS management endpoints
    - SUPER_ADMIN has full access to all SS management operations
    - SHASTIYA_KORMI can view SS assigned to them and get SS prefix metadata
#### V2026_03_05_001_ADD_MENU_FOR_SK_.sql
**Data inserted:**
  - **`public.menu` table:**
    - Inserted API role permissions for SS management endpoints:
      - Inserted menu configuration for role SHASTIYA_KORMI for country_id = 2.
  - **Condition**
    - The script inserts the record only if a menu     entry does not already exist for: role_name = 'SHASTIYA_KORMI' and country_id = 2
  - **Purpose:**
    - Provides the Community App menu configuration for the SHASTIYA_KORMI role.
    - Enables navigation for: Household management Viewing and managing assigned patients.
    - Ensures idempotent deployment, preventing duplicate menu entries during repeated migrations or environment setups.

#### V2026_02_18_000__INSERT_COUNTRY_ROLE_BANGLADESH_CHW.sql
**Data inserted:**
  - **`public.country_role` table:**
    - Inserted entry mapping "Bangladesh" (country_id) to "CHW" (role_id)
    - `display_name` = 'SHASTIYA_KORMI'
    - `created_by` = 1, `updated_by` = 1
    - Uses subqueries to fetch IDs based on name for robustness
    - Includes `WHERE NOT EXISTS` check to ensure idempotency
#### V2026_02_17_001__ADD_SK_CHW__ROLES_TO_API_ROLE_PERMISSIONS.sql
**Data changes (idempotent):**
  - **`public.api_role_permission` table:**
    - **Step 1 – INSERT missing APIs:** For any API (from the list below) that does not yet have a row in the table, inserts a new `API_PERMISSION` entry with roles `{CHW,SHASTIYA_KORMI}`, defaulting HTTP method to `POST` (with `GET`/`PUT` where contextually appropriate).
    - **Step 2 – UPDATE existing APIs to add `CHW`:** Appends `CHW` to the `roles` array on all matching rows where it is not already present.
    - **Step 3 – UPDATE existing APIs to add `SHASTIYA_KORMI`:** Appends `SHASTIYA_KORMI` to the `roles` array on all matching rows where it is not already present.
  - **Idempotency guarantees:**
    - `WHERE NOT EXISTS` prevents duplicate inserts
    - `NOT ('ROLE' = ANY(roles))` prevents duplicate role entries in existing arrays
    - No deletions or overwrites of existing data
  - **APIs covered (~165 unique endpoints across 6 services):**
    - `AUTH_SERVICE` – `/session`
    - `SPICE_SERVICE` – 145 endpoints covering static-data, patient, medical-review, screening, assessment, prescription-request, investigation, household, follow-up, immunisation, community-profile, mentalhealth, HIV, TB, family-planning, bplog, glucoselog, patient-transfer, devicedetails, report, and patient-nutrition-lifestyle
    - `OFFLINE_SERVICE` – `/offline-sync/create`, `/offline-sync/status`, `/offline-sync/fetch-synced-data`, `/offline-sync/upload-signatures`
    - `ADMIN_SERVICE` – `/medication/search`, `/medication/list-by-group`, `/healthfacilities-by-district-id`, `/lab-test-customization/list`, `/terms-and-conditions/details`, `/country/healthfacility-list`
    - `USER_SERVICE` – `/user/users-by-tenant-id`, `/user/peer-supervisor/linked-chw`, `/user/preferences`, `/user/preferences/save`, `/user/forgot-password/{email}/{client}`, `/user/verify-token/{token}`, `/user/reset-password/{token}`, `/user/terms-and-conditions/update`, `/user/role-user-list`, `/user/update-culture`, `/user/support`
    - `NOTIFICATION_SERVICE` – `/inapp-notification/list`, `/inapp-notification/clear`
  - **Purpose:**
    - Grants `CHW` (Community Health Worker) and `SHASTIYA_KORMI` roles access to all community-app APIs
    - Ensures both roles can use the Bangladesh Community app workflows end-to-end (patient management, medical reviews, screenings, prescriptions, investigations, follow-ups, etc.)

#### V2026_02_17_002__FIX_APP_VERSION_METHOD_AND_ADD_ROLES_TO_SLASH_API.sql
**Data fixes (idempotent):**
  - **`public.api_role_permission` table:**
    - **Fix 1 – `/static-data/app-version` method:** Updates the HTTP method from `GET` to `POST` for the `/static-data/app-version` API. The previous migration (`V2026_02_17_001`) incorrectly inserted this endpoint as a GET; it is actually a POST API.
    - **Fix 2 – Add `SHASTIYA_KORMI` to `api = '/'` rows:** Appends `SHASTIYA_KORMI` to the `roles` array on all rows where `api = '/'` and the role is not already present.
    - **Fix 3 – Add `REGION_ADMIN` to `api = '/'` rows:** Appends `REGION_ADMIN` to the `roles` array on all rows where `api = '/'` and the role is not already present.
  - **Idempotency guarantees:**
    - Method update only targets rows where method is still `GET` (no-op if already fixed)
    - `NOT ('ROLE' = ANY(roles))` prevents duplicate role entries in existing arrays
  - **Purpose:**
    - Corrects the HTTP method for the app-version endpoint so it matches the actual POST API definition
    - Grants `SHASTIYA_KORMI` and `REGION_ADMIN` roles access to the root (`/`) API permissions, ensuring these roles are included in the base permission set

#### V2026_03_14_001__CREATE_DIVISION_TABLE.sql
**Schema changes:**
  - Created new `public.division` table to represent the administrative level between country and district (e.g. Bangladesh divisions).
  - **Table structure (high-level):**
    - Primary key `id`
    - Core attributes such as `name` and `code`
    - Geographic linkage to `country_id`
    - Standard tenant/audit columns (`tenant_id`, `created_by`, `updated_by`, `created_at`, `updated_at`) and soft-delete flags (`is_active`, `is_deleted`) consistent with other master-data tables.
  - Indexes/constraints added to support lookups by country and basic uniqueness on code within a tenant (where defined in the SQL).
  - Uses `IF NOT EXISTS` checks where applicable to keep the migration idempotent.
  - **Purpose:**
    - Introduces a reusable Division entity so reporting hierarchies and location assignments can distinguish the level between country and district (e.g. Dhaka Division in Bangladesh).

#### V2026_03_14_002__ADD_DISTRICT_DIVISION_FK.sql
**Schema changes:**
  - Updated `public.district` table to add a nullable `division_id` column (BIGINT) referencing `public.division(id)`.
  - Added foreign key constraint to maintain referential integrity between districts and divisions.
  - Added supporting indexes on `division_id` (and, where applicable, composite indexes with `tenant_id` / `is_active` / `is_deleted`) to keep common queries performant.
  - Designed to be backward compatible:
    - Existing districts remain valid even if `division_id` is NULL.
    - Does not drop or change existing country/district relationships.
  - Uses conditional `ALTER TABLE` logic so re-running the migration is a no-op if the column/constraint already exists.
  - **Purpose:**
    - Links districts to the new Division entity while ensuring existing data and application flows continue to work during rollout.

---

### Branch, Area Manager & Divisional Manager (Phase 1 – UC-11, UC-12)

#### V2026_03_03_001__CREATE_BRANCH_TABLE.sql
**Schema changes:**
  - Created new `public.branch` table for reporting hierarchy (Branch below Region).
  - **Table structure:**
    - `id` (SERIAL PRIMARY KEY), `name` (VARCHAR NOT NULL), `code` (VARCHAR NOT NULL), `current_account_code` (VARCHAR NOT NULL)
    - `district_id` (BIGINT NOT NULL, FK to `district(id)`), `chiefdom_id` (BIGINT, FK to `chiefdom(id)`)
    - `sk_position_count`, `ss_position_count`, `po_position_count`, `fo_position_count` (INT, default 0)
    - `tenant_id`, `created_by`, `updated_by`, `created_at`, `updated_at`, `is_active`, `is_deleted`
    - Unique constraint `branch_code_tenant_unique` on `(code, tenant_id)`
  - **Note:** Division is out of scope; no `division_id` column. Indexes on `district_id`, `chiefdom_id`, `is_active`/`is_deleted`, `tenant_id`.

#### V2026_03_03_002__CREATE_USER_BRANCH_TABLE.sql
**Schema changes:**
  - Created new `public.user_branch` junction table.
  - **Table structure:** `id` (SERIAL PRIMARY KEY), `user_id` (BIGINT NOT NULL, FK to `user(id)`), `branch_id` (BIGINT NOT NULL, FK to `branch(id)`), tenant/audit columns, `is_active`, `is_deleted`.
  - Unique constraint `user_branch_unique` on `(user_id, branch_id)`. Indexes on `user_id`, `branch_id`, active/deleted.
  - **Purpose:** Tags users (SK, PO, FO, Area Manager, Divisional Manager) to one or more branches.

#### V2026_03_03_003__CREATE_USER_DISTRICT_TABLE.sql
**Schema changes:**
  - Created new `public.user_district` junction table.
  - **Table structure:** `id` (SERIAL PRIMARY KEY), `user_id` (BIGINT NOT NULL, FK to `user(id)`), `district_id` (BIGINT NOT NULL, FK to `district(id)`), tenant/audit columns, `is_active`, `is_deleted`.
  - Unique constraint `user_district_unique` on `(user_id, district_id)`. Indexes on `user_id`, `district_id`, active/deleted.
  - **Purpose:** Assigns **Divisional Manager** to multiple districts; scope is district-level only.

#### V2026_03_03_004__INSERT_AM_DM_PO_FO_ROLES.sql
**Data inserted:**
  - **`public.role` table:** Inserted four roles (idempotent via `WHERE NOT EXISTS`):
    - `AREA_MANAGER` – level 15, display_name 'Area Manager', suite_access 'web', group 'SPICE', `app_types` = '{COMMUNITY}'
    - `DIVISIONAL_MANAGER` – level 12, display_name 'Divisional Manager', suite_access 'web', group 'SPICE', `app_types` = '{COMMUNITY}'
    - `PO` – level 40, display_name 'Program Organizer', suite_access 'mob', group 'SPICE', `app_types` = '{COMMUNITY}'
    - `FO` – level 40, display_name 'Field Organizer', suite_access 'mob', group 'SPICE', `app_types` = '{COMMUNITY}'

#### V2026_03_03_005__INSERT_BRANCH_AM_DM_API_PERMISSIONS.sql
**Data inserted:**
  - **`public.api_role_permission` table:** Inserted API permissions (all `type` = 'API_PERMISSION'):
    - Branch CRUD: `POST /branch/create`, `PUT /branch/update` (SUPER_ADMIN); `POST /branch/list`, `GET /branch/{id}` (SUPER_ADMIN, AREA_MANAGER, DIVISIONAL_MANAGER); `POST /branch/list-by-user` (SUPER_ADMIN, AREA_MANAGER, DIVISIONAL_MANAGER) – ADMIN_SERVICE.
    - User assignment: `POST /user/update-branches`, `POST /user/update-districts` (SUPER_ADMIN) – USER_SERVICE.

#### V2026_03_03_006__CREATE_USER_CHIEFDOM_TABLE.sql
**Schema changes:**
  - Created new `public.user_chiefdom` junction table.
  - **Table structure:** `id` (SERIAL PRIMARY KEY), `user_id` (BIGINT NOT NULL, FK to `user(id)`), `chiefdom_id` (BIGINT NOT NULL, FK to `chiefdom(id)`), tenant/audit columns, `is_active`, `is_deleted`.
  - Unique constraint `user_chiefdom_unique` on `(user_id, chiefdom_id)`. Indexes on `user_id`, `chiefdom_id`, active/deleted.
  - **Purpose:** Assigns **Area Manager** to multiple upazilas (chiefdoms); these upazilas can be from multiple districts. Scope is upazila-level.

#### V2026_03_03_007__INSERT_USER_UPDATE_UPAZILAS_PERMISSION.sql
**Data inserted:**
  - **`public.api_role_permission` table:** Inserted one API permission:
    - `POST /user/update-upazilas` – Roles: `{SUPER_ADMIN}` – Service: `USER_SERVICE` – type: 'API_PERMISSION'.
  - **Purpose:** Allows SUPER_ADMIN to set a user’s upazilas (chiefdom IDs) for Area Manager assignment.

#### V2026_04_15_001__SYNC_CHILD_ILLNESS_TYPE_SYMPTOM.sql
**Data updates:**
  - **`public.symptom` table:**
    - UPSERTs 13 specific symptoms belonging to the `childIllnessType` type.
    - Supplies localized Bengali strings under `display_values` (e.g. `{"bn": "ডায়রিয়া"}`).
    - Built as an idempotent block using an `INSERT ... ON CONFLICT DO UPDATE` approach fed by a temporary `COPY` block.
  - **Purpose:**
    - Extracts these highly specific symptoms from the larger base files so they can be securely and repeatably updated independently.

#### V2026_04_15_002__SEED_HOUSEHOLD_CONSENT_FORMS.sql
**Data updates:**
  - **`public.country_customization` table:**
    - Seeds `household` (English) and `householdCulture` (Bengali) consent text directly targeting the `Consent_form` category.
    - Introduces the dynamic `(##LOGGEDIN_USER_NAME##)` placeholder to ensure that the worker's name correctly populates within the app interface.
    - Uses a combination of a Common Table Expression (CTE) `UPDATE` and a trailing `INSERT ... WHERE NOT EXISTS` to functionally upsert data on subsequent environments gracefully combined with the specific data payloads.
  - **Purpose:**
    - Properly provisions the legal consent paragraphs and checkboxes used across household registration forms within Bangladesh operations.

#### V2026_04_16_001__SYNC_CHILD_ILLNESS_TYPE_OTHER_SYMPTOM.sql
**Data updates:**
  - **`public.symptom` table:**
    - UPSERTs one additional `childIllnessType` symptom with `id = 320`.
    - Seeds `name = 'Other'`, `value = 'other'`, and Bengali localization `{"bn": "অন্যান্য"}`.
    - Assigns `display_order = 11` and scopes the row to `app_types = '{COMMUNITY}'`.
    - Uses the same temp-table + `COPY` + `INSERT ... ON CONFLICT DO UPDATE` pattern as the prior child illness type sync migration.
  - **Purpose:**
    - Adds an explicit `Other` option to the `childIllnessType` symptom set while keeping the seed idempotent and localized for Bangladesh community workflows.

#### V2026_04_17_001__UPDATE_HOUSEHOLD_CONSENT_FORMS.sql
**Data updates:**
  - **`public.country_customization` table:**
    - Updates `household` (English) and `householdCulture` (Bengali) consent text for category `Consent_form`.
    - Keeps the worker-name placeholder as `##LOGGEDIN_USER_NAME##` and removes surrounding parentheses from the rendered template.
    - Removes member-name and member-age placeholder questions from the prior copy and uses the new consent wording.
    - Uses a CTE-based update + conditional insert pattern to remain idempotent across environments.
  - **Purpose:**
    - Applies the revised legal/consent language requested for Bangladesh household registration while preserving dynamic CHW name injection in both language variants.

#### V2026_05_04_001__UPDATE_SHASTIYA_KORMI_MENU_VALUES_ADD_MY_PATIENTS.sql 
**Data updates:**
  - **`public.menu` table:**
    - Adds MY PATIENTS menu option for SK role.
