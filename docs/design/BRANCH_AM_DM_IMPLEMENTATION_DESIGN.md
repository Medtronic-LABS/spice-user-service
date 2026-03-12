# Branch, Area Manager and Divisional Manager - Implementation Design Document

## Document Overview

**Version**: 1.0  
**Date**: March 3, 2026  
**Status**: Draft  
**Related PRD**: BRAC UHIS implementation on SPICE 3.0 PRD.md  
**Use Cases**: UC-11 Manage Branches, UC-12 Manage Area Manager and Divisional Manager

---

## Table of Contents

1. [Executive Summary](#executive-summary)
2. [Requirements Overview](#requirements-overview)
3. [Current State and Architecture Alignment](#current-state-and-architecture-alignment)
4. [Database Schema Design](#database-schema-design)
5. [Entity and DTO Design](#entity-and-dto-design)
6. [API Design](#api-design)
7. [Service Layer Design](#service-layer-design)
8. [User Management Integration](#user-management-integration)
9. [Report Filtering Integration](#report-filtering-integration)
10. [Static Data API Integration](#static-data-api-integration)
11. [Business Rules and Validation](#business-rules-and-validation)
12. [Implementation Phases](#implementation-phases)
13. [Appendix](#appendix)

---

## Executive Summary

This document provides the design for implementing **Manage Branches** (UC-11) and **Manage Area Manager and Divisional Manager** (UC-12) in the UHIS system. Branch is a reporting hierarchy component below Region; all relevant users (SK, PO, FO, Area Manager, Divisional Manager) and SS (via SK) are tagged to branches for performance tracking and incentive reporting. Area Manager is linked to **Upazila (multiple)**, which can span multiple districts; Divisional Manager is linked to **District (multiple)**. Both have Admin and Reports access scoped accordingly (not facilities).

### Key Features

- **Branch Management**: Create, update, list, and manage branches with Division, District, Upazila, position counts (SK, SS, PO, FO), and current account code.
- **User–Branch Tagging**: All users with roles SK, PO, FO, Area Manager, and Divisional Manager must be tagged to at least one branch (multi-select).
- **SS–Branch Tagging**: SS are tagged to branch indirectly via their assigned SK user (no separate SS–branch table).
- **Area Manager (AM)**: New role assigned to **Upazila (multiple)** and branches (multi-select); assigned upazilas can be from multiple districts. AM accesses Admin and Reports for their assigned upazilas only.
- **Divisional Manager (DM)**: New role assigned to **District (multiple)** and branches (multi-select). DM accesses Admin and Reports for their assigned districts only.
- **Report Filtering**: Service Report and PRC Report use branch as primary filter; AM/DM see only branches they are assigned to.
- **Static Data API**: **Branches are not included** in the static-data user-data response. Optionally, districts (DM) or upazilas (AM) may be included if needed.

### Design Principles

- **Reporting Hierarchy**: Branch sits below Region (Division) and links to Division, District, and Upazila for geographic context.
- **No Facility Tagging for AM/DM**: Area Manager and Divisional Manager are explicitly not tagged to health facilities. AM is tagged to upazilas (and branches); DM is tagged to districts (and branches).
- **Backward Compatibility**: New tables and columns; existing user/organization/village flows unchanged except for new branch and district assignment steps where applicable.
- **Alignment with SPICE Architecture**: Uses existing User Service, Admin Service, and Core Database as per SPICE_ARCHITECTURE_OVERVIEW.md.

---

## Requirements Overview

### UC-11: Manage Branches – Business Requirements

| ID    | Requirement |
|-------|-------------|
| BR-01 | Align reporting hierarchy with Bangladesh structure (Branch below Region) |
| BR-09 | Support reporting and analytics (Branch as primary filter for Service Report, PRC Report) |

**Functional Summary**  
Administrator creates and manages branches in the admin portal. Branch list shows Branch Name, Branch Code, Actions; search by Branch Name or Branch Code. Add Branch form captures:

- Branch Name (mandatory)
- Branch Code (mandatory)
- Branch Current Account Code (mandatory)
- Division (dropdown)
- District (dropdown)
- City Corporation/Upazila (dropdown)
- SK Position count (numeric)
- SS Position count (numeric)
- PO Position count (numeric)
- FO Position count (numeric)

**Rules**  
- Branch is placed below Region in admin navigation.  
- All users (SK, PO, FO, Area Manager, Divisional Manager) must be tagged to at least one branch.  
- SS is tagged to branch via SK assignment (no direct SS–branch table).  
- Branch is the primary filter for Service Report and PRC Report.  
- Branch tagging to Health Facility is deferred to a later release.  
- Duplicate Branch Code is not allowed.

**Pre-conditions**  
Administrator authenticated; Divisions and Districts configured.

---

### UC-12: Manage Area Manager and Divisional Manager – Business Requirements

| ID    | Requirement |
|-------|-------------|
| BR-09 | Reporting and analytics access for AM/DM |
| BR-11 | Multiple authentication methods (username, mobile, email) |

**Functional Summary**  
Administrator creates Area Manager and Divisional Manager users with:

- Access: UHIS Access + Reporting Access  
- Role: Area Manager or Divisional Manager (Report Role auto-selected)  
- **Area Manager**: Upazila(s) (multi-select); these upazilas can be from multiple districts. Branch(es) (multi-select).  
- **Divisional Manager**: Districts (multi-select). Branch(es) (multi-select).  
- First Name, Last Name, Username, Email ID, Phone Number  

**Rules**  
- Area Manager and Divisional Manager are **not** tagged to facilities.  
- **Area Manager** is tagged to **Upazila (multiple)** and branches; they have access to all facilities and users within assigned upazilas (upazilas can span multiple districts).  
- **Divisional Manager** is tagged to **District (multiple)** and branches; they have access to all facilities and users within assigned districts.  
- On login they see: Admin and Reports.  
- Admin section: Health Facilities, Users.  
- Reports section: Service Report, PRC Report.

**Pre-conditions**  
Administrator authenticated; Districts and Branches configured.

---

### Role Descriptions (from PRD Section 6.1)

| Role               | Description |
|--------------------|-------------|
| Area Manager       | Management role; Admin (Health Facilities, Users) and Reports (Service Report, PRC Report) for assigned **Upazilas**. Linked to **Upazila (multiple)**; these upazilas can be from multiple districts. Tagged to upazilas and branches, not facilities. |
| Divisional Manager | Management role; Admin and Reports for assigned **Districts**. Linked to **District (multiple)**. Tagged to districts and branches, not facilities. |
| PO (Program Organizer) | Field staff; manages SK. |
| FO (Field Organizer)  | Field staff; tagged to branch; appears in Service Report. |

---

## Current State and Architecture Alignment

### Existing Hierarchy (from SPICE_ARCHITECTURE_OVERVIEW.md and UC-01)

- **Geographic**: Country → District → Chiefdom (Upazila) → Health Facility → Village (Union) → Sub Village (Village).  
- **User assignment**: `user_organization` (user ↔ organization), `user_village` (user ↔ village).  
- **Reporting**: `report_user_organization` (user ↔ organization for reporting).  
- **Roles**: Stored in `role`; user–role in `user_role`.  

### Gaps Addressed by This Design

1. **Branch**: No branch entity; required for reporting and user/SS tagging.  
2. **Division**: PRD references “Division” above District (e.g. Branch form). If not present, add a Division (or Region) level for Bangladesh.  
3. **User–Branch**: No link between user and branch; required for SK, PO, FO, AM, DM.  
4. **User–Upazila (for AM)**: No explicit “user assigned to upazilas”; required for Area Manager scope (multiple upazilas, can span districts).  
5. **User–District (for DM)**: No explicit “user assigned to districts only”; required for Divisional Manager scope.  
6. **Roles**: AREA_MANAGER and DIVISIONAL_MANAGER (and optionally PO, FO) need to be defined and used for access and branch/upazila/district assignment rules.

### Service Ownership (no changes to existing architecture docs)

- **User Service**: User CRUD, user_role, user_organization, user_village; **new**: user_branch, user_chiefdom (AM–upazila), user_district (DM).  
- **Admin Service**: Region/hierarchy, health facility, metadata; **new**: Branch CRUD, Division CRUD (if needed).  
- **SPICE Service**: Static data, reports; **new**: Report APIs filter by branch and (for AM) by assigned upazilas, (for DM) by assigned districts. **Branches are not added** to static-data API.  
- **Core Database**: Shared; new tables: division (if needed), branch, user_branch, user_chiefdom, user_district.

---

## Database Schema Design

**Migration file naming**: Flyway pattern `V{YYYY}_{MM}_{DD}_{###}__{DESCRIPTION}.sql`  
Example: `V2026_03_02_001__CREATE_DIVISION_TABLE.sql`  
**Location**: All Flyway migrations are maintained in **user-service**.

### 1. Division Table (if not exists)

**Table Name**: `division`  
**Purpose**: Level above District in reporting/regional hierarchy (e.g. “Region” or “Division” in PRD).  
**Migration**: `V2026_03_02_001__CREATE_DIVISION_TABLE.sql`

```sql
CREATE TABLE division (
  id SERIAL PRIMARY KEY,
  name VARCHAR NOT NULL,
  code VARCHAR,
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

**Note**: If the platform already has an equivalent (e.g. organization type “Region” or “Division”), reuse that and skip this table; Branch would then reference that entity or district only.

### 2. District – Division Link (if Division table is created)

**Migration**: `V2026_03_02_002__ADD_DISTRICT_DIVISION_FK.sql`

```sql
ALTER TABLE district ADD COLUMN division_id BIGINT;
ALTER TABLE district ADD CONSTRAINT district_division_fk
  FOREIGN KEY (division_id) REFERENCES division(id);
CREATE INDEX idx_district_division ON district(division_id);
```

### 3. Branch Table

**Table Name**: `branch`  
**Migration**: `V2026_03_02_003__CREATE_BRANCH_TABLE.sql`

```sql
CREATE TABLE branch (
  id SERIAL PRIMARY KEY,
  name VARCHAR NOT NULL,
  code VARCHAR NOT NULL,
  current_account_code VARCHAR NOT NULL,
  division_id BIGINT,
  district_id BIGINT NOT NULL,
  chiefdom_id BIGINT,
  sk_position_count INT DEFAULT 0,
  ss_position_count INT DEFAULT 0,
  po_position_count INT DEFAULT 0,
  fo_position_count INT DEFAULT 0,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT branch_division_fk FOREIGN KEY (division_id) REFERENCES division(id),
  CONSTRAINT branch_district_fk FOREIGN KEY (district_id) REFERENCES district(id),
  CONSTRAINT branch_chiefdom_fk FOREIGN KEY (chiefdom_id) REFERENCES chiefdom(id),
  CONSTRAINT branch_code_unique UNIQUE (code, tenant_id)
);

CREATE INDEX idx_branch_district ON branch(district_id);
CREATE INDEX idx_branch_division ON branch(division_id);
CREATE INDEX idx_branch_chiefdom ON branch(chiefdom_id);
CREATE INDEX idx_branch_active ON branch(is_active, is_deleted);
CREATE INDEX idx_branch_tenant ON branch(tenant_id);
```

**Note (current implementation):** Division is a **future activity**. For initial implementation, omit the `division_id` column and `branch_division_fk` constraint (Branch has no Division FK). When Division is implemented, add a migration to add `division_id` and the FK. Alternatively, add `division_id BIGINT` without FK now and add the FK in a later migration when the division table exists.

### 4. User–Branch Junction Table

**Table Name**: `user_branch`  
**Purpose**: Tag users (SK, PO, FO, Area Manager, Divisional Manager) to one or more branches.  
**Migration**: `V2026_03_02_004__CREATE_USER_BRANCH_TABLE.sql`

```sql
CREATE TABLE user_branch (
  id SERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  branch_id BIGINT NOT NULL,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT user_branch_user_fk FOREIGN KEY (user_id) REFERENCES "user"(id),
  CONSTRAINT user_branch_branch_fk FOREIGN KEY (branch_id) REFERENCES branch(id),
  CONSTRAINT user_branch_unique UNIQUE (user_id, branch_id)
);

CREATE INDEX idx_user_branch_user ON user_branch(user_id);
CREATE INDEX idx_user_branch_branch ON user_branch(branch_id);
CREATE INDEX idx_user_branch_active ON user_branch(is_active, is_deleted);
```

### 5. User–Chiefdom Table (Area Manager – Upazila)

**Table Name**: `user_chiefdom`  
**Purpose**: Assign **Area Manager** to **Upazila (multiple)**; these upazilas can be from multiple districts. AM sees all facilities and users within assigned upazilas.  
**Migration**: To be added (e.g. `V2026_03_03_006__CREATE_USER_CHIEFDOM_TABLE.sql`).

```sql
CREATE TABLE user_chiefdom (
  id SERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  chiefdom_id BIGINT NOT NULL,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT user_chiefdom_user_fk FOREIGN KEY (user_id) REFERENCES "user"(id),
  CONSTRAINT user_chiefdom_chiefdom_fk FOREIGN KEY (chiefdom_id) REFERENCES chiefdom(id),
  CONSTRAINT user_chiefdom_unique UNIQUE (user_id, chiefdom_id)
);

CREATE INDEX idx_user_chiefdom_user ON user_chiefdom(user_id);
CREATE INDEX idx_user_chiefdom_chiefdom ON user_chiefdom(chiefdom_id);
CREATE INDEX idx_user_chiefdom_active ON user_chiefdom(is_active, is_deleted);
```

### 6. User–District Table (Divisional Manager)

**Table Name**: `user_district`  
**Purpose**: Assign **Divisional Manager** to **District (multiple)**; they see all facilities and users within these districts.  
**Migration**: `V2026_03_02_005__CREATE_USER_DISTRICT_TABLE.sql`

```sql
CREATE TABLE user_district (
  id SERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL,
  district_id BIGINT NOT NULL,
  tenant_id BIGINT,
  created_by BIGINT,
  updated_by BIGINT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT user_district_user_fk FOREIGN KEY (user_id) REFERENCES "user"(id),
  CONSTRAINT user_district_district_fk FOREIGN KEY (district_id) REFERENCES district(id),
  CONSTRAINT user_district_unique UNIQUE (user_id, district_id)
);

CREATE INDEX idx_user_district_user ON user_district(user_id);
CREATE INDEX idx_user_district_district ON user_district(district_id);
CREATE INDEX idx_user_district_active ON user_district(is_active, is_deleted);
```

### 7. Role Inserts (Area Manager, Divisional Manager, PO, FO)

**Migration**: `V2026_03_02_006__INSERT_AM_DM_PO_FO_ROLES.sql`

```sql
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, created_by, updated_by)
SELECT 'AREA_MANAGER', 15, 'Area Manager', 'web', 'SPICE', true, false, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'AREA_MANAGER');

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, created_by, updated_by)
SELECT 'DIVISIONAL_MANAGER', 12, 'Divisional Manager', 'web', 'SPICE', true, false, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'DIVISIONAL_MANAGER');

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, created_by, updated_by)
SELECT 'PO', 40, 'Program Organizer', 'mob', 'SPICE', true, false, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'PO');

INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, created_by, updated_by)
SELECT 'FO', 40, 'Field Organizer', 'mob', 'SPICE', true, false, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM public."role" WHERE "name" = 'FO');
```

### 8. API Role Permissions (Branch, AM/DM)

**Migration**: `V2026_03_02_007__INSERT_BRANCH_AM_DM_API_PERMISSIONS.sql`

```sql
-- Branch CRUD (Admin Service)
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES
  ('POST', '/branch/create', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('PUT', '/branch/update', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('POST', '/branch/list', '{SUPER_ADMIN,AREA_MANAGER,DIVISIONAL_MANAGER}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('GET', '/branch/{id}', '{SUPER_ADMIN,AREA_MANAGER,DIVISIONAL_MANAGER}', 'ADMIN_SERVICE', 'API_PERMISSION');

-- Branch list for dropdowns (filtered by user's branches for AM/DM)
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES
  ('POST', '/branch/list-by-user', '{SUPER_ADMIN,AREA_MANAGER,DIVISIONAL_MANAGER}', 'ADMIN_SERVICE', 'API_PERMISSION');

-- User branch, district (DM), and upazila (AM) assignment (User Service)
INSERT INTO public.api_role_permission ("method", api, roles, service_name, "type") VALUES
  ('POST', '/user/update-branches', '{SUPER_ADMIN}', 'USER_SERVICE', 'API_PERMISSION'),
  ('POST', '/user/update-districts', '{SUPER_ADMIN}', 'USER_SERVICE', 'API_PERMISSION'),
  ('POST', '/user/update-upazilas', '{SUPER_ADMIN}', 'USER_SERVICE', 'API_PERMISSION');
```

**Note**: API paths do not include service prefix (e.g. `/branch/create` not `/admin-service/branch/create`). Adjust `api` and `service_name` to match existing conventions (e.g. ADMIN_SERVICE vs admin-service path prefix).

---

## Entity and DTO Design

### 1. Division Entity (if Division table is used)

**Location**: `common-service/.../entity/Division.java`

- Fields: id, name, code, countryId, tenantId, createdBy, updatedBy, createdAt, updatedAt, isActive, isDeleted.  
- Extends tenant/base entity as per existing pattern.

### 2. Branch Entity

**Location**: `common-service/.../entity/Branch.java`

- Fields: id, name, code, currentAccountCode, divisionId, districtId, chiefdomId, skPositionCount, ssPositionCount, poPositionCount, foPositionCount, tenantId, audit fields, isActive, isDeleted.  
- Table name: `branch`.  
- FKs: division (optional), district, chiefdom.

### 3. UserBranch Entity

**Location**: `common-service/.../entity/UserBranch.java`

- userId, branchId, tenantId, audit, isActive, isDeleted.  
- Unique (userId, branchId).

### 4. UserChiefdom Entity (AM – Upazila)

**Location**: `common-service/.../entity/UserChiefdom.java`

- userId, chiefdomId, tenantId, audit, isActive, isDeleted.  
- Unique (userId, chiefdomId). Used only for Area Manager.

### 5. UserDistrict Entity (DM)

**Location**: `common-service/.../entity/UserDistrict.java`

- userId, districtId, tenantId, audit, isActive, isDeleted.  
- Unique (userId, districtId). Used only for Divisional Manager.

### 6. DTOs

- **BranchDTO**: id, name, code, currentAccountCode, divisionId, divisionName, districtId, districtName, chiefdomId, chiefdomName, skPositionCount, ssPositionCount, poPositionCount, foPositionCount, isActive.  
- **BranchRequestDTO** (create/update): same fields as BranchDTO without id where applicable; validation: name/code/currentAccountCode non-blank, code unique.  
- **BranchListRequestDTO**: search (branch name/code), pagination, sort; optional filters: **countryId** (Long), **districtIds** (List&lt;Long&gt;), **chiefdomIds** (List&lt;Long&gt;) for filtering the branch list by country, multiple districts, or multiple chiefdoms (upazilas).  
- **UserBranchDTO**: userId, branchId, branchName, branchCode (for display).  
- **UserChiefdomDTO**: userId, chiefdomId, chiefdomName (for display; AM).  
- **UserDistrictDTO**: userId, districtId, districtName (for display; DM).  
- **DivisionDTO** (if Division exists): id, name, code, countryId.

---

## API Design

**Base path for Branch**: `/admin-service/branch` (or as per existing admin path convention).

### Branch APIs

| Method | Endpoint | Purpose | Roles |
|--------|----------|---------|--------|
| POST | `/branch/create` | Create branch | SUPER_ADMIN |
| PUT | `/branch/update/{id}` | Update branch | SUPER_ADMIN |
| POST | `/branch/list` | List branches with search/pagination and optional filters | SUPER_ADMIN, AREA_MANAGER, DIVISIONAL_MANAGER |
| GET | `/branch/{id}` | Get branch by ID | SUPER_ADMIN, AREA_MANAGER, DIVISIONAL_MANAGER |
| POST | `/branch/list-by-user` | List branches assigned to current user (for AM/DM dropdowns) | SUPER_ADMIN, AREA_MANAGER, DIVISIONAL_MANAGER |

**Branch list request (POST `/branch/list`)**: In addition to search (branch name/code) and pagination, the list API supports optional filters:
- **countryId** (Long, optional): Filter branches by country (via district.country_id or equivalent hierarchy).
- **districtIds** (List&lt;Long&gt;, optional): Filter branches by one or more district IDs; branches whose `district_id` is in the list are returned.
- **chiefdomIds** (List&lt;Long&gt;, optional): Filter branches by one or more chiefdom (upazila) IDs; branches whose `chiefdom_id` is in the list are returned.

When multiple filters are provided, branches are typically restricted to those matching all criteria (AND semantics); e.g. countryId and districtIds together return branches in that country and in those districts.

**List response**: Paginated list of BranchDTO; for AM/DM, list is filtered to branches linked via `user_branch` for the current user when using list-by-user.

**Create/Update request**: BranchRequestDTO; validation: duplicate code, mandatory Division/District/Upazila as per PRD.

### Division APIs (if Division table is used)

| Method | Endpoint | Purpose | Roles |
|--------|----------|---------|--------|
| POST | `/division/list` | List divisions (e.g. by country) | SUPER_ADMIN, AREA_MANAGER, DIVISIONAL_MANAGER |
| GET | `/division/{id}` | Get division by ID | SUPER_ADMIN |

### User Service – Branch and District Assignment

| Method | Endpoint | Purpose | Roles |
|--------|----------|---------|--------|
| POST | `/user/update-branches` | Set user’s branches (body: userId, list of branchIds) | SUPER_ADMIN |
| GET or POST | `/user/{userId}/branches` | Get branches for a user | SUPER_ADMIN, AREA_MANAGER, DIVISIONAL_MANAGER (own or scoped) |
| POST | `/user/update-districts` | Set user’s districts (body: userId, list of districtIds); used for **DM** | SUPER_ADMIN |
| GET or POST | `/user/{userId}/districts` | Get districts for a user (DM) | SUPER_ADMIN, DIVISIONAL_MANAGER |
| POST | `/user/update-upazilas` | Set user’s upazilas (body: userId, list of chiefdomIds); used for **AM** | SUPER_ADMIN |
| GET or POST | `/user/{userId}/upazilas` | Get upazilas for a user (AM) | SUPER_ADMIN, AREA_MANAGER |

**Business rule**: For SK, PO, FO, AM, DM, at least one branch must be assigned. For AM, at least one upazila; for DM, at least one district (enforced on create/update user).

---

## Service Layer Design

### Admin Service

- **BranchService**  
  - create(BranchRequestDTO), update(id, BranchRequestDTO), getById(id), list(BranchListRequestDTO).  
  - list(BranchListRequestDTO) supports optional filters: **countryId** (filter by country, e.g. via district–country hierarchy), **districtIds** (filter by one or more district IDs), **chiefdomIds** (filter by one or more chiefdom/upazila IDs).  
  - listByUser(): for current user (from context), return branches from user_branch (User Service or Admin Service calls User Service to resolve user’s branch IDs, then return branch list).  
  - Validate branch code uniqueness (tenant-scoped).

- **DivisionService** (if Division exists)  
  - list(divisionListRequest), getById(id); used by Branch form Division dropdown.

### User Service

- **UserBranchService** (or part of UserService)  
  - setBranchesForUser(userId, List&lt;Long&gt; branchIds): replace user_branch rows for user.  
  - getBranchesByUserId(userId): return list of BranchDTO or UserBranchDTO.  
  - Validate that users with roles SK, PO, FO, AM, DM have at least one branch when saving user.

- **UserDistrictService** (or part of UserService)  
  - setDistrictsForUser(userId, List&lt;Long&gt; districtIds): replace user_district rows; used for AM/DM.  
  - getDistrictsByUserId(userId): return list of DistrictDTO or UserDistrictDTO.  
  - Used only when role is AREA_MANAGER or DIVISIONAL_MANAGER (optional validation).

### Repository Layer

- **BranchRepository**: JPA repository for Branch; custom queries for list with search (name, code), optional filters by countryId, districtIds, chiefdomIds, and by ids for listByUser.  
- **UserBranchRepository**: findByUserIdAndIsActiveTrueAndIsDeletedFalse; deleteByUserId (before replace).  
- **UserDistrictRepository**: findByUserIdAndIsActiveTrueAndIsDeletedFalse; deleteByUserId (before replace).  
- **DivisionRepository** (if Division table exists): findByCountryId, list with pagination.

---

## User Management Integration

### Create/Edit User (UC-09 and UC-12)

- When role is SK, PO, FO, Area Manager, or Divisional Manager:  
  - Show **Branch(es)** multi-select (required; at least one).  
  - Data: from Branch list; for AM/DM filter to branches assigned to current user if not SUPER_ADMIN.  
- When role is Area Manager or Divisional Manager:  
  - Show **Districts** multi-select (required for AM/DM).  
  - Do **not** assign health facility; hide facility/union assignment or show read-only “Tagged to districts only”.  
- On save:  
  - Persist user_role, user_organization (if any), user_village (if any).  
  - Persist user_branch (from Branch multi-select).  
  - For AM/DM, persist user_district (from Districts multi-select).

### SS and Branch

- SS are tagged to branch via their assigned SK: no separate SS–branch table.  
- Service Report / PRC Report: SS appear under their SK’s branch(es); report filters by branch and optionally by role (SK/PO/FO) and user.

---

## Report Filtering Integration

### Service Report (UC-13) and PRC Report (UC-14)

- **Primary filter**: Branch(es) (multi-select).  
- **Role filter**: SK, PO, or FO (Service Report); PRC is SK only.  
- **User filter**: Specific users for chosen role (multi-select).  
- **AM/DM behaviour**:  
  - Branch dropdown shows only branches linked to the current user via `user_branch`.  
  - Data scope: facilities and users within districts in `user_district` (and optionally constrained by selected branches).  
- Report APIs (in SPICE Service or reporting module): accept branchIds, role, userIds, date range; filter data by user_branch and, for AM/DM, by user_district so that only data within assigned districts is returned.

---

## Static Data API Integration

The SPICE service **static data user-data** API (`/spice-service/static-data/user-data`) should be updated to include the current user’s **branches** (and, for Area Manager / Divisional Manager, **districts**) so that the mobile app and other clients can get this data in one call without separate branch/district APIs.

### Static Data API – Branches Not Included

**Requirement**: **Branches are not added** to the static-data user-data API response. The `/spice-service/static-data/user-data` endpoint does **not** include a `branches` field.

### Optional: Districts (DM) and Upazilas (AM)

If the mobile app needs scope data in one call:

- **districts** (List of DistrictDTO, optional): For **Divisional Manager** only. Populated from user_district when the current user has role DM. Null or empty for other roles.
- **upazilas** or **chiefdoms** (List, optional): For **Area Manager** only. Populated from user_chiefdom when the current user has role AM. Null or empty for other roles.

### Update getUserStaticData() (if districts/upazilas are added)

- Do **not** fetch or set branches in the static data response.
- If implementing optional fields: for DM, fetch getDistrictsByUserId and set on response; for AM, fetch getUpazilasByUserId (or getChiefdomsByUserId) and set on response.

### Rationale

- Branch data is not required in the static-data call; clients use Branch list/list-by-user APIs when needed.
- Optionally including districts (DM) or upazilas (AM) allows scope/filters in one round-trip if the app needs it.

### Sample response

A sample static data user-data response is in `user-service/docs/design/static_data_response.json`. The `entity` object **does not include** `branches`. It may include `districts` for DM users (optional).

---

## Business Rules and Validation

### Branch

- Branch Code must be unique per tenant.  
- Branch Name, Code, Current Account Code are mandatory.  
- Division, District, City Corporation/Upazila (chiefdom) are required in Add Branch form.  
- Position counts (SK, SS, PO, FO) are non-negative integers; default 0.

### User–Branch

- Users with role SK, PO, FO, Area Manager, or Divisional Manager must have at least one branch.  
- Same user can have multiple branches.  
- Soft delete: use is_deleted on user_branch; active assignments are is_active = true and is_deleted = false.

### User–Upazila (user_chiefdom)

- Used only for **Area Manager**.  
- At least one upazila (chiefdom) required when role is AM.  
- Assigned upazilas can be from multiple districts.  
- AM is not linked to health facilities; scope is upazila-level via user_chiefdom.

### User–District

- Used only for **Divisional Manager**.  
- At least one district required when role is DM.  
- DM is not linked to health facilities; scope is district-level via user_district.

### Access Control

- Branch create/update: SUPER_ADMIN only.  
- Branch list: SUPER_ADMIN sees all; AREA_MANAGER and DIVISIONAL_MANAGER see only branches they are assigned to (when using list-by-user or filtered list).  
- User create/update with branch and district assignment: SUPER_ADMIN (or as per existing user management permissions).

---

## Implementation Phases

**Note:** Division (table, entity, APIs, and Branch form Division dropdown) is treated as a **future activity**. Current phases implement Branch with District and Upazila (chiefdom) only; Branch.division_id remains nullable for when Division is introduced later.

### Phase 1: Database and Entity Setup

- **Affected microservices**: user-service (migrations), common-service (entities, DTOs, constants).  
- Create migrations in **user-service**: **Branch**, **UserBranch**, **UserDistrict**, **UserChiefdom** (for AM–upazila), Role inserts, API permissions.  
- **Do not** create Division table or District.division_id in this phase (see Future: Division).  
- Add entities and DTOs in common-service: Branch, UserBranch, UserDistrict, UserChiefdom; add TableConstants/FieldConstants.  
- **Deliverables**: Migration files (branch, user_branch, user_district, user_chiefdom, roles, permissions); entities and DTOs in common-service; constants.

### Phase 2: Branch Backend

- BranchRepository, BranchService, BranchController (Admin Service).  
- Branch form and APIs use **District** and **Chiefdom (Upazila)** only; Division dropdown omitted until Division is implemented.  
- Branch list filtered by current user for AM/DM (list-by-user or list with filter).  
- **Deliverables**: Branch CRUD APIs (create/update/list/get), list-by-user, unit tests.

### Phase 3: User–Branch, User–District, User–Upazila, and Branch List Filters

- UserBranchRepository, UserDistrictRepository, UserChiefdomRepository (User Service).  
- UserBranchService, UserDistrictService, UserChiefdomService (or extend UserService).  
- APIs: update-branches, update-districts, update-upazilas, get user branches, get user districts, get user upazilas.  
- **Branch list API filters (Admin Service)**: Extend POST `/branch/list` to support optional filters **countryId**, **districtIds** (List), **chiefdomIds** (List). Update request DTO (e.g. BranchListRequestDTO or SearchRequestDTO), BranchRepository query (join/subquery for country via district), and BranchServiceImpl (AND semantics when multiple filters provided).  
- **Deliverables**: User branch, district (DM), and upazila (AM) APIs; validation (at least one branch for SK/PO/FO/AM/DM; upazilas for AM; districts for DM); branch list filters (countryId, districtIds, chiefdomIds); unit tests.

### Phase 4: User Management UI Integration

- In user create/edit flow: when role is SK, PO, FO, AM, DM: add Branch(es) multi-select (required).  
- When role is AM: add Upazila(s) multi-select (required); when role is DM: add Districts multi-select (required). Do not assign facility for AM/DM.  
- Persist user_branch, user_chiefdom (AM), and user_district (DM) on user save.  
- **Deliverables**: Admin UI changes, integration tests.

### Phase 5: Report Filtering

- Service Report and PRC Report: add branch filter (primary); filter branch list by user_branch for AM/DM.  
- Enforce upazila scope for AM using user_chiefdom; enforce district scope for DM using user_district when querying facilities/users.  
- **Deliverables**: Report APIs and UI using branch, upazila (AM), and district (DM) scope, tests.

### Phase 6: Static Data API (user-data) Integration

- **Branches are not added** to the static-data user-data response.  
- Optionally: add `districts` for DM and/or `upazilas` for AM to StaticUserDataResponseDTO and getUserStaticData() if the app needs them in one call.  
- **Deliverables**: Documentation; optional districts/upazilas in static data and integration tests if implemented.

### Phase 7: Testing and Documentation

- Unit and integration tests for Branch, UserBranch, UserDistrict, and report filters.  
- API documentation (Swagger/OpenAPI), JavaDoc.  
- **Deliverables**: Test suite, API docs, design doc update if needed.  
- **Dependencies**: Phases 1–6.

### Future: Division Implementation

Division (level above District in the Branch form and reporting hierarchy) is **out of scope** for the current implementation. When Division is introduced later:

1. **Database**: Create `division` table; add `division_id` to `district` (optional FK); add `division_id` FK to `branch` (or keep nullable and backfill).  
2. **Common service**: Division entity, DivisionDTO; update Branch entity/DTO with divisionId/divisionName.  
3. **Admin service**: DivisionRepository, DivisionService, DivisionController; Division list and get APIs; Branch form Division dropdown.  
4. **Branch**: Make Division dropdown required in Add/Edit Branch form; validate division_id when provided.  
5. **Migrations**: New migration files for division table and district.division_id; optionally alter branch to add FK to division when table exists.

---

## Appendix

### A. Schema Relationship Summary

- **division** (optional) → country.  
- **district** → country; optional division_id → division.  
- **branch** → division (optional), district, chiefdom.  
- **user_branch** → user, branch.  
- **user_district** → user, district.  
- SS → branch: inferred via SS → SK → user_branch (no direct table).

### B. API Endpoint Summary (Branch and User Assignment)

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/branch/create` | Create branch |
| PUT | `/branch/update/{id}` | Update branch |
| POST | `/branch/list` | List branches (search, pagination; optional filters: countryId, districtIds, chiefdomIds) |
| GET | `/branch/{id}` | Get branch |
| POST | `/branch/list-by-user` | List branches for current user |
| POST | `/user/update-branches` | Set user branches |
| POST | `/user/update-districts` | Set user districts (AM/DM) |
| GET/POST | `/user/{userId}/branches` | Get user’s branches |
| GET/POST | `/user/{userId}/districts` | Get user’s districts |

### C. Constants to Add

- **TableConstants**: TABLE_DIVISION, TABLE_BRANCH, TABLE_USER_BRANCH, TABLE_USER_DISTRICT.  
- **FieldConstants**: BRANCH_ID, CURRENT_ACCOUNT_CODE, SK_POSITION_COUNT, SS_POSITION_COUNT, PO_POSITION_COUNT, FO_POSITION_COUNT, DIVISION_ID.  
- **Constants (role names)**: ROLE_AREA_MANAGER, ROLE_DIVISIONAL_MANAGER, ROLE_PO, ROLE_FO.

### D. Open Points / Assumptions

1. **Division vs Region**: PRD uses “Region” in navigation and “Division” in Branch form; assumed same level. If Division table is not introduced, Branch form uses only District and Upazila (chiefdom).  
2. **Branch–Health Facility**: Branch tagging to Health Facility is deferred; no branch_id on health_facility in this design.  
3. **PO/FO roles**: PO and FO are included in roles and branch tagging; exact permissions (e.g. Admin vs Reports) can be aligned with PRD in permission migrations.  
4. **Report Role**: “Report Role auto-selects matching role” for AM/DM can be implemented as a UI rule (e.g. when Role = Area Manager, set Report Role = Area Manager) and/or a backend default.

---

**Document Version**: 1.0  
**Last Updated**: March 3, 2026  
**Status**: Draft – No code or existing architecture/design document changes required at this stage.
