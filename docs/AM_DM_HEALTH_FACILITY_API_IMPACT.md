# Area Manager & Divisional Manager — Health Facility API Impact

This document lists **health-facility-related APIs** affected by geographic access for **Area Manager (AREA_MANAGER)** and **Divisional Manager (DIVISIONAL_MANAGER)**, with **current implementation status** as of the codebase.

Use it together with:

- [AM_DM_USER_API_IMPACT.md](./AM_DM_USER_API_IMPACT.md) — user management APIs
- [design/BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md](./design/BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md) — roles, junction tables, report filters
- [../../docs/geoscope/README.md](../../docs/geoscope/README.md) — GeoScope architecture and enforcement patterns
- [uhis-db-changes.md](./uhis-db-changes.md) — `user_chiefdom`, `user_district`, `user_branch` migrations

---

## Implementation status (summary)

| Area | Status | Notes |
|------|--------|-------|
| **GeoScopeService (admin-service)** | ✅ Done | `adminservice/service/geoscope/GeoScopeServiceImpl.java` |
| **GeoScopeService (user-service)** | ✅ Done | `userservice/service/geoscope/GeoScopeServiceImpl.java` (HF create + shared district/chiefdom rules) |
| **Tier 1 — Core HF CRUD** | ✅ Done | List, details, create, update, delete, activate, deactivate, validate, filter-list |
| **Tier 3 — Org wrappers** | ⚠️ Partial | Create scoped in user-service; delete/update rely on admin-service downstream checks |
| **Tier 2 — HF user APIs** | ⚠️ Partial | Proxies delegate to user-service (`assertUserRequestInScope`); no direct HF geo check in admin proxy |
| **Tier 4 — Dropdown/support APIs** | ❌ Not done | `district-list`, `chiefdom-list`, `villages-list`, `unlinked-villages-list`, etc. |
| **Tier 4 — Report filter helpers** | ⚠️ Partial | `tagged-chiefdoms` / `tagged-branches` scoped; `tagged-districts` for AM still reads `user_district` |
| **Frontend routes/menu** | ✅ Done | `spice_web/src/routes.tsx` includes `AM_DM`; Flyway menu rows in `V2026_06_02_*` |
| **api_role_permission for HF** | ❌ Not done | AM/DM still rely on `WEB_BYPASS_ROLES` |

**Status legend:** ✅ Done · ⚠️ Partial · ❌ Not done

---

## Scope rules (requirement summary)

| Role | Geographic scope | Health facility rule |
|------|------------------|----------------------|
| **Area Manager** | Assigned **chiefdoms** (`user_chiefdom`) | View/create/update/delete HFs whose **chiefdom** is in assigned chiefdoms |
| **Divisional Manager** | Assigned **districts** (`user_district`) | View/create/update/delete HFs whose **district** is in assigned districts |

**Area Manager** does not use `user_district` for HF scope. District IDs for AM are **derived from assigned chiefdoms** in `GeoScopeServiceImpl`. **Divisional Manager** uses `user_district` only.

Out-of-scope access returns `ForbiddenException` with error code **1001**.

---

## Implementation hub

### GeoScope (implemented — per-service copies)

| Service | Interface | Implementation | Repositories |
|---------|-----------|----------------|--------------|
| **admin-service** | `adminservice/service/geoscope/GeoScopeService.java` | `GeoScopeServiceImpl.java` | `UserChiefdomRepository`, `UserDistrictRepository`, `ChiefdomRepository` |
| **user-service** | `userservice/service/geoscope/GeoScopeService.java` | `GeoScopeServiceImpl.java` | Above + `UserGeoScopeRepository`, `VillageRepository`, `BranchRepository`, `OrganizationRepository` |

**admin-service methods:** `resolveForCurrentUser`, `isGeoScopedWithNoAccess`, `applyHealthFacilityListScope`, `assertHealthFacilityAccessible`, `assertDistrictAndChiefdomAccessible`

**user-service methods:** same district/chiefdom assertions plus `applyUserListScope`, `assertUserAccessible`, `assertUserRequestInScope` (see user API doc).

> **Note:** GeoScope is duplicated in admin-service and user-service (not yet in `common-service`). Both implementations follow the same AM/DM rules. See [docs/geoscope/README.md](../../docs/geoscope/README.md) for the target shared-module design.

### Primary service entry points

| Layer | Path |
|-------|------|
| Controller | `spice-service/admin-service/.../AdminController.java` |
| Controller (supporting) | `spice-service/admin-service/.../DataController.java` |
| HF service | `spice-service/admin-service/.../HealthFacilityServiceImpl.java` |
| Repository | `spice-service/admin-service/.../HealthFacilityRepository.java` |
| Org orchestration | `user-service/user-service/.../OrganizationServiceImpl.java` |
| Org controller | `user-service/user-service/.../OrganizationController.java` |

