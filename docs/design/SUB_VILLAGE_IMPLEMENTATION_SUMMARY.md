# Sub Village Implementation - Summary Document

## Overview

This document provides a high-level summary of the Sub Village implementation requirements. The implementation involves:

1. Removing "village type" field from the upload Excel file
2. Adding "sub village" field to the upload Excel file
3. Creating a new `sub_village` table similar to `village` table with `village_id` reference
4. Creating APIs for sub_village similar to existing village APIs
5. Implementing automatic code generation for sub village codes when not provided

## Database Changes

### New Table: `sub_village`

A new table `sub_village` needs to be created with the following structure:

**Table Name**: `sub_village`

**Columns**:
- `id` (SERIAL PRIMARY KEY) - Auto-increment ID
- `name` (VARCHAR, NOT NULL) - Sub village name
- `code` (VARCHAR) - Sub village code
- `type` (VARCHAR) - Sub village type (inherited from village)
- `village_id` (BIGINT, FK to village(id)) - **Reference to parent village** (new field)
- `country_id` (BIGINT, FK to country(id)) - Reference to country
- `district_id` (BIGINT, FK to district(id)) - Reference to district
- `chiefdom_id` (BIGINT, FK to chiefdom(id)) - Reference to chiefdom
- `tenant_id` (BIGINT) - Tenant ID
- `created_by` (BIGINT) - Creator user ID
- `updated_by` (BIGINT) - Last updater user ID
- `created_at` (TIMESTAMP) - Creation timestamp
- `updated_at` (TIMESTAMP) - Last update timestamp
- `is_active` (BOOLEAN, default true) - Active status
- `is_deleted` (BOOLEAN, default false) - Deletion status

**Key Points**:
- Columns `health_facility_id`, `member_sequence`, and `household_sequence` are **NOT** included
- Additional `village_id` foreign key references the parent village
- Maintains same hierarchy references (country_id, district_id, chiefdom_id) as village
- Does **NOT** have its own sequence counters (uses parent village sequences if needed)
- Cannot be directly linked to health facilities (no health_facility_id column)

**Migration File**: `V{timestamp}__CREATE_SUB_VILLAGE_TABLE.sql`

## API Changes

### New Sub Village APIs

The following new APIs need to be created, mirroring the existing village APIs:

#### 1. Sub Village Controller APIs

**Base Path**: `/admin-service`

1. **GET `/sub-village/{id}`**
   - **Purpose**: Get sub village details by sub village ID
   - **Request**: Sub village ID as path variable
   - **Response**: SubVillageDTO with complete sub village details
   - **HTTP Method**: GET (RESTful design for simple read operation)

**Note**: Member sequence and household sequence APIs are **NOT** required for sub-village as sub-village does not have sequence counters.

#### 2. Data Controller APIs (Sub Village List Operations)

**Base Path**: `/admin-service`

2. **POST `/sub-villages-list`**
   - **Purpose**: Get list of sub villages based on search criteria
   - **Request**: DataRequestDTO with filters (countryId, districtId, chiefdomId, villageId, searchTerm)
   - **Response**: List of SubVillageDTO
   - **HTTP Method**: POST (used for complex filters in request body)

3. **GET `/village/{villageId}/sub-villages-list`**
   - **Purpose**: Get sub villages by parent village
   - **Request**: Village ID as path variable, optional query parameters (searchTerm, limit, skip)
   - **Response**: List of SubVillageDTO for the specified village
   - **HTTP Method**: GET (RESTful nested resource pattern)

4. **POST `/sub-villages-by-ids`**
   - **Purpose**: Get sub villages by a list of sub village IDs
   - **Request**: List of sub village IDs in request body
   - **Response**: List of SubVillageDTO matching the provided IDs
   - **HTTP Method**: POST (used to support large ID lists that may exceed URL length limits)

5. **POST `/unlinked-sub-villages-list`**
   - **Purpose**: Get sub villages not linked to health facilities
   - **Request**: DataRequestDTO with filters in request body
   - **Response**: List of unlinked SubVillageDTO
   - **HTTP Method**: POST (used for complex filters in request body)

6. **GET `/data/sub-villages/{villageId}`**
   - **Purpose**: Get all sub villages for a specific village ID
   - **Request**: Village ID as path variable
   - **Response**: List of SubVillageDTO
   - **HTTP Method**: GET (RESTful design for simple read operation)

