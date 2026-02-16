# Shasthya Shebika (SS) Assignment with Sub-Village Support - Summary Document

## Document Overview

**Version**: 1.0  
**Date**: February 2026  
**Status**: Draft  
**Related Document**: BRAC UHIS implementation on SPICE 3.0 PRD.docx - Use Case 9: Manage User and SS Assignment

---

## Table of Contents

1. [Overview](#overview)
2. [Database Changes](#database-changes)
3. [API Changes](#api-changes)
4. [Changes by Microservice](#changes-by-microservice)
5. [Data Flow Diagram](#data-flow-diagram)
6. [Entity Relationship Diagram](#entity-relationship-diagram)
7. [API Request/Response Flow](#api-requestresponse-flow)
8. [Phase-Wise Implementation Plan](#phase-wise-implementation-plan)
9. [Key Business Rules](#key-business-rules)
10. [Migration Files Summary](#migration-files-summary)
11. [Summary of Key Points](#summary-of-key-points)
12. [Appendix: Sample Response JSON](#appendix-sample-response-json)
13. [Document Version History](#document-version-history)

---

## Overview

This implementation adds Shasthya Shebika (SS) assignment functionality with sub-village support. SS are community health volunteers (data entities, not system users) assigned to Shastiya Kormi (SK) users. Each SS can be assigned multiple sub-villages, but each sub-village can only be assigned to one SS.

### Key Relationship Constraints

- ✅ **One SS → Multiple Sub-Villages**: One SS can be assigned to multiple sub-villages (one-to-many relationship)
- ✅ **One Sub-Village → One SS**: Each sub-village can only be assigned to one active SS (one-to-one constraint)

**Enforcement Mechanisms**:
1. **Database Level**: Partial unique index `uk_ss_sub_village_unique_active` on `sub_village_id` WHERE `is_deleted = false AND is_active = true`
2. **Application Level**: Service layer validation checks availability before assignment
3. **Exception Handling**: Clear error messages when attempting to assign already-assigned sub-villages

---

## Database Changes

### New Tables

#### 1. `shasthya_shebika`

**Purpose**: Store SS entities assigned to SK users

**Migration File**: `V2026_02_XX_001__CREATE_SHASTHYA_SHEBIKA_TABLE.sql`

**Complete SQL Script**:

```sql
CREATE TABLE shasthya_shebika (
  id SERIAL PRIMARY KEY,
  name VARCHAR NOT NULL,
  phone_number VARCHAR,
  ss_id VARCHAR NOT NULL,                    -- SS01, SS02, etc. (from metadata)
  shasthya_kormi_id BIGINT NOT NULL,         -- FK to user(id) - the SK user
  tenant_id BIGINT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT shasthya_shebika_shasthya_kormi_fk 
    FOREIGN KEY (shasthya_kormi_id) REFERENCES "user"(id),
  CONSTRAINT shasthya_shebika_ss_id_unique_per_sk 
    UNIQUE (shasthya_kormi_id, ss_id, is_deleted) 
    WHERE is_deleted = false
);

-- Indexes for performance
CREATE INDEX idx_shasthya_shebika_sk_id ON shasthya_shebika(shasthya_kormi_id);
CREATE INDEX idx_shasthya_shebika_active ON shasthya_shebika(is_active, is_deleted);
CREATE INDEX idx_shasthya_shebika_tenant ON shasthya_shebika(tenant_id);
```

#### 2. `ss_sub_village`

**Purpose**: Junction table for SS ↔ Sub-Village relationship

**Migration File**: `V2026_02_XX_002__CREATE_SS_SUB_VILLAGE_TABLE.sql`

**Complete SQL Script**:

```sql
CREATE TABLE ss_sub_village (
  id SERIAL PRIMARY KEY,
  shasthya_shebika_id BIGINT NOT NULL,       -- FK to shasthya_shebika(id)
  sub_village_id BIGINT NOT NULL,            -- FK to sub_village(id)
  tenant_id BIGINT,
  created_by BIGINT NOT NULL,
  updated_by BIGINT NOT NULL,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
  is_active BOOLEAN DEFAULT true,
  is_deleted BOOLEAN DEFAULT false,
  CONSTRAINT ss_sub_village_ss_fk 
    FOREIGN KEY (shasthya_shebika_id) REFERENCES shasthya_shebika(id),
  CONSTRAINT ss_sub_village_sub_village_fk 
    FOREIGN KEY (sub_village_id) REFERENCES sub_village(id)
);

-- Partial unique index: Ensures one active SS per sub-village
-- This allows: One SS → Multiple sub-villages (one-to-many)
-- This prevents: Multiple SS → One sub-village (one-to-one constraint)
CREATE UNIQUE INDEX uk_ss_sub_village_unique_active 
  ON ss_sub_village(sub_village_id) 
  WHERE is_deleted = false AND is_active = true;

-- Indexes for performance
CREATE INDEX idx_ss_sub_village_ss_id ON ss_sub_village(shasthya_shebika_id);
CREATE INDEX idx_ss_sub_village_sub_village_id ON ss_sub_village(sub_village_id);
CREATE INDEX idx_ss_sub_village_active ON ss_sub_village(is_active, is_deleted);
```

### Metadata Updates

#### 3. `meta` Table

**Purpose**: Store SS ID prefix values (SS01 to SS50)

**Migration File**: `V2026_02_XX_003__INSERT_SS_PREFIX_METADATA.sql`

**Complete SQL Script**:

```sql
-- Insert SS ID metadata (SS01 to SS50)
INSERT INTO public.meta ("name", display_order, "type", created_by, updated_by) 
VALUES 
  ('SS01', 1, 'Shasthya Shebika Prefix', 1, 1),
  ('SS02', 2, 'Shasthya Shebika Prefix', 1, 1),
  ('SS03', 3, 'Shasthya Shebika Prefix', 1, 1),
  ('SS04', 4, 'Shasthya Shebika Prefix', 1, 1),
  ('SS05', 5, 'Shasthya Shebika Prefix', 1, 1),
  ('SS06', 6, 'Shasthya Shebika Prefix', 1, 1),
  ('SS07', 7, 'Shasthya Shebika Prefix', 1, 1),
  ('SS08', 8, 'Shasthya Shebika Prefix', 1, 1),
  ('SS09', 9, 'Shasthya Shebika Prefix', 1, 1),
  ('SS10', 10, 'Shasthya Shebika Prefix', 1, 1),
  ('SS11', 11, 'Shasthya Shebika Prefix', 1, 1),
  ('SS12', 12, 'Shasthya Shebika Prefix', 1, 1),
  ('SS13', 13, 'Shasthya Shebika Prefix', 1, 1),
  ('SS14', 14, 'Shasthya Shebika Prefix', 1, 1),
  ('SS15', 15, 'Shasthya Shebika Prefix', 1, 1),
  ('SS16', 16, 'Shasthya Shebika Prefix', 1, 1),
  ('SS17', 17, 'Shasthya Shebika Prefix', 1, 1),
  ('SS18', 18, 'Shasthya Shebika Prefix', 1, 1),
  ('SS19', 19, 'Shasthya Shebika Prefix', 1, 1),
  ('SS20', 20, 'Shasthya Shebika Prefix', 1, 1),
  ('SS21', 21, 'Shasthya Shebika Prefix', 1, 1),
  ('SS22', 22, 'Shasthya Shebika Prefix', 1, 1),
  ('SS23', 23, 'Shasthya Shebika Prefix', 1, 1),
  ('SS24', 24, 'Shasthya Shebika Prefix', 1, 1),
  ('SS25', 25, 'Shasthya Shebika Prefix', 1, 1),
  ('SS26', 26, 'Shasthya Shebika Prefix', 1, 1),
  ('SS27', 27, 'Shasthya Shebika Prefix', 1, 1),
  ('SS28', 28, 'Shasthya Shebika Prefix', 1, 1),
  ('SS29', 29, 'Shasthya Shebika Prefix', 1, 1),
  ('SS30', 30, 'Shasthya Shebika Prefix', 1, 1),
  ('SS31', 31, 'Shasthya Shebika Prefix', 1, 1),
  ('SS32', 32, 'Shasthya Shebika Prefix', 1, 1),
  ('SS33', 33, 'Shasthya Shebika Prefix', 1, 1),
  ('SS34', 34, 'Shasthya Shebika Prefix', 1, 1),
  ('SS35', 35, 'Shasthya Shebika Prefix', 1, 1),
  ('SS36', 36, 'Shasthya Shebika Prefix', 1, 1),
  ('SS37', 37, 'Shasthya Shebika Prefix', 1, 1),
  ('SS38', 38, 'Shasthya Shebika Prefix', 1, 1),
  ('SS39', 39, 'Shasthya Shebika Prefix', 1, 1),
  ('SS40', 40, 'Shasthya Shebika Prefix', 1, 1),
  ('SS41', 41, 'Shasthya Shebika Prefix', 1, 1),
  ('SS42', 42, 'Shasthya Shebika Prefix', 1, 1),
  ('SS43', 43, 'Shasthya Shebika Prefix', 1, 1),
  ('SS44', 44, 'Shasthya Shebika Prefix', 1, 1),
  ('SS45', 45, 'Shasthya Shebika Prefix', 1, 1),
  ('SS46', 46, 'Shasthya Shebika Prefix', 1, 1),
  ('SS47', 47, 'Shasthya Shebika Prefix', 1, 1),
  ('SS48', 48, 'Shasthya Shebika Prefix', 1, 1),
  ('SS49', 49, 'Shasthya Shebika Prefix', 1, 1),
  ('SS50', 50, 'Shasthya Shebika Prefix', 1, 1)
ON CONFLICT DO NOTHING;
```

**Note**: Format is SS01-SS50 (with leading zero) as per requirement, not SS1-SS50.

#### 4. `role` Table

**Purpose**: Add SHASTIYA_KORMI role for Shastiya Kormi users

**Migration File**: `V2026_02_XX_004__INSERT_SHASTIYA_KORMI_ROLE.sql`

**Complete SQL Script**:

```sql
-- Insert SHASTIYA_KORMI role (if not exists)
INSERT INTO public."role"
("name", "level", display_name, suite_access_name, group_name, is_active, is_deleted, app_types, created_by, updated_by)
SELECT 'SHASTIYA_KORMI', 40, 'Shastiya Kormi', 'mob', 'SPICE', true, false, '{COMMUNITY}', 1, 1
WHERE NOT EXISTS (
    SELECT 1 FROM public."role" WHERE "name" = 'SHASTIYA_KORMI'
);
```

**Note**: This role is checked before insertion to avoid duplicates if it already exists.

#### 5. `api_role_permission` Table

**Purpose**: Add API role permissions for SS management

**Migration File**: `V2026_02_XX_005__INSERT_SS_API_ROLE_PERMISSIONS.sql`

**Complete SQL Script**:

```sql
-- API role permissions for SS management
INSERT INTO public.api_role_permission
("method", api, roles, service_name, "type") VALUES
  ('POST', '/shasthya-shebika/create', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('PUT', '/shasthya-shebika/update', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('PUT', '/shasthya-shebika/remove', '{SUPER_ADMIN}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('POST', '/shasthya-shebika/by-shasthya-kormi-id', '{SUPER_ADMIN,SHASTIYA_KORMI}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('GET', '/shasthya-shebika/{id}/sub-villages', '{SUPER_ADMIN,SHASTIYA_KORMI}', 'ADMIN_SERVICE', 'API_PERMISSION'),
  ('GET', '/meta/get-ss-prefix', '{SUPER_ADMIN,SHASTIYA_KORMI}', 'SPICE_SERVICE', 'API_PERMISSION');
```

**Note**: 
- `ADMINISTRATOR` role is not used in existing system - only `SUPER_ADMIN` is used
- Roles are stored as PostgreSQL array format: `'{SUPER_ADMIN,SHASTIYA_KORMI}'`
- API paths do NOT include service prefix (e.g., `/shasthya-shebika/create` not `/admin-service/shasthya-shebika/create`)
- `service_name` field indicates which service the API belongs to: 'ADMIN_SERVICE' or 'SPICE_SERVICE'
- `type` field is 'API_PERMISSION' for regular API endpoints

---

## API Changes

### Admin Service APIs (New)

| Method | Endpoint | Purpose | Roles |
|--------|----------|---------|-------|
| POST | `/admin-service/shasthya-shebika/create` | Create SS with sub-village assignments | SUPER_ADMIN |
| PUT | `/admin-service/shasthya-shebika/update/{id}` | Update SS and reassign sub-villages | SUPER_ADMIN |
| POST | `/admin-service/shasthya-shebika/by-shasthya-kormi-id` | Get SS by SK user IDs (batch) | SUPER_ADMIN, SHASTIYA_KORMI |
| GET | `/admin-service/shasthya-shebika/{id}/sub-villages` | Get sub-villages assigned to SS | SUPER_ADMIN, SHASTIYA_KORMI |
| PUT | `/admin-service/shasthya-shebika/remove` | Soft delete SS | SUPER_ADMIN |

**Note**: All sub-village list APIs now include SS information in responses (if assigned):
- `POST /admin-service/sub-villages-list`
- `POST /admin-service/sub-villages-by-ids`
- `GET /admin-service/village/{villageId}/sub-villages-list`
- `POST /admin-service/sub-villages-by-village-ids`
- `GET /admin-service/data/sub-villages/{villageId}`

Each sub-village in the response includes optional fields: `assignedShasthyaShebikaId`, `assignedShasthyaShebikaName`, `assignedShasthyaShebikaSsId` (null if no SS assigned).

### SPICE Service APIs (New/Modified)

| Method | Endpoint | Purpose | Changes |
|--------|----------|---------|---------|
| GET | `/spice-service/meta/get-ss-prefix` | Get SS ID metadata (SS01-SS50) | **New endpoint** |
| POST | `/spice-service/static-data/user-data` | Get user static data | **Modified**: Added `shasthyaShebikas` and `subVillages` fields |

### Static Data API Response Changes

**Endpoint**: `POST /spice-service/static-data/user-data`

**New Fields in `StaticUserDataResponseDTO`**:
- `shasthyaShebikas`: `List<ShasthyaShebikaDTO>` - SS assigned to current SK user (null for non-SK users)
- `subVillages`: `List<SubVillageDTO>` - All sub-villages for the user's villages

**Response Behavior**:
- For `SHASTIYA_KORMI` role users: `shasthyaShebikas` contains list of assigned SS with their sub-villages
- For other roles: `shasthyaShebikas` is `null`
- `subVillages` is populated for all users (not role-specific)

---

## Changes by Microservice

### 1. Admin Service (`spice-service/admin-service`)

**New Components**:
- `ShasthyaShebikaController` - REST controller for SS management endpoints
- `ShasthyaShebikaService` / `ShasthyaShebikaServiceImpl` - Business logic layer
- `ShasthyaShebikaRepository` - Data access layer for SS entities
- `SsSubVillageRepository` - Data access layer for SS-sub-village junction table

**Modified Components**:
- `SubVillageService` / `SubVillageServiceImpl` - **NEW**: Populate SS information in sub-village responses
- `SubVillageDTO` - **NEW**: Add optional fields for SS information (`assignedShasthyaShebikaId`, `assignedShasthyaShebikaName`, `assignedShasthyaShebikaSsId`)
- `SsSubVillageRepository` - **NEW**: Add batch query method `findShasthyaShebikaBySubVillageIds()` for performance optimization

**Database Migrations**:
- 4 migration files (tables, metadata, permissions)

**Key Responsibilities**:
- CRUD operations for SS entities
- Sub-village assignment management
- Validation and business rule enforcement
- Inter-service API endpoints for SPICE service
- **NEW**: Populate SS information in all sub-village API responses (bidirectional navigation)

---

### 2. SPICE Service (`spice-service/spice-service`)

**New Components**:
- `MetaController.getShasthyaShebikaPrefix()` - SS prefix metadata endpoint (if not exists)

**Modified Components**:
- `StaticDataServiceImpl.getUserStaticData()` - Fetch SS and sub-villages for SK users
- `StaticUserDataResponseDTO` - Add new fields for SS and sub-village data
- `AdminServiceApiInterface` - Add inter-service API method declarations

**Inter-Service Calls**:
- `POST /shasthya-shebika/by-shasthya-kormi-id` - Get SS by SK user IDs
- `POST /sub-village/by-village-ids` - Get sub-villages by village IDs

**Key Responsibilities**:
- Integrate SS data into static data API
- Fetch sub-villages for all villages
- Role-based SS data population

---

### 3. Common Service (`common-service`)

**New Components**:
- `ShasthyaShebika` entity - JPA entity for SS table
- `SsSubVillage` entity - JPA entity for junction table
- `ShasthyaShebikaDTO` - DTO for SS data transfer
- `ShasthyaShebikaAssignmentDTO` - DTO for SS creation/update with sub-villages
- `SubVillageDTO` - DTO for sub-village data (if not exists)

**Modified Components**:
- `TableConstants` - Add `TABLE_SHASTHYA_SHEBIKA`, `TABLE_SS_SUB_VILLAGE` constants
- `FieldConstants` - Add field name constants (`SS_ID`, `SHASTHYA_SHEBIKA_ID`, etc.)
- `Constants` - Add SS-related constants (`ROLE_SHASTIYA_KORMI`, `SHASTHYA_SHEBIKA_PREFIX`)
- `SubVillageDTO` - **NEW**: Add optional fields for SS information:
  - `assignedShasthyaShebikaId` (Long)
  - `assignedShasthyaShebikaName` (String)
  - `assignedShasthyaShebikaSsId` (String)

**Key Responsibilities**:
- Shared entity definitions
- Common DTOs for inter-service communication
- Shared constants
- **NEW**: Support bidirectional navigation (Sub-Village → SS) via DTO fields

---

### 4. User Service (`user-service`)

**Modified Components**:
- None (SS are not users, they're data entities)

**Note**: User Service may need updates for user management UI to support SS assignment, but this is out of scope for backend implementation.

---

## Data Flow Diagram

```mermaid
graph TB
    subgraph "Admin Service"
        AC[ShasthyaShebikaController]
        AS[ShasthyaShebikaService]
        AR[ShasthyaShebikaRepository]
        SSR[SsSubVillageRepository]
        DB1[(shasthya_shebika)]
        DB2[(ss_sub_village)]
        DB3[(meta)]
    end
    
    subgraph "SPICE Service"
        SC[StaticDataController]
        SS[StaticDataServiceImpl]
        AI[AdminServiceApiInterface]
    end
    
    subgraph "Common Service"
        SE[ShasthyaShebika Entity]
        SSE[SsSubVillage Entity]
        DTO[DTOs]
    end
    
    subgraph "Mobile App"
        MA[Mobile Client]
    end
    
    AC --> AS
    AS --> AR
    AS --> SSR
    AR --> DB1
    SSR --> DB2
    AS --> DB3
    
    MA --> SC
    SC --> SS
    SS --> AI
    AI --> AC
    
    AS --> SE
    AS --> DTO
    SS --> DTO
    
    style DB1 fill:#e1f5ff
    style DB2 fill:#e1f5ff
    style DB3 fill:#e1f5ff
```

---

## Entity Relationship Diagram

```mermaid
erDiagram
    USER ||--o{ SHASTHYA_SHEBIKA : "assigned to"
    SHASTHYA_SHEBIKA ||--o{ SS_SUB_VILLAGE : "has"
    SUB_VILLAGE ||--|| SS_SUB_VILLAGE : "assigned to"
    VILLAGE ||--o{ SUB_VILLAGE : "contains"
    META ||--o{ SHASTHYA_SHEBIKA : "provides ss_id"
    
    USER {
        bigint id PK
        string username
        string role
    }
    
    SHASTHYA_SHEBIKA {
        bigint id PK
        string name
        string phone_number
        string ss_id "SS01-SS50"
        bigint shasthya_kormi_id FK
        boolean is_active
        boolean is_deleted
    }
    
    SS_SUB_VILLAGE {
        bigint id PK
        bigint shasthya_shebika_id FK
        bigint sub_village_id FK "UNIQUE"
        boolean is_active
        boolean is_deleted
    }
    
    SUB_VILLAGE {
        bigint id PK
        string name
        string code
        bigint village_id FK
    }
    
    VILLAGE {
        bigint id PK
        string name
        string code
    }
    
    META {
        bigint id PK
        string name "SS01-SS50"
        string type "Shasthya Shebika Prefix"
        int display_order
    }
```

---

## API Request/Response Flow

```mermaid
sequenceDiagram
    participant MA as Mobile App
    participant SC as SPICE Service<br/>StaticDataController
    participant SS as StaticDataService
    participant AI as AdminServiceApiInterface
    participant AC as Admin Service<br/>ShasthyaShebikaController
    participant AS as ShasthyaShebikaService
    participant DB as Database

    MA->>SC: POST /static-data/user-data
    SC->>SS: getUserStaticData()
    
    Note over SS: Fetch existing data<br/>(villages, facilities, etc.)
    
    SS->>AI: getSubVillagesByVillageIds(villageIds)
    AI->>AC: POST /sub-village/by-village-ids
    AC->>DB: Query sub_village table
    DB-->>AC: List<SubVillageDTO>
    AC-->>AI: List<SubVillageDTO>
    AI-->>SS: subVillages
    
    alt User is SHASTIYA_KORMI
        SS->>AI: getSsBySkIds([userId])
        AI->>AC: POST /shasthya-shebika/by-shasthya-kormi-id
        AC->>AS: getByShasthyaKormiId([userId])
        AS->>DB: Query shasthya_shebika + ss_sub_village
        DB-->>AS: SS data with sub-villages
        AS-->>AC: Map<userId, List<ShasthyaShebikaDTO>>
        AC-->>AI: SS list
        AI-->>SS: shasthyaShebikas
    end
    
    SS-->>SC: StaticUserDataResponseDTO
    SC-->>MA: JSON Response with SS & Sub-Villages
```

---

## Phase-Wise Implementation Plan

### Phase 1: Database and Entity Setup

**Deliverables**:
- 5 migration files (tables, metadata, role, permissions)
- `ShasthyaShebika` entity
- `SsSubVillage` entity
- DTOs (`ShasthyaShebikaDTO`, `ShasthyaShebikaAssignmentDTO`)
- Updated constants (`TableConstants`, `FieldConstants`, `Constants`)

**Dependencies**: None

---

### Phase 2: Repository and Service Layer

**Deliverables**:
- `ShasthyaShebikaRepository` with query methods
- `SsSubVillageRepository` with query methods
- `ShasthyaShebikaService` interface
- `ShasthyaShebikaServiceImpl` with all business logic
- Unit tests (>80% coverage)

**Dependencies**: Phase 1

---

### Phase 3: API Implementation

**Deliverables**:
- `ShasthyaShebikaController` with all endpoints
- `MetaController.getShasthyaShebikaPrefix()` endpoint
- Updated `AdminServiceApiInterface` in SPICE service
- Controller unit tests

**Dependencies**: Phase 2

---

### Phase 4: Static Data API Integration

**Deliverables**:
- Updated `StaticUserDataResponseDTO` with new fields
- Updated `StaticDataServiceImpl.getUserStaticData()` method
- Updated `AdminServiceApiInterface` with inter-service methods

**Dependencies**: Phase 2, Phase 3

---

### Phase 5: User Management Integration and Sub-Village SS Association

**Tasks**:
1. Update user creation/update flows (if needed)
2. Update user DTOs (if needed)
3. **Update SubVillageDTO** (NEW):
   - Add optional fields: `assignedShasthyaShebikaId`, `assignedShasthyaShebikaName`, `assignedShasthyaShebikaSsId`
   - Enable bidirectional navigation: Sub-Village → SS
4. **Update SubVillageService** (NEW):
   - Modify all sub-village fetch methods to populate SS information using batch queries
   - Add helper method for SS info population
5. **Update SsSubVillageRepository** (NEW):
   - Add batch query method: `findShasthyaShebikaBySubVillageIds()`
6. **Update Static Data API** (NEW):
   - Include SS information in sub-village responses
7. UI integration support (if applicable)

**Deliverables**:
- Updated user creation/update flows (if needed)
- Updated user DTOs (if needed)
- Updated `SubVillageDTO` with SS information fields
- Updated `SubVillageService` with SS population logic
- Updated `SsSubVillageRepository` with batch query method
- Updated static data API to include SS info in sub-villages
- UI integration support (if applicable)

**Dependencies**: Phase 2, Phase 3

---

### Phase 6: Testing and Documentation

**Deliverables**:
- Complete unit test suite (>80% coverage)
- API documentation (Swagger)
- JavaDoc comments
- User guide updates

**Dependencies**: Phases 1-5

---

### Phase 7: Integration and Functional Testing

**Deliverables**:
- End-to-end integration tests for all SS management APIs
- Inter-service integration tests (Admin Service ↔ SPICE Service)
- Static data API integration tests with SS and sub-village data
- Functional test scenarios:
  - SS creation with sub-village assignments
  - SS update and sub-village reassignment
  - Sub-village constraint validation (one sub-village = one SS)
  - SS ID uniqueness validation per SK user
  - Role-based access control testing (SUPER_ADMIN vs SHASTIYA_KORMI)
  - Soft delete functionality
- Database constraint validation tests
- Performance testing for batch operations
- Test data cleanup scripts

**Dependencies**: Phases 1-6

---

## Key Business Rules

1. **SS ID Format**: SS01-SS50 (with leading zero, from metadata)
2. **SS ID Uniqueness**: Same SS ID cannot be assigned twice to same SK user
3. **Sub-Village Constraint**: One sub-village = one SS (enforced by database unique index)
4. **SS Assignment**: One SS can have multiple sub-villages
5. **Role-Based Data**: SS data only returned for `SHASTIYA_KORMI` role users
6. **Soft Delete**: All deletions are soft (is_deleted = true, is_active = false)

---

## Migration Files Summary

| Sequence | Migration File | Purpose |
|----------|---------------|---------|
| 001 | `V2026_02_XX_001__CREATE_SHASTHYA_SHEBIKA_TABLE.sql` | Create SS table |
| 002 | `V2026_02_XX_002__CREATE_SS_SUB_VILLAGE_TABLE.sql` | Create junction table |
| 003 | `V2026_02_XX_003__INSERT_SS_PREFIX_METADATA.sql` | Insert SS01-SS50 metadata into meta table |
| 004 | `V2026_02_XX_004__INSERT_SHASTIYA_KORMI_ROLE.sql` | Add SHASTIYA_KORMI role |
| 005 | `V2026_02_XX_005__INSERT_SS_API_ROLE_PERMISSIONS.sql` | Add API permissions |

**Note**: Replace `XX` with actual day of month when creating files.

**Migration File Naming Convention**: 
Follow Flyway naming pattern: `V{YYYY}_{MM}_{DD}_{###}__{DESCRIPTION}.sql`

**Example**: `V2026_02_15_000__CREATE_SHASTHYA_SHEBIKA_TABLE.sql`

---

## Summary of Key Points

### What This Implementation Adds

1. **SS Management**: Complete CRUD operations for Shasthya Shebika entities
2. **Sub-Village Assignment**: Ability to assign multiple sub-villages to each SS
3. **Constraint Enforcement**: Database-level enforcement of one sub-village = one SS rule
4. **Metadata Integration**: SS IDs sourced from metadata table (SS01-SS50)
5. **Static Data Integration**: SS and sub-village data available in mobile app static data API

### Critical Design Decisions

1. **SS as Data Entities**: SS are NOT system users - they cannot log in
2. **One-to-One Constraint**: Each sub-village can only be assigned to one SS (enforced at database level)
3. **Role-Based Access**: SS data only visible to SK users in static data API
4. **Soft Delete Pattern**: All deletions are soft to maintain data integrity

### Integration Points

1. **Admin Service ↔ SPICE Service**: Inter-service calls for SS and sub-village data
2. **Static Data API**: Enhanced response includes SS and sub-village information
3. **Metadata System**: SS IDs managed through existing metadata infrastructure

---

## Appendix: Sample Response JSON

### Static Data API Response Examples

**Endpoint**: `POST /spice-service/static-data/user-data`

#### Response for SK User (Shastiya Kormi)

```json
{
  "data": {
    "userProfile": {
      "id": 123,
      "firstName": "Mohammad",
      "lastName": "Hasan",
      "username": "mhasan",
      "roles": [
        {
          "id": 5,
          "name": "SHASTIYA_KORMI"
        }
      ],
      "villages": [
        {
          "id": 10,
          "name": "Union A",
          "code": "U001"
        },
        {
          "id": 11,
          "name": "Union B",
          "code": "U002"
        }
      ]
    },
    "villages": [
      {
        "id": 10,
        "name": "Union A",
        "code": "U001",
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8
      },
      {
        "id": 11,
        "name": "Union B",
        "code": "U002",
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8
      }
    ],
    "subVillages": [
      {
        "id": 101,
        "name": "Sub Village 1",
        "code": "V001",
        "villageId": 10,
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8
      },
      {
        "id": 102,
        "name": "Sub Village 2",
        "code": "V002",
        "villageId": 10,
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8,
        "assignedShasthyaShebikaId": 456,
        "assignedShasthyaShebikaName": "Rashida Begum",
        "assignedShasthyaShebikaSsId": "SS01"
      },
      {
        "id": 103,
        "name": "Sub Village 3",
        "code": "V003",
        "villageId": 10,
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8,
        "assignedShasthyaShebikaId": 457,
        "assignedShasthyaShebikaName": "Fatima Khatun",
        "assignedShasthyaShebikaSsId": "SS02"
      },
      {
        "id": 104,
        "name": "Sub Village 4",
        "code": "V004",
        "villageId": 11,
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8,
        "assignedShasthyaShebikaId": 457,
        "assignedShasthyaShebikaName": "Fatima Khatun",
        "assignedShasthyaShebikaSsId": "SS02"
      },
      {
        "id": 105,
        "name": "Sub Village 5",
        "code": "V005",
        "villageId": 11,
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8,
        "assignedShasthyaShebikaId": 458,
        "assignedShasthyaShebikaName": "Ayesha Begum",
        "assignedShasthyaShebikaSsId": "SS03"
      }
    ],
    "shasthyaShebikas": [
      {
        "id": 456,
        "name": "Rashida Begum",
        "phoneNumber": "+8801712345678",
        "ssId": "SS01",
        "shasthyaKormiId": 123,
        "shasthyaKormiName": "Mohammad Hasan",
        "subVillages": [
          {
            "id": 101,
            "name": "Sub Village 1",
            "code": "V001",
            "villageId": 10
          },
          {
            "id": 102,
            "name": "Sub Village 2",
            "code": "V002",
            "villageId": 10
          }
        ]
      },
      {
        "id": 457,
        "name": "Fatima Khatun",
        "phoneNumber": "+8801712345679",
        "ssId": "SS02",
        "shasthyaKormiId": 123,
        "shasthyaKormiName": "Mohammad Hasan",
        "subVillages": [
          {
            "id": 103,
            "name": "Sub Village 3",
            "code": "V003",
            "villageId": 10
          },
          {
            "id": 104,
            "name": "Sub Village 4",
            "code": "V004",
            "villageId": 11
          }
        ]
      },
      {
        "id": 458,
        "name": "Ayesha Begum",
        "phoneNumber": "+8801712345680",
        "ssId": "SS03",
        "shasthyaKormiId": 123,
        "shasthyaKormiName": "Mohammad Hasan",
        "subVillages": [
          {
            "id": 105,
            "name": "Sub Village 5",
            "code": "V005",
            "villageId": 11
          }
        ]
      }
    ],
    "defaultHealthFacility": {
      "id": 50,
      "name": "Community Clinic - Union A",
      "tenantId": 100
    },
    "healthFacilities": [
      {
        "id": 50,
        "name": "Community Clinic - Union A",
        "tenantId": 100
      }
    ],
    "clinicalWorkflows": [
      {
        "id": 1,
        "name": "ANC Assessment",
        "type": "ASSESSMENT"
      },
      {
        "id": 2,
        "name": "PNC Assessment",
        "type": "ASSESSMENT"
      }
    ],
    "workflowIds": [1, 2],
    "cultures": [
      {
        "id": 1,
        "name": "English",
        "code": "en"
      },
      {
        "id": 2,
        "name": "Bangla",
        "code": "bn"
      }
    ],
    "identityTypes": [
      {
        "name": "National ID",
        "value": "NID"
      },
      {
        "name": "Birth Registration Number",
        "value": "BRN"
      }
    ],
    "programs": [],
    "remainingAttemptsCount": 5
  },
  "message": "User static data retrieved successfully",
  "statusCode": 200
}
```

#### Response for Non-SK User (e.g., Administrator)

```json
{
  "data": {
    "userProfile": {
      "id": 1,
      "firstName": "Admin",
      "lastName": "User",
      "username": "admin",
      "roles": [
        {
          "id": 1,
          "name": "SUPER_ADMIN"
        }
      ]
    },
    "villages": [
      {
        "id": 10,
        "name": "Union A",
        "code": "U001"
      },
      {
        "id": 11,
        "name": "Union B",
        "code": "U002"
      }
    ],
    "subVillages": [
      {
        "id": 101,
        "name": "Sub Village 1",
        "code": "V001",
        "villageId": 10,
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8,
        "assignedShasthyaShebikaId": null,
        "assignedShasthyaShebikaName": null,
        "assignedShasthyaShebikaSsId": null
      },
      {
        "id": 102,
        "name": "Sub Village 2",
        "code": "V002",
        "villageId": 10,
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8,
        "assignedShasthyaShebikaId": null,
        "assignedShasthyaShebikaName": null,
        "assignedShasthyaShebikaSsId": null
      },
      {
        "id": 104,
        "name": "Sub Village 4",
        "code": "V004",
        "villageId": 11,
        "countryId": 1,
        "districtId": 5,
        "chiefdomId": 8,
        "assignedShasthyaShebikaId": 457,
        "assignedShasthyaShebikaName": "Fatima Khatun",
        "assignedShasthyaShebikaSsId": "SS02"
      }
    ],
    "shasthyaShebikas": null,
    "defaultHealthFacility": {
      "id": 50,
      "name": "Community Clinic - Union A"
    },
    "healthFacilities": [],
    "clinicalWorkflows": [],
    "workflowIds": [],
    "cultures": [],
    "identityTypes": [],
    "programs": [],
    "remainingAttemptsCount": 5
  },
  "message": "User static data retrieved successfully",
  "statusCode": 200
}
```

### Key Changes Highlighted

1. **`shasthyaShebikas`** (NEW): 
   - Array of SS assigned to the current SK user
   - Only populated for users with `SHASTIYA_KORMI` role
   - Each SS includes basic info (id, name, phoneNumber, ssId) and assigned sub-villages with full details
   - `null` for non-SK users

2. **`subVillages`** (NEW):
   - Array of all sub-villages for the user's villages
   - Each sub-village includes: `id`, `name`, `code`, `villageId`, `countryId`, `districtId`, `chiefdomId`
   - **NEW**: Each sub-village also includes SS information if assigned:
     - `assignedShasthyaShebikaId`: SS ID (if assigned, null otherwise)
     - `assignedShasthyaShebikaName`: SS name (if assigned, null otherwise)
     - `assignedShasthyaShebikaSsId`: SS code like "SS01" (if assigned, null otherwise)
   - Available for all users (not role-specific)
   - Mobile app can filter/group by `villageId` for hierarchical display
   - Mobile app can identify which SS is assigned to each sub-village

3. **SS Sub-Village Assignment**:
   - Each SS in `shasthyaShebikas` array contains `subVillages` array
   - Shows which sub-villages are assigned to each SS
   - Enables mobile app to filter households by SS and sub-village

### Usage in Mobile App

- SK users can see all their assigned SS
- For each SS, see which sub-villages they cover
- When registering households, filter sub-villages by selected SS
- Filter/group sub-villages by `villageId` for hierarchical display

---

## Document Version History

### Version 1.0 - Current

**Changes**:
- Database schema: `shasthya_shebika` and `ss_sub_village` tables with sub-village assignment support
- Role and permissions: Added SHASTIYA_KORMI role and API permissions
- Metadata: Inserted SS01-SS50 prefixes into meta table
- APIs: 5 new Admin Service endpoints + 1 SPICE Service endpoint + static data API modification
- Constraints: One sub-village = one SS enforced via partial unique index
- Integration: Inter-service calls between Admin Service and SPICE Service
- Documentation: Sample JSON responses for static data API
- Testing: 7-phase implementation plan with integration and functional testing phases

