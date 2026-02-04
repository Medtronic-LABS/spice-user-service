## UHIS6 – BD (Community) DB changes

### Overview
This document tracks the database seed/master-data changes added to support **UHIS6** requirements for the **Bangladesh – Community** app type.

### Flyway migration added (user-service)
- **Path**: `user-service/user-service/src/main/resources/db/migration/`
- **Migration**: `V2026_02_04_000__UHIS6_BD_COMMUNITY_MASTER_DATA.sql`

### Data inserted
- **`public.culture`**
  - Inserted `id = 3` with:
    - `name = 'Bangla'`
    - `code = 'bg'`
    - `app_types = '{COMMUNITY}'`

- **`public.health_facility_type`**
  - Inserted `id = 4` with `name = 'Community Clinic'`, `app_types = '{COMMUNITY}'`
  - Inserted `id = 5` with `name = 'Upazila Health Complex'`, `app_types = '{COMMUNITY}'`