### Modified Existing APIs

#### 1. Upload API: `/admin-service/region-details/upload-file`

**Changes**:
- **Remove**: "village type" field from allowed headers
- **Add**: "sub village" field to allowed headers
- **Add**: "sub village code" field (optional) to allowed headers
- **Behavior**: 
  - If sub village code is blank/invalid, automatically generate code (V001, V002, V003 pattern)
  - Do NOT skip rows with blank sub village codes (unlike village code validation)
  - Process sub village creation after village is created

**New Excel Format**:
- **Before**: Country | Country Code | District | District Code | Chiefdom | Chiefdom Code | Village | Village Code | Village Type
- **After**: Country | Country Code | District | District Code | Chiefdom | Chiefdom Code | Village | Village Code | Sub Village | Sub Village Code (Optional)

#### 2. Download API: `/admin-service/region-details/download-file`

**Changes**:
- **Remove**: "Village Type" column from downloaded Excel
- **Add**: "Sub Village" column to downloaded Excel
- **Include**: Sub village data in the downloaded file

#### 3. Fetch API: `/admin-service/region-details`

**Changes**:
- **Include**: Sub village data in region details response
- **Update**: Search functionality to include sub village names in search
- **Update**: Query to LEFT JOIN with sub_village table
- **Remove**: Village type from response (or keep for backward compatibility)

#### 4. Static Data API: `/spice-service/static-data/user-data`

**Changes**:
- **Location**: `spice-service/spice-service/src/main/java/com/mdtlabs/coreplatform/spiceservice/staticdata/service/impl/StaticDataServiceImpl.java`
- **Method**: `getUserStaticData()`
- **Changes**:
  - After setting villages in response, fetch sub villages for all villages
  - Call admin-service API to get sub villages by village IDs (batch call)
  - Add sub villages to response DTO
  - Map sub villages to their parent villages
- **Response DTO Update**: 
  - Update `StaticUserDataResponseDTO` to include sub villages
  - Add field: `Map<Long, List<SubVillageDTO>> subVillagesByVillage` or `List<SubVillageDTO> subVillages`
- **API Interface Update**:
  - Update `AdminServiceApiInterface` in spice-service to add method for getting sub villages by village IDs

## Sub Village Code Generation

### Automatic Code Generation Strategy

**When Code is Not Provided**:
- System automatically generates a unique code before creating sub village entity
- Pattern: Sequential numbering (V001, V002, V003, etc.)
- Format: Letter 'V' followed by 3-digit zero-padded sequential number
- Uniqueness: Codes must be unique within the same village
- Validation: Generated codes comply with 4-character alphanumeric format

**When Code is Invalid**:
- If provided code doesn't meet validation (4 characters, alphanumeric), it is replaced with auto-generated code
- Row processing continues (no rejection)

**Key Differences from Village Code**:
- Sub village codes are **optional** in Excel upload
- Blank codes **do NOT** cause row rejection
- Invalid codes are **replaced** with auto-generated codes
- Code generation ensures uniqueness within the same village

## Upload File Format Changes

### Current Format
| Country | Country Code | District | District Code | Chiefdom | Chiefdom Code | Village | Village Code | Village Type |
|---------|-------------|----------|--------------|----------|---------------|---------|--------------|--------------|

### New Format
| Country | Country Code | District | District Code | Chiefdom | Chiefdom Code | Village | Village Code | Sub Village | Sub Village Code (Optional) |
|---------|-------------|----------|--------------|----------|---------------|---------|--------------|-------------|------------------------------|

**Notes**:
- "Sub Village" column is **required**
- "Sub Village Code" column is **optional** - if not provided, code will be automatically generated
- If "Sub Village Code" is provided but invalid, it will be replaced with an auto-generated code

## Phase-Wise Implementation Plan

### Phase 1: Database and Entity Setup

**Objective**: Set up database schema and entity models

**Tasks**:
1. Create database migration file for `sub_village` table
2. Define table structure with all required columns and foreign key constraints
3. Create SubVillage entity class in common-service
4. Create SubVillageDTO class
5. Update constants (TableConstants, FieldConstants)
6. Create unit tests for entities and DTOs

