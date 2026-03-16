# Division Entity and Region Upload – Implementation Design Document

## Document Overview

**Version**: 1.0  
**Date**: March 14, 2026  
**Status**: Draft  
**Scope**: DB changes; region-details upload/download feature; and region-details list/search API (searchTerm filter by division) to support Division entity  
**References**:
- [SPICE_ARCHITECTURE_OVERVIEW.md](../../SPICE_ARCHITECTURE_OVERVIEW.md)
- [BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md](BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md)

---

## Table of Contents

1. [Executive Summary](#executive-summary)
2. [Current State](#current-state)
3. [Entities with Organization Table Data](#entities-with-organization-table-data)
4. [Requirements](#requirements)
5. [Database Schema Design](#database-schema-design)
6. [Entity and DTO Design](#entity-and-dto-design)
7. [Region Upload/Download Changes](#region-uploaddownload-changes)
8. [Repository and Query Changes](#repository-and-query-changes)
9. [Constants and Display Values](#constants-and-display-values)
10. [Implementation Phases](#implementation-phases)
11. [Out of Scope / Future Work](#out-of-scope--future-work)
12. [Appendix](#appendix)

---

## Executive Summary

This document describes the design to introduce a **Division** entity in the UHIS application. One division is associated with **multiple districts**. The hierarchy becomes:

**Country → Division → District → Upazila (Chiefdom) → Union (Village) → Village (Sub-Village)**

The scope of this design is:

1. **Database changes**: New `division` table; add `division_id` to `district` table.
2. **Region-details upload feature**: Support new Excel columns **Division** and **Division code** in `admin-service/region-details/upload-file`.
3. **Region-details download feature**: Include Division and Division code in the exported Excel template and data.
4. **Region-details list/search API**: Extend `POST /admin-service/region-details` so that the **searchTerm** in the request payload filters by division name and division code in the same way as it does for district, upazila (chiefdom), union (village), and village (sub_village). No new payload fields; the existing searchTerm applies to division as well.

**New upload Excel columns (community hierarchy):**

| Order | Column (logical)   | Example header (e.g. Bangladesh) |
|-------|--------------------|----------------------------------|
| 1     | country            | Country                           |
| 2     | country code       | Country code                      |
| 3     | **division**       | **Division**                      |
| 4     | **division code**  | **Division code**                 |
| 5     | district           | District                          |
| 6     | district code      | District code                     |
| 7     | chiefdom           | Upazila                           |
| 8     | chiefdom code      | Upazila code                      |
| 9     | village            | Union                             |
| 10    | village code       | Union code                        |
| 11    | subVillage        | Village                           |
| 12    | subVillage code   | Village code                      |

Design follows the same architecture and patterns as [BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md](BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md) and [SPICE_ARCHITECTURE_OVERVIEW.md](../../SPICE_ARCHITECTURE_OVERVIEW.md). Branch table can later add `division_id` (see BRANCH_AM_DM “Future: Division”); that is out of scope here.

---

## Current State

### Geographic Hierarchy (from SPICE_ARCHITECTURE_OVERVIEW and code)

- **Database**: `country` → `district` (country_id) → `chiefdom` (district_id) → `village` (chiefdom_id) → `sub_village` (village_id).
- **Display labels**: Country-level `displayValues` (e.g. for Bangladesh) map logical keys (region, district, chiefdom, village, subVillage) to labels (e.g. “Upazila”, “Union”, “Village”).
- **Upload API**: `POST /admin-service/region-details/upload-file` (spice-service, Admin Service). Implemented in `VillageServiceImpl.uploadRegionFile()`.
- **Download API**: `POST /admin-service/region-details/download-file`. Implemented in `VillageServiceImpl.downloadRegionFile()`.
- **Region-details list/search API**: `POST /admin-service/region-details` (DataController, DataService) accepts a payload (e.g. SearchRequestDTO) with `countryId`, `searchTerm`, and pagination. Implemented via `VillageRepository.getRegionDetailsByCountry(countryId, searchTerm, pageable)`. The **searchTerm** is applied to country name, district name, chiefdom name, village name, and sub_village name (partial match). Division is not currently included in the searchTerm filter.
- **Metadata for upload**: `VillageRepository.getRegionDetails()` / `getRegionDetails(countryId)` return rows with keys: countryId, countryName, districtId, districtName, chiefdomId, chiefdomName, villageId, villageName, subVillageId, subVillageName, subVillageCode, countryCode, districtCode, chiefdomCode, villageCode. No division.

### Key Code Locations (uhis_dev)

| Area              | Location |
|-------------------|----------|
| Upload/Download   | `spice-service/admin-service/.../VillageServiceImpl.java` |
| Repository query | `spice-service/admin-service/.../VillageRepository.java` (GET_REGION_DETAILS, GET_REGION_DETAILS_BY_COUNTRY, SELECTION_PARAMS) |
| Constants         | `spice-service/admin-service/AdminConstants.java` |
| District entity  | `common-service/.../entity/District.java` |
| Chiefdom entity  | `common-service/.../entity/Chiefdom.java` |
| Flyway migrations| `user-service/user-service/src/main/resources/db/migration/` |

### Entities with Organization Table Data

The **organization** table is used as a tenant/hierarchy layer: each row has `form_name`, `form_data_id` (ID of the entity in its own table), and `parent_organization_id`. Entity tables that participate have a **tenant_id** column storing `organization.id`. User–organization assignment and reporting use these links.

The following entities have **corresponding data in the organization table** (i.e. when the entity is created, an organization row is created and the entity’s `tenant_id` is set to that organization’s id):

| Entity            | Organization link | Where organization row is created | form_name (in organization) |
|-------------------|-------------------|------------------------------------|-----------------------------|
| **Country**       | Yes               | User Service: `OrganizationServiceImpl.createRegion()` | `Constants.FORM_NAME_COUNTRY` ("country") |
| **District**      | Yes               | Admin Service (spice-service): `VillageServiceImpl.handleRegion()` during region upload | `AdminConstants.KEY_DISTRICT_NAME` ("districtName") * |
| **Chiefdom**      | Yes               | Admin Service: `VillageServiceImpl.handleRegion()` during region upload | `AdminConstants.KEY_CHIEFDOM_NAME` ("chiefdomName") * |
| **Health Facility** | Yes             | User Service: `OrganizationServiceImpl` (e.g. createHealthFacility flow) | `Constants.FORM_NAME_HEALTH_FACILITY` ("healthfacility") |

\* User Service uses `Constants.FORM_NAME_DISTRICT` ("district") and `Constants.FORM_NAME_CHIEFDOM` ("chiefdom") when mapping user organization data; the upload flow uses the KEY_* constants. Both refer to the same entity type; `form_name` in stored organization rows from upload is "districtName" / "chiefdomName".

**Entities that do NOT create organization rows in current flows:**

| Entity       | tenant_id in DB | Organization row created? |
|--------------|-----------------|---------------------------|
| **Village**   | Yes (column exists) | No – `VillageServiceImpl.handleVillage()` only saves Village; no `createTenant` / `updateOrganization` call. |
| **Sub-village** | Yes          | No – no organization creation in `handleSubVillage()`. |
| **Branch**   | Yes             | No – Branch table has `tenant_id` but no organization creation in the Branch/AM/DM implementation; may be set elsewhere or reserved for future use. |

**Implication for Division:** To align with the existing pattern, **Division** should have corresponding organization table data when a division is created: create an organization row (e.g. `form_name` = "division" or `Constants.FORM_NAME_DIVISION`), set `organization.form_data_id` = division.id after save, and set `division.tenant_id` = organization.id. Parent of the new organization should be the country’s organization (same as District’s parent today). This keeps the hierarchy consistent for user/tenant resolution (e.g. UserRepository joins and future Division dropdowns).

---

## Requirements

- Add **Division** as a level between **Country** and **District**.
- One Division has many Districts; each District belongs to one Division.
- **Upload**: Excel must support columns (in order): country, country code, **Division**, **Division code**, District, District code, Upazila, Upazila code, Union, Union code, Village, Village code.
- **Download**: Template and data must include Division and Division code.
- **Backward compatibility**: Existing data (districts without division) can remain with `division_id` NULL until backfilled; upload logic should create/link divisions when Division columns are present and optionally support files without Division for legacy behaviour if required (can be scoped per country via display values).
- **Re-upload with Division**: If region data was previously uploaded **without** Division (or with blank division), districts may exist with `division_id` NULL. When the **same** region data is uploaded later **with** valid Division columns, the upload must **update** those existing district records to set `division_id` to the corresponding division (matched by country + district name/code), rather than creating duplicate districts. See [Re-upload with Division](#re-upload-with-division-update-existing-districts) below.
- **Region-details list/search API**: The existing `POST /admin-service/region-details` API accepts a payload (e.g. SearchRequestDTO) with `countryId`, `searchTerm`, and pagination. The **searchTerm** must filter results by division name and division code in the same way it does for district, chiefdom (upazila), village (union), and sub_village (village). No new request parameters; extend the existing search condition to include division.

---

## Database Schema Design

**Migration file naming**: Flyway pattern `V{YYYY}_{MM}_{DD}_{###}__{DESCRIPTION}.sql`  
**Location**: `user-service/user-service/src/main/resources/db/migration/`

### 1. Division Table

**Table Name**: `division`  
**Purpose**: Level between Country and District (e.g. Bangladesh Divisions).

**Migration**: e.g. `V2026_03_14_001__CREATE_DIVISION_TABLE.sql`

```sql
CREATE TABLE division (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  code VARCHAR(100),
  country_id BIGINT NOT NULL,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT division_country_fk FOREIGN KEY (country_id) REFERENCES country(id)
);

CREATE INDEX idx_division_country ON division(country_id);
CREATE INDEX idx_division_active ON division(is_active, is_deleted);
```

(Align with existing entity patterns: `TenantBaseEntity` typically uses `BIGSERIAL`/`Long` id; adjust if your base uses `SERIAL`.)

### 2. District – Division Link

**Migration**: e.g. `V2026_03_14_002__ADD_DISTRICT_DIVISION_FK.sql`

```sql
ALTER TABLE district ADD COLUMN division_id BIGINT;
ALTER TABLE district ADD CONSTRAINT district_division_fk
  FOREIGN KEY (division_id) REFERENCES division(id);
CREATE INDEX idx_district_division ON district(division_id);
```

- `division_id` nullable to allow existing districts to remain without a division until data is backfilled or re-uploaded.

### 3. Optional: Branch – Division Link (Future)

When Branch is updated to support Division (per BRANCH_AM_DM “Future: Division”):

```sql
-- Optional, later migration
ALTER TABLE branch ADD COLUMN division_id BIGINT;
ALTER TABLE branch ADD CONSTRAINT branch_division_fk
  FOREIGN KEY (division_id) REFERENCES division(id);
CREATE INDEX idx_branch_division ON branch(division_id);
```

Out of scope for **this** design’s initial DB + upload scope; included for reference only.

---

## Entity and DTO Design

### 1. Division Entity

**Location**: `common-service/.../model/entity/Division.java`

- Fields: `id`, `name`, `code`, `countryId`, `tenantId`, audit fields (`createdBy`, `updatedBy`, `createdAt`, `updatedAt`), `isActive`, `isDeleted`.
- Table name: from `TableConstants.TABLE_DIVISION`.
- Extend `TenantBaseEntity` (or same base as District/Chiefdom) for consistency.
- **Organization link**: Division should have corresponding organization row when created (see [Entities with Organization Table Data](#entities-with-organization-table-data)): create organization with `form_name` e.g. `Constants.FORM_NAME_DIVISION` ("division"), set `division.tenant_id` = organization.id, and after saving Division set `organization.form_data_id` = division.id. Parent organization = country’s organization (same as for District).

### 2. District Entity Update

**Location**: `common-service/.../model/entity/District.java`

- Add: `@Column(name = FieldConstants.DIVISION_ID) private Long divisionId;`
- Add constructor overload: `District(String name, String code, Long countryId, Long divisionId, Long tenantId)` (and optionally non-code variant) for use in upload when creating new districts.

### 3. Constants (common-service and admin-service)

- **TableConstants**: `TABLE_DIVISION = "division"`.
- **FieldConstants**: `DIVISION_ID = "division_id"` (if not already present).
- **AdminConstants** (admin-service):  
  `DIVISION`, `DIVISION_CODE`, `KEY_DIVISION_ID`, `KEY_DIVISION_NAME`, `KEY_DIVISION_CODE`, `KEY_HEADER_DIVISION`, `KEY_HEADER_DIVISION_CODE`, `DISPLAY_KEY_DIVISION`.

### 4. DTOs (if needed for Division list/CRUD later)

- **DivisionDTO**: id, name, code, countryId. (Optional for this scope; required when Division list API or Branch form Division dropdown is implemented per BRANCH_AM_DM.)

---

## Region Upload/Download Changes

### 1. Display Value Keys (Community Hierarchy)

**File**: `VillageServiceImpl.java`

- **Current**: `DISPLAY_VALUE_KEYS_COMMUNITY = { DISPLAY_KEY_REGION, DISPLAY_KEY_DISTRICT, DISPLAY_KEY_CHIEFDOM, DISPLAY_KEY_VILLAGE, DISPLAY_KEY_SUB_VILLAGE }`.
- **New**: Insert `DISPLAY_KEY_DIVISION` after `DISPLAY_KEY_REGION`:
  - `DISPLAY_VALUE_KEYS_COMMUNITY = { DISPLAY_KEY_REGION, DISPLAY_KEY_DIVISION, DISPLAY_KEY_DISTRICT, DISPLAY_KEY_CHIEFDOM, DISPLAY_KEY_VILLAGE, DISPLAY_KEY_SUB_VILLAGE }`.

This drives:
- Header validation (all required labels, including Division, must be present when country uses display values with Division).
- Building header label map for row parsing.

### 2. Header Label Map (Upload Row Reading)

**Method**: `buildHeaderLabelsFromDisplayValues(displayValues, isCommunity)`

- For community: add entries for `KEY_HEADER_DIVISION` and `KEY_HEADER_DIVISION_CODE` (from display value “division” singular and code, with fallback to `AdminConstants.DIVISION` and `AdminConstants.DIVISION_CODE`).

### 3. Metadata Maps (Upload)

**Method**: `setMetaData(...)`

- **Current maps**: country, countryDistrict, districtChiefdom, chiefdomVillage.
- **New**: Introduce **countryDivision** and **divisionDistrict** (same nested structure as countryDistrict / districtChiefdom).
- **Data source**: Extend the source of “region details” to include division. That implies:
  - Either extend `getRegionDetails()` / `getRegionDetails(countryId)` to join `division` and return `divisionId`, `divisionName`, `divisionCode`, and use that in `setMetaData` to build countryDivision and divisionDistrict,
  - Or add a separate query for division-level data and merge.
- In `setMetaData`, for each row:
  - Populate **countryDivision**: key by country name, value map division name → { id, code, parentTenantId (country tenant) }.
  - Populate **divisionDistrict**: key by division name, value map district name → { id, code, parentTenantId (division tenant or country tenant) }.
- **District map**: Keep countryDistrict for backward compatibility or replace with divisionDistrict keyed by division so that “district belongs to division” is explicit. Recommendation: add division-level maps and in upload flow resolve district via **division** (divisionName + divisionCode) then district (districtName + districtCode) within that division.

### 4. Upload Row Parsing (Community)

In `uploadRegionFile`, for community:

- Read from row (using header labels): `divisionName`, `divisionCode` (plus existing country, countryCode, district, districtCode, chiefdom, chiefdomCode, village, villageCode, subVillage, subVillageCode).
- **Validation**: If Division is required for the country (e.g. when display values include “division”), require non-blank Division and Division code where applicable; otherwise treat as optional for backward compatibility.
- **Order of resolution**:
  1. Resolve country (existing).
  2. **Resolve or create Division** (new): `handleDivision(countryName, divisionName, divisionCode, resolvedCountryId, countryDivision, isCommunity)` returning `divisionId`.
  3. Resolve or create District (existing) but with **divisionId** and parent scope: district now belongs to division; use `divisionDistrict` keyed by division (or country+division) and pass `divisionId` into District save.
  4. Chiefdom, Village, SubVillage unchanged (except District creation now carries divisionId).

### 5. handleDivision (New)

- Similar to `handleDistrict` / `handleChiefdom`: check in-memory map (countryDivision) for existing division by name/code; if not found, create **Organization** (tenant) for division, save **Division** entity (name, code, countryId, tenantId), update org with division id, update map. Return division id for use in district creation.

### 6. handleDistrict Update

- When **creating** a new District, pass **divisionId** into the constructor/setter (e.g. `new District(name, code, countryId, divisionId, tenantId)`). Repository save unchanged except entity now has divisionId.
- When an **existing** district is found (from metadata maps, by country + district name/code) and the upload row has a valid division, **update** that district’s `division_id` to the resolved division id if it is currently null (or differs from the row’s division), then save. Return the district id. Do not create a second district. This supports the [Re-upload with Division](#re-upload-with-division-update-existing-districts) scenario.

### 7. Re-upload with Division (update existing districts)

**Scenario:** Region data was first uploaded with blank or no Division columns → districts were created with `division_id` = NULL. Later, the same region data is uploaded again with valid Division and Division code filled in.

**Required behaviour:**

1. **Lookup existing district**: When processing a row that has both Division and District, resolve the division (create or find). Then look up the district by **country + district name + district code** (and optionally division), including districts that currently have `division_id` NULL. The metadata used for upload (`setMetaData` from `getRegionDetails`) must include such districts — i.e. region details query and in-memory maps must expose districts with null division_id so they can be matched by (country, district name, district code).
2. **Update, do not duplicate**: If an existing district is found (e.g. from `countryDistrict` or a combined map that includes districts with null division_id) and the row has a valid division:
   - Set the district’s `division_id` to the resolved division id.
   - Save the district (update).
   - Use this district id for subsequent chiefdom/village processing.
   - Do **not** create a new district record.
3. **New district**: If no matching district is found, create a new district with the resolved `divisionId` as today.
4. **Metadata and maps**: Ensure `getRegionDetails()` / `getRegionDetails(countryId)` return rows for districts with `division_id` NULL (e.g. keep `JOIN district ON country.id = district.country_id` so legacy districts are included). When building `countryDistrict` or `divisionDistrict` in `setMetaData`, include districts that have null division_id so they are found by (country name, district name) or (division name, district name) when re-uploading. When division is present in the row, prefer matching district in this order: (division + district name/code) then (country + district name/code) so that existing legacy districts are matched and updated.

**Implementation note:** The existing `handleRegion` / `handleDistrict` flow looks up districts from in-memory maps populated from `getRegionDetails`. Once the region details query returns districts with null division_id (via the recommended JOIN that keeps `country → district` by country_id), those districts will appear in `countryDistrict` keyed by country name. So when the row has a division, the code should: (1) resolve division; (2) look up district in `countryDistrict.get(countryName)` by district name/code (which will find legacy districts with null division_id); (3) if found, update that district’s division_id to the resolved division and save; (4) if not found in countryDistrict, look up in divisionDistrict or create new district with divisionId. Alternatively, a single map may key districts by (country + district) and optionally (division + district); when a row has division, first try to find district by (country, district) and if found with null division_id, update and use it.

### 9. Download: Headers

**Method**: `setCommunityHeaders(sheet, displayValues)`

- **Current**: 0=Country, 1=Country code, 2=District, 3=District code, 4=Chiefdom, 5=Chiefdom code, 6=Village, 7=Village code, 8=SubVillage, 9=SubVillage code.
- **New**: Insert after Country code (column 2): **Division** (cell 2), **Division code** (cell 3); shift District and rest by 2.
  - 0=Country, 1=Country code, **2=Division, 3=Division code**, 4=District, 5=District code, 6=Chiefdom, 7=Chiefdom code, 8=Village, 9=Village code, 10=SubVillage, 11=SubVillage code.
- Use `getHeaderDisplayValue(displayValues, AdminConstants.DIVISION)` (and code) for Division column headers.

### 10. Download: Data Rows

**Method**: `populateCommunityRow(row, details)`

- **details** must include `KEY_DIVISION_NAME`, `KEY_DIVISION_CODE` (and optionally `KEY_DIVISION_ID`). Populate cells 2 and 3 from these; shift existing cells 2–9 to 4–11.

### 11. Download: Region Details Query

- `getRegionDetails(countryId)` (and optionally `getRegionDetails()`) must return division fields. See [Repository and Query Changes](#repository-and-query-changes).

### 12. Required Fields Validation (Upload)

- When Division is part of the required display keys for the country, validate that Division and Division code are non-blank where applicable; otherwise skip division validation for backward compatibility.
- Keep existing required validation for district, chiefdom, village.

---

## Repository and Query Changes

### 1. Division Repository

**Location**: Admin Service (or User Service if Division is owned there; BRANCH_AM_DM suggests Admin for Division CRUD).

- **DivisionRepository**: JpaRepository<Division, Long>; methods e.g. `findByCountryIdAndIsDeletedFalseAndIsActiveTrue(Long countryId)`, `findByCountryIdAndNameIgnoreCaseAndIsDeletedFalseAndIsActiveTrue(Long countryId, String name)` for duplicate check during upload.

### 2. VillageRepository – Region Details Queries

**File**: `spice-service/admin-service/.../VillageRepository.java`

- **SELECTION_PARAMS**: Add division fields:
  - `division.id AS divisionId, division.name AS divisionName, division.code AS divisionCode, `
  - And in JOINs, include division in the chain.
- **GET_REGION_DETAILS_QUERY_LEFT_JOIN** (and **GET_REGION_DETAILS_QUERY_JOIN**):
  - After `FROM country AS country`, add:
    - `LEFT JOIN division AS division ON country.id = division.country_id AND division.is_deleted = false AND division.is_active = true`
  - Change district join to:
    - `LEFT JOIN district AS district ON division.id = district.division_id AND district.is_deleted = false AND district.is_active = true`
  - **Backward compatibility**: Districts with `division_id` NULL will not appear in a strict `JOIN division` chain. So either:
    - Use `LEFT JOIN division` and `LEFT JOIN district ON (district.division_id = division.id OR (district.division_id IS NULL AND district.country_id = country.id))` to include legacy districts, or
    - Keep `JOIN district ON country.id = district.country_id` and add `LEFT JOIN division ON district.division_id = division.id` so that division columns are present but nullable for legacy rows.
- **Recommended**: `LEFT JOIN division ON country.id = division.country_id ... LEFT JOIN district ON country.id = district.country_id AND (district.division_id = division.id OR district.division_id IS NULL) ...` so that both division-linked and legacy districts appear; for export, division name/code can be blank for legacy districts. Exact JOIN logic should be chosen to match product behaviour (e.g. “only export rows that have division” vs “export all, division optional”).

Simpler approach that keeps existing behaviour and adds division when present:

- Keep existing JOIN: `country → district (country_id) → chiefdom → village → sub_village`. This ensures **districts with `division_id` NULL** are still returned, which is required for [Re-upload with Division](#re-upload-with-division-update-existing-districts) (so existing legacy districts appear in upload metadata and can be updated with division_id).
- Add: `LEFT JOIN division ON district.division_id = division.id`.
- Add to SELECT: `division.id AS divisionId, division.name AS divisionName, division.code AS divisionCode`.
- For upload metadata, when building division maps, use rows where divisionId is not null; for rows with null divisionId, districts remain in countryDistrict only (no division level). Upload can then support both “with division” and “without division” files and can **update** existing districts with null division_id when re-uploading with division.

### 3. VillageRepository – Region details list/search (searchTerm)

**API**: `POST /admin-service/region-details` (DataController) → DataService.getRegionDetails(SearchRequestDTO) → VillageRepository.getRegionDetailsByCountry(countryId, searchTerm, pageable).

**Current behaviour**: The query `GET_REGION_DETAILS_BY_SEARCH` applies `searchTerm` (when non-null) as a partial match (LIKE) against: `country.name`, `district.name`, `chiefdom.name`, `village.name`, `sub_village.name`. Division is not included.

**Required change**: Extend the searchTerm condition so that rows are also included when the searchTerm matches **division.name** or **division.code** (case-insensitive, partial match), in the same way as for district, chiefdom, village, and sub_village. The query used for `getRegionDetailsByCountry` must join `division` (e.g. LEFT JOIN division ON district.division_id) so that division columns are available; then add to the WHERE clause:

- `OR lower(division.name) LIKE CONCAT('%', lower(:searchTerm), '%') OR lower(division.code) LIKE CONCAT('%', lower(:searchTerm), '%')`

(Rows with null division_id will have division.name/code null and will not match on division searchTerm; they remain subject to country/district/chiefdom/village/sub_village search.)

### 4. DistrictRepository (Admin Service)

- No signature change; District entity gains `divisionId`. Save as usual.

---

## Constants and Display Values

### 1. AdminConstants (admin-service)

- `DIVISION = "division"`, `DIVISION_CODE = "division code"`.
- `KEY_DIVISION_ID`, `KEY_DIVISION_NAME`, `KEY_DIVISION_CODE`.
- `KEY_HEADER_DIVISION`, `KEY_HEADER_DIVISION_CODE`.
- `DISPLAY_KEY_DIVISION = "division"`.

### 2. Country displayValues (e.g. Bangladesh)

- Add key **"division"** with e.g. `{ "s": "Division", "code": "Division code", "p": "Divisions" }` so that upload validation and download headers show “Division” and “Division code”.

---

## Implementation Phases

### Phase 1: Database and Entity (user-service + common-service)

- **Microservices affected**: **user-service** (Flyway migrations), **common-service** (entities, constants).
- Create Flyway migration: `division` table.
- Create Flyway migration: `district.division_id` + FK + index.
- **common-service**: Division entity; TableConstants/FieldConstants; District entity add divisionId and constructor.
- **Unit testing**: Division entity (equals/hashCode, builder if used); District entity with divisionId (getter/setter, persistence mapping); migration applied successfully in test DB.
- **Deliverables**: DB migrations, Division entity, District entity update, constants, Phase 1 unit tests.

### Phase 2: Repository and Region Details Query (spice-service admin-service)

- **Microservices affected**: **spice-service** (admin-service: DivisionRepository, VillageRepository).
- DivisionRepository.
- VillageRepository: extend SELECTION_PARAMS and JOINs to include division (LEFT JOIN division on district.division_id), add divisionId, divisionName, divisionCode to result map.
- VillageRepository: extend **GET_REGION_DETAILS_BY_SEARCH** (used by `getRegionDetailsByCountry`) so that **searchTerm** filters by division name and division code in addition to country, district, chiefdom, village, sub_village. Ensures `POST /admin-service/region-details` list/search filters by division when the user types in the searchTerm, consistent with other hierarchy levels.
- **Unit testing**: DivisionRepository (findByCountryId, findByCountryIdAndName); VillageRepository getRegionDetails / getRegionDetails(countryId) return divisionId/divisionName/divisionCode; rows with null division_id still returned (legacy districts); getRegionDetailsByCountry with searchTerm returns rows matching division name/code.
- **Deliverables**: DivisionRepository, updated getRegionDetails/getRegionDetails(countryId) returning division fields, region-details searchTerm including division, Phase 2 unit tests.

### Phase 3: Upload and Download Feature (VillageServiceImpl)

- **Microservices affected**: **spice-service** (admin-service: VillageServiceImpl, AdminConstants).

**Upload**

- AdminConstants: Division-related constants.
- DISPLAY_VALUE_KEYS_COMMUNITY: add DISPLAY_KEY_DIVISION.
- buildHeaderLabelsFromDisplayValues: add division, divisionCode.
- setMetaData: add countryDivision and divisionDistrict; populate from region details (when divisionId present) or from division table by country. Ensure districts with **null division_id** are included in metadata maps (e.g. countryDistrict) so they can be found and updated on re-upload.
- handleDivision: new method; handleDistrict: pass divisionId when creating District; when **existing** district is found (e.g. from countryDistrict by country + district name/code) and row has valid division, **update** that district’s division_id and save (do not create duplicate). See [Re-upload with Division](#re-upload-with-division-update-existing-districts).
- uploadRegionFile: read divisionName, divisionCode; resolve division; resolve district with divisionId; validate required Division when display values require it.

**Download**

- setCommunityHeaders: add Division, Division code columns (positions 2–3; shift rest).
- populateCommunityRow: read divisionName, divisionCode from details; write to cells 2–3; shift other columns.

**Unit testing**

- Upload: Division creation and linking; District created with divisionId; upload with division columns and without (legacy); re-upload with division updates existing district with null division_id (no duplicate); validation when Division required but missing.
- Download: Header order includes Division and Division code at expected positions; populateCommunityRow writes division name/code; rows with null division_id show blank division cells.

- **Deliverables**: Upload and download with Division columns; re-upload updates existing districts; Phase 3 unit tests.

### Phase 4: Integration and Clean-up

- **Microservices affected**: **spice-service** (upload/download APIs); optionally **user-service** if backfill script runs against shared DB.
- **Integration**: Upload Excel with new columns; download and verify headers and data; end-to-end with division and with legacy (null division) rows.
- **Optional**: Backfill script for existing districts (set division_id) if product requires; otherwise leave nullable.

---

## Out of Scope / Future Work

The following are **not** in scope for the current design (DB + upload + download). They are listed for completeness and should be addressed in later phases or in the BRANCH_AM_DM “Future: Division” work.

### 1. Division APIs (fetch by division)

- **List divisions** (e.g. by country): `POST /admin-service/division/list` with request body supporting `countryId`, pagination, and search — similar to existing `district/list`, `chiefdom/list` by country or parent.
- **Get division by ID**: `GET /admin-service/division/{id}` — for dropdowns and detail views.
- **DivisionService / DivisionController**: Division CRUD or list/get only, as needed for Branch form and other consumers. See BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md “Division APIs” and “Future: Division”.

### 2. Filter existing APIs by division

- **Region details by divisionId**: Extend `POST /admin-service/region-details` to accept an optional **divisionId** (or divisionIds) in the payload so that results are restricted to regions under that division. This is distinct from the **searchTerm** filter (which is in scope): searchTerm does a text match across hierarchy names; divisionId would filter by a specific division. Optional divisionId filter is out of scope for this design.
- **District list by division**: Support optional `divisionId` on district list APIs so that districts can be listed for a given division (e.g. for Branch form or admin screens).
- **Branch list by division**: When `branch.division_id` is introduced (BRANCH_AM_DM), add optional `divisionIds` (or `divisionId`) filter to branch list API, alongside existing `countryId`, `districtIds`, `chiefdomIds`.

### 3. Users by division

- **User list / search by division**: Filter users whose organization/tenant hierarchy falls under a given division (e.g. users linked to districts or health facilities within that division). May require joining user → organization → district → division or user → health_facility → district → division.
- **Divisional Manager (DM) scope**: DM is already scoped by districts via `user_district`; if DM should also be thought of as “by division”, division can be derived from user’s assigned districts. No new “user by division” table required unless product explicitly needs user–division assignment.
- **Reporting / admin**: “Users by division” reports or admin screens that aggregate or filter users by division.

### 4. Health facility by division

- **Health facility list by division**: API to list health facilities under a given division (via health_facility → district → division_id). Similar to existing `/healthfacility/country-list/{countryId}` and `/healthfacility/chiefdom-list/{chiefdomId}`; add e.g. `/healthfacility/division-list/{divisionId}` or an optional `divisionId` filter on existing health facility list.
- **Admin UI**: Health facility screens filtered or grouped by division.

### 5. Branch by division

- **Branch.division_id**: Add `division_id` to `branch` table and Branch entity (see BRANCH_AM_DM “Future: Division” and optional migration in this doc).
- **Branch list by division**: Branch list API to support filter by `divisionId` or `divisionIds` once branch is linked to division.
- **Branch form**: Division dropdown in Add/Edit Branch form (required when Division is implemented); Division list API required for that dropdown.

### 6. Other downstream uses

- **Static data / user-data**: If mobile or web needs division in static-data or user-data payload (e.g. list of divisions for the user’s country or assigned divisions for a role), extend the relevant static-data API to include divisions or filter by division.
- **Reporting**: Reports that today filter by country, district, or upazila may later support filter by division (e.g. Service Report, PRC Report, or other analytics).
- **Organization hierarchy**: User–organization and report–organization resolution that today uses country/district/chiefdom/health facility may later consider division in the hierarchy (e.g. for tenant resolution or dropdowns).

When implementing any of the above, align with existing patterns (e.g. list-by-country, list-by-district, list-by-chiefdom) and with BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md where Branch and Division are combined.

---

## Appendix

### A. Excel Column Order (Community – With Division)

| Index | Logical key    | Header (default)   |
|-------|----------------|--------------------|
| 0     | country        | Country            |
| 1     | countryCode    | Country code       |
| 2     | division       | Division           |
| 3     | divisionCode   | Division code      |
| 4     | district       | District           |
| 5     | districtCode   | District code      |
| 6     | chiefdom       | Upazila            |
| 7     | chiefdomCode   | Upazila code       |
| 8     | village        | Union              |
| 9     | villageCode    | Union code         |
| 10    | subVillage     | Village            |
| 11    | subVillageCode | Village code       |

### B. Schema Relationship Summary

- **division** → country (division.country_id).
- **district** → country (district.country_id), **district** → division (district.division_id, optional).
- **chiefdom** → district (unchanged).
- **village** → chiefdom (unchanged).
- **sub_village** → village (unchanged).

### C. Repositories and Services Affected

| Repo / Service     | Change |
|--------------------|--------|
| user-service       | Flyway: division table, district.division_id |
| common-service     | Division entity, District.divisionId, constants |
| spice-service (admin) | VillageRepository (region details query), VillageServiceImpl (upload/download), AdminConstants, DivisionRepository |

### D. Open Points

1. **Backward compatibility**: Whether upload must support files **without** Division columns (e.g. for countries that do not use Division). Recommendation: support both; require Division only when country display values include “division”.
2. **Legacy districts**: Districts with `division_id` NULL can remain; download can show blank Division for those rows if JOIN is LEFT JOIN division. Re-upload with Division must update these districts (see [Re-upload with Division](#re-upload-with-division-update-existing-districts)).
3. **Branch.division_id**: Deferred to BRANCH_AM_DM “Future: Division”; not in this design’s scope.

---

**Document Version**: 1.0  
**Last Updated**: March 14, 2026  
**Status**: Draft