### Tests

- `admin-service/.../geoscope/GeoScopeServiceTest.java`
- `admin-service/.../HealthFacilityServiceTest.java` (GeoScope mocked)
- `user-service/.../geoscope/GeoScopeServiceTest.java`

---

## Authorization note

`AREA_MANAGER` and `DIVISIONAL_MANAGER` are in `WEB_BYPASS_ROLES` (`common-service/.../Constants.java`), so `AuthenticationFilter` **skips** `api_role_permission` checks for these roles.

1. **Service-layer GeoScope is the real authorization gate** (implemented for Tier 1).
2. For production hardening: remove AM/DM from bypass **or** add explicit `api_role_permission` rows per endpoint (not yet done for HF APIs).

---

## Tier 1 — Core health facility CRUD

Gateway prefix: `admin-service` (unless noted).

| # | Method | Endpoint | Service method | Status | GeoScope enforcement |
|---|--------|----------|--------------|--------|----------------------|
| 1 | POST | `/healthfacility/list` | `getHealthFacilities` | ✅ | `isGeoScopedWithNoAccess` → empty; else `applyHealthFacilityListScope` |
| 2 | POST | `/healthfacility/details` | `getHealthFacilityDetails` | ✅ | `assertHealthFacilityAccessible` after load |
| 3 | POST | `/healthfacility/create` | `createHealthFacility` | ✅ | `assertDistrictAndChiefdomAccessible` on payload |
| 4 | PUT | `/healthfacility/update` | `updateHealthFacility` | ✅ | `assertHealthFacilityAccessible` on existing HF; `assertDistrictAndChiefdomAccessible` if geo changed |
| 5 | POST | `/healthfacility/delete` | `deleteHealthFacility` | ✅ | `assertHealthFacilityAccessible` |
| 6 | POST | `/healthfacility/deactivate` | `deactivateHealthFacility` | ✅ | `assertHealthFacilityAccessible` |
| 7 | POST | `/healthfacility/activate` | `activateHealthFacility` | ✅ | `assertHealthFacilityAccessible` |
| 8 | POST | `/healthfacility/filter-list` | `getHealthFacilitiesFilter` | ✅ | Same as list (#1) |
| 9 | POST | `/healthfacility/verify` | `verifyHealthFacility` | ❌ | Uniqueness check only; no geo scope |
| 10 | POST | `/healthfacility/validate` | `validateHealthFacility` | ✅ | `assertHealthFacilityAccessible` |
| 11 | POST | `/healthfacilities-by-district-id` | `getAllHealthFacilitiesByDistrictId` | ❌ | No scope merge |
| 12 | POST | `/healthfacility/chiefdom-list/{chiefdomId}` | `getHealthFacilitiesByChiefdomId` | ❌ | No scope check on path param |
| 13 | POST | `/healthfacility/chiefdom-list-by-ids` | `getHealthFacilitiesByChiefdomIds` | ❌ | No intersection with allowed chiefdoms |
| 14 | POST | `/healthfacility-by-id/{id}` | `getHealthFacilityById` | ❌ | No scope check after load |
| 15 | POST | `/healthfacility/{tenantId}` | `getHealthFacilityByTenantId` | ❌ | No scope check |
| 16 | POST | `/health-facility/cfr-list` | `getHealthFacilities` | ✅ | Same as list (#1) if AM/DM may call |
| 17 | POST | `/health-facility/all/{tenantId}` | `getDistrictHealthFacilitiesByTenantId` | ❌ | No scope check |

`HealthFacilityRepository.getHealthFacilities` already filters by optional `districtIds` / `chiefdomIds` — Tier 1 list paths **set** those via `applyHealthFacilityListScope`, not from the client alone.

---

## Tier 2 — Health facility user APIs

| # | Method | Endpoint | Service method | Status | GeoScope enforcement |
|---|--------|----------|--------------|--------|----------------------|
| 18 | POST | `/healthfacility/user-add` | `addHealthFacilityUser` → user-service `addAdmin` | ⚠️ | User-service `assertUserRequestInScope`; HF tenant geo validated via tenant/HF lookup |
| 19 | PUT | `/healthfacility/user-update` | `updateHealthFacilityUser` → `updateAdmin` | ⚠️ | Same |
| 20 | POST | `/healthfacility/user-remove` | `deleteHealthFacilityAdmin` → `removeAdmin` | ⚠️ | User-service `assertUserAccessible` in `deleteOrganizationUser` |
| 21 | POST | `/healthfacility/user-deactivate` | `deactivateHealthFacilityAdmin` | ⚠️ | User-service `assertUserAccessible` in `deactivateOrganizationUser` |
| 22 | POST | `/healthfacility/user-activate` | `activateHealthFacilityAdmin` | ⚠️ | User-service `assertUserAccessible` in `activateAdmin` |
| 23 | POST | `/healthfacility/villages-list` | `getVillagesByFacility` | ❌ | No tenant/HF scope filter |
| 24 | POST | `/healthfacility/villages/id` | `getFacilityVillageIdsByTenantId` | ❌ | Uses `UserSelectedTenantContextHolder`; no AM/DM scope |

---

## Tier 3 — User-service organization wrappers

Gateway prefix: `user-service`.

| # | Method | Endpoint | Service method | Status | GeoScope enforcement |
|---|--------|----------|--------------|--------|----------------------|
| 25 | POST | `/organization/create-healthfacility` | `OrganizationServiceImpl.createHealthFacility` | ✅ | `assertDistrictAndChiefdomAccessible` before org/FHIR/admin calls |
| 26 | POST | `/organization/delete-healthfacility` | `OrganizationServiceImpl.deleteHealthFacility` | ⚠️ | Delegates to admin `deleteHealthFacility` (scoped there); no explicit check in org wrapper |
| 27 | POST | `/organization/update-healthfacility` | `OrganizationServiceImpl.updateHealthFacility` | ⚠️ | Org metadata only; HF geo enforced in admin `updateHealthFacility` |
| 28 | GET | `/organization/check-facility-name-unique` | `isFacilityNameUnique` | ❌ | Low risk; unchanged |
| 29 | GET | `/organization/check-postal-code-unique` | `isPostalCodeUnique` | ❌ | Low risk; unchanged |

**Frontend:** `spice_web` uses #25 for create and admin-service #4–#7 for update/activate/deactivate; #26 for delete.

---

## Tier 4 — Supporting APIs (HF create/edit UI)

Used by `spice_web/src/services/healthFacilityAPI.ts` and HF forms.

| # | Method | Endpoint | Status | Notes |
|---|--------|----------|--------|-------|
| 30 | POST | `/healthfacility/unlinked-villages-list` | ❌ | Villages should be limited to scoped chiefdom/district |
| 31 | POST | `/unlinked-villages-list` | ❌ | Alias in `DataController` — same gap |
| 32 | POST | `/healthfacility/list-cities` | ❌ | Not scoped |
| 33 | GET | `/healthfacility-types-by-country/{countryId}` | ✅ | Reference data — unchanged |
| 34 | POST | `/healthfacility-types` | ✅ | Reference data — unchanged |
| 35 | POST | `/healthfacility/check-postal-code-unique` | ❌ | Optional tenant-scoped uniqueness |
| 36 | POST | `/healthfacility/country-list/{countryId}` | ❌ | Returns full country HF list |
| 37 | POST | `/healthfacility/tenants-list` | ❌ | No intersection with in-scope HFs |
| 38 | POST | `/country/healthfacility-list` | ❌ | No scoped district/chiefdom filter |
| 39 | POST | `/healthfacility/list/ids` | ❌ | Global HF ID list — unsafe for AM/DM |
| 40 | POST | `/healthfacility/details-by-fhir-id` | ❌ | No scope check after load |

**Geo dropdowns** (required for scoped HF forms — **not yet implemented**):

| # | Method | Endpoint | Status | Expected behavior |
|---|--------|----------|--------|-------------------|
| 41 | POST | `/district-list` | ❌ | AM: districts from assigned chiefdoms; DM: `user_district` |
| 42 | POST | `/chiefdom-list` | ❌ | AM: `user_chiefdom`; DM: chiefdoms in assigned districts |
| 43 | POST | `/villages-list` | ❌ | Intersect with scoped chiefdom/district |
| 44 | POST | `/data/districts-by-ids/{countryId}` | ❌ | Intersect body with allowed district IDs |
| 45 | POST | `/data/chiefdoms-by-ids/{countryId}` | ❌ | Intersect body with allowed chiefdom IDs |

**Report filter helpers** (user-service — used for district/chiefdom pickers in reports):

| Method | Endpoint | Service method | Status |
|--------|----------|----------------|--------|
| GET | `/user/tagged-districts?divisionId=` | `getReportDistrictsForUser` | ⚠️ AM still filters via `user_district`; should derive from `user_chiefdom` |
| GET | `/user/tagged-chiefdoms?districtId=` | `getReportUpazilasForUser` | ✅ AM: assigned chiefdoms in district; DM: chiefdoms in assigned districts |
| GET | `/user/tagged-branches?chiefdomId=` | `getReportBranchesForUser` | ✅ Intersects with `user_branch` for AM/DM |

---

## Tier 5 — User-service HF user status

| # | Method | Endpoint | Service method | Status |
|---|--------|----------|----------------|--------|
| 46 | POST | `/user/deactivate-healthfacility-user` | `deactivateHealthFacilityUser` | ❌ | No GeoScope check on user/HF |
| 47 | POST | `/user/activate-healthfacility-user` | `activateHealthFacilityUser` | ❌ | Same |

---

## Tier 6 — Related services

| # | Method | Endpoint | Service | Status |
|---|--------|----------|---------|--------|
| 48 | POST | `/program/get-by-healthfacility-ids` | admin-service `ProgramController` | ❌ | No HF ID intersection with scope |
| 49 | POST | `/cfr-service/health-facility/list` | cfr-service | ❌ | No scope filter if AM/DM use CFR UI |

---

## Tier 7 — Restrict or exclude for AM/DM

| Endpoint | Reason | Status |
|----------|--------|--------|
| `POST /healthfacility/list/ids` | Global HF ID list without scope | ❌ Still unrestricted |
| Bulk `activateOrDeactivateHealthFacility(country, district, chiefdom)` | Region-admin operation | ❌ Still unrestricted |

---

## Minimum viable set (Admin → Health Facilities in spice_web)

| API | Status |
|-----|--------|
| `POST admin-service/healthfacility/list` | ✅ |
| `POST admin-service/healthfacility/details` | ✅ |
| `POST user-service/organization/create-healthfacility` | ✅ |
| `PUT admin-service/healthfacility/update` | ✅ |
| `POST user-service/organization/delete-healthfacility` | ⚠️ (scoped via admin delegate) |
| `POST admin-service/healthfacility/deactivate` | ✅ |
| `POST admin-service/healthfacility/activate` | ✅ |
| `POST admin-service/healthfacility/validate` | ✅ |
| `POST admin-service/district-list` | ❌ |
| `POST admin-service/chiefdom-list` | ❌ |
| `POST admin-service/villages-list` | ❌ |
| `POST admin-service/healthfacility/unlinked-villages-list` | ❌ |

**Next priorities:** Tier 4 geo dropdowns (#41–45), then Tier 2 HF user hardening (explicit HF scope in admin proxy), then remaining read-by-id endpoints (#11–17).

---

## Database objects

| Table | Purpose |
|-------|---------|
| `user_chiefdom` | Area Manager → chiefdom (upazila) |
| `user_district` | Divisional Manager → district |
| `user_branch` | Branch tagging (reports) |
| `health_facility` | `district_id`, `chiefdom_id` for HF scoping |

No new HF tables required; scope is enforced via joins/filters on existing columns.

---

## API permissions & menu (Flyway)

| Migration | What it does |
|-----------|--------------|
| `V2026_03_03_005__INSERT_BRANCH_AM_DM_API_PERMISSIONS.sql` | Branch APIs for AM/DM |
| `V2026_06_02_001__UPDATE_AM_DM_SUITE_ACCESS_TO_ADMIN.sql` | Web suite access for AM/DM |
| `V2026_06_02_002__ADD_AM_DM_ADMIN_MENU.sql` | Admin menu (Region, HF, Users) |
| `V2026_06_02_003__ADD_REGION_TO_AM_DM_ADMIN_MENU.sql` | Region entry in AM/DM menu |

Health facility endpoints remain granted to hierarchy admins in `V2024_07_16__REGION.sql` / `V2026_04_08_006__CONSOLIDATED_API_ROLE_PERMISSION_SYNC.sql`. **No dedicated HF `api_role_permission` migration for AM/DM yet.**

---

## Frontend references

| File | Notes |
|------|-------|
| `spice_web/src/services/healthFacilityAPI.ts` | list, create, update, delete, activate, deactivate, details, villages, validate |
| `spice_web/src/containers/healthFacility/*` | HF list, summary, create flows |
| `spice_web/src/routes.tsx` | `AM_DM` included in `SU_SA_AM_DM`, `SU_SA_RA_AM_DM`, `SU_SA_RA_DA_CDA_HFA_AM_DM` for HF and user routes |

---

## Known gaps & follow-up

1. **Tier 4 dropdown APIs** — HF create/edit forms may show out-of-scope districts/chiefdoms/villages until `DataController` applies GeoScope.
2. **Linked villages on HF create** — chiefdom/district on payload is validated; individual `linkedVillageIds` are not yet validated against scope.
3. **AM `tagged-districts`** — `getReportDistrictsForUser` uses `user_district` for both AM and DM; GeoScope derives AM districts from `user_chiefdom` — align report API with GeoScope.
4. **Consolidate GeoScope** — move to `common-service` per [docs/geoscope/README.md](../../docs/geoscope/README.md).
5. **api_role_permission** — add HF endpoint rows if AM/DM are removed from `WEB_BYPASS_ROLES`.

---

## Revision history

| Date | Notes |
|------|-------|
| 2026-06-01 | Initial impact list from codebase analysis |
| 2026-06-11 | Updated with GeoScope implementation status (Tier 1 done, Tier 4 pending, frontend routes/menu added) |