**Deliverables**:
- Database migration file
- SubVillage entity class
- SubVillageDTO class
- Updated constants
- Unit tests for entities and DTOs

**Dependencies**: None

---

### Phase 2: Repository and Basic Service Layer

**Objective**: Implement data access layer and basic service methods

**Tasks**:
1. Create SubVillageRepository with custom query methods
2. Create SubVillageService interface
3. Create SubVillageServiceImpl with all methods
4. Implement `generateSubVillageCode()` method with V001, V002, V003 pattern
5. Add uniqueness check logic
6. Create unit tests for repository and service layer

**Deliverables**:
- SubVillageRepository with all queries
- SubVillageService interface
- SubVillageServiceImpl with all methods
- Code generation logic
- Unit tests for repository and service layer

**Dependencies**: Phase 1

---

### Phase 3: Upload and Download Functionality

**Objective**: Implement Excel file upload and download with sub village support

**Tasks**:
1. Update upload processing:
   - Remove village type from header validation
   - Add sub village to header validation
   - Extract sub village name and code from Excel
   - Implement code generation if code is blank/invalid
   - Create sub village handling logic
   - Ensure rows are not skipped for blank codes
2. Update download processing:
   - Replace village type column with sub village column
   - Include sub village data in downloaded Excel
3. Update repository queries to include sub_village table (LEFT JOIN)
4. Update constants for sub village
5. Create unit tests for upload/download functionality

**Deliverables**:
- Updated upload processing with sub village support
- Updated download processing with sub village data
- Updated repository queries
- Updated constants
- Unit tests for upload/download functionality

**Dependencies**: Phase 2

---

### Phase 4: API Implementation

**Objective**: Implement REST APIs for sub village operations

**Tasks**:
1. Create SubVillageController with endpoints:
   - `GET /sub-village/{id}` - Get sub village details endpoint (uses GET with path variable)
   - **Note**: Member sequence and household sequence endpoints are **NOT** required
2. Update DataController with sub village list endpoints:
   - `POST /sub-villages-list` - Sub villages list (uses POST for complex filters)
   - `GET /village/{villageId}/sub-villages-list` - Sub villages by village (uses GET with path variable and optional query parameters)
   - `POST /sub-villages-by-ids` - Sub villages by IDs (uses POST for large ID lists)
   - `POST /unlinked-sub-villages-list` - Unlinked sub villages (uses POST for complex filters)
   - `GET /data/sub-villages/{villageId}` - Sub villages by village ID (uses GET with path variable)
3. Update DataService and DataServiceImpl with sub village methods
4. Update region details API to include sub village data
5. Update Static Data Service for user-data API:
   - Modify `StaticDataServiceImpl.getUserStaticData()` to include sub villages
   - Fetch sub villages for all villages in response
   - Update `StaticUserDataResponseDTO` to include sub villages
   - Update `AdminServiceApiInterface` in spice-service to add sub village API method
6. Create unit tests for all API endpoints

**Deliverables**:
- SubVillageController with all endpoints
- Updated DataController with sub village endpoints
- Updated DataService and DataServiceImpl
- Updated region details API
- Unit tests for all API endpoints

**Dependencies**: Phase 2, Phase 3

---

### Phase 5: Unit Testing and Code Quality

**Objective**: Comprehensive unit test coverage and code quality improvements

**Tasks**:
1. Complete unit test coverage:
   - Entity and DTO tests (100% coverage)
   - Repository tests (all query methods)
   - Service layer tests (all business logic including edge cases)
   - Controller tests (all endpoints with success/error scenarios)
   - Upload/Download tests (various scenarios and edge cases)
2. Code quality improvements:
   - Achieve >80% code coverage
   - Fix code smells
   - Add JavaDoc comments
   - Review and refactor code
3. Create test data fixtures and test Excel files
4. Create all required unit test files

**Key Test Scenarios**:
- Code generation: No existing codes, with existing codes, gaps in sequence, sequence limit, concurrent generation
- Upload: Valid code, blank code, invalid code, multiple sub villages, duplicates, missing fields
- API: Get by ID (exists/not found), list operations, filters, error handling

**Deliverables**:
- Complete unit test suite (>80% coverage)
- All test files created and passing
- Code quality improvements
- JavaDoc documentation
- Test data fixtures

