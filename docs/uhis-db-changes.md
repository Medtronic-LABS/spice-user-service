## UHIS - Bangladesh - DB Changes

### Overview
This document tracks the database seed/master-data changes added to support **UHIS6** requirements for the **Bangladesh – Community** app type.

### Flyway migrations added (user-service)
- **Path**: `user-service/user-service/src/main/resources/db/migration/`
- **Migrations**:
  - `V2026_02_04_000__UHIS6_BD_COMMUNITY_MASTER_DATA.sql` (from base branch)
  - `V2026_02_04_001__ADD_COUNTRY_ID_TO_HEALTH_FACILITY_TYPE.sql` (feature/uhis-34)
  - `V2026_02_04_002__MENU_COUNTRY_ID_SET_NULL.sql` (feature/uhis-34)
  - `V2026_02_04_003__SET_COUNTRY_ID_FOR_BD_HF_TYPES.sql` (feature/uhis-34)
  - `V2026_02_05_173434__CREATE_SUB_VILLAGE_TABLE.sql` (feature/uhis-41)
  - `V2026_02_06_001__ADD_EMAIL_IN_USER_ADD_NX_VISIT_IN_RX_BUDDY.sql`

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
