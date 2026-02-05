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