**Dependencies**: Phase 1-4

---

### Phase 6: Integration Testing

**Objective**: End-to-end testing of complete functionality

**Tasks**:
1. Upload integration tests:
   - Complete upload flow with sub villages
   - Various scenarios (all with codes, all without codes, mixed)
   - Large file upload performance test
2. Download integration tests:
   - Verify sub village column in downloaded file
   - Verify data accuracy
3. API integration tests:
   - End-to-end API testing
   - Data consistency verification
4. Database integration tests:
   - Foreign key constraints
   - Data integrity
   - Concurrent operations
5. Performance tests:
   - Large number of sub villages
   - Code generation performance
   - API response times

**Deliverables**:
- Integration test suite
- All integration tests passing
- Performance test results
- Test reports

**Dependencies**: Phase 5

---

### Phase 7: Documentation and Deployment Preparation

**Objective**: Finalize documentation and prepare for deployment

**Tasks**:
1. API documentation:
   - Update Swagger/OpenAPI documentation
   - Document all new sub village endpoints
   - Add request/response examples
   - Document error codes and messages
2. Code documentation:
   - Review and update JavaDoc comments
   - Document code generation algorithm
3. User documentation:
   - Update user guide for Excel upload format
   - Document sub village code auto-generation feature
   - Add examples and screenshots
4. Deployment preparation:
   - Database migration script ready
   - All tests passing
   - Code review completed
   - Deployment plan prepared
5. Final testing:
   - Smoke tests on staging
   - User acceptance testing (UAT)
   - Performance validation
   - Security review

**Deliverables**:
- Updated API documentation
- Updated user documentation
- Deployment checklist
- Deployment plan
- UAT sign-off

**Dependencies**: Phase 6

---

## Implementation Timeline Summary

| Phase | Dependencies |
|-------|--------------|
| Phase 1: Database and Entity Setup | None |
| Phase 2: Repository and Service Layer | Phase 1 |
| Phase 3: Upload/Download Functionality | Phase 2 |
| Phase 4: API Implementation | Phase 2, Phase 3 |
| Phase 5: Unit Testing | Phase 1-4 |
| Phase 6: Integration Testing | Phase 5 |
| Phase 7: Documentation and Deployment | Phase 6 |

**Note**: Phases can be partially parallelized (e.g., Phase 4 can start after Phase 3 core functionality is complete, while Phase 3 testing continues).

## Key Implementation Notes

### Sub Village Code Generation
- **Pattern**: Sequential numbering (V001, V002, V003, etc.)
- **Format**: 4 characters (letter 'V' + 3-digit zero-padded number)
- **Uniqueness**: Must be unique within the same village
- **Behavior**: Automatic generation when code is blank or invalid
- **No Row Rejection**: Unlike village codes, blank sub village codes do not cause row rejection

### Data Relationships
- Sub village maintains references to: village_id (parent), country_id, district_id, chiefdom_id
- Sub village does **NOT** have its own sequence counters (uses parent village sequences if needed)
- Sub village **cannot** be directly linked to health facilities (no health_facility_id column)
- Sub village can be linked to users similar to how villages are linked

### Backward Compatibility
- Village type column remains in database schema (for existing data)
- Only upload/download functionality removes village type from Excel format
- Existing village APIs remain unchanged

### Testing Requirements
- Unit tests for all new components (>80% coverage)
- Integration tests for end-to-end flows
- Performance tests for large data volumes
- Code generation edge case testing
- Upload/download scenario testing

---

## Document Version History

### Version 2.0 - Current

**Changes**:
- **Database**: Removed `health_facility_id`, `member_sequence`, and `household_sequence` columns from `sub_village` table
- **APIs Removed**: `POST /sub-village/member-sequence` and `POST /sub-village/household-sequence` (not required as sub village has no sequence counters)
- **APIs Changed to GET**: 
  - `POST /sub-village` → `GET /sub-village/{id}`
  - `POST /village/sub-villages-list` → `GET /village/{villageId}/sub-villages-list`
  - `POST /data/sub-villages/{villageId}` → `GET /data/sub-villages/{villageId}`
- **Static Data API**: Added sub village support to `/spice-service/static-data/user-data` endpoint

### Version 1.0 - Initial

**Content**: Initial document with full database schema and all APIs using POST method

