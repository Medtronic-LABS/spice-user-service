# Area Manager & Divisional Manager — User API Impact

This document lists **user-management-related APIs** affected by geographic access for **Area Manager (AREA_MANAGER)** and **Divisional Manager (DIVISIONAL_MANAGER)**, with **current implementation status**.

Companion documents:

- [AM_DM_HEALTH_FACILITY_API_IMPACT.md](./AM_DM_HEALTH_FACILITY_API_IMPACT.md) — health facility APIs (including HF user add/update/remove)
- [design/BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md](./design/BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md) — roles, `user_chiefdom`, `user_district`, `user_branch`
- [../../docs/geoscope/README.md](../../docs/geoscope/README.md) — GeoScope architecture
- [uhis-db-changes.md](./uhis-db-changes.md) — database migrations

---

## Implementation status (summary)

| Area | Status | Notes |
|------|--------|-------|
| **GeoScopeService (user-service)** | ✅ Done | `userservice/service/geoscope/GeoScopeServiceImpl.java` |
| **Tier 1 — Core user CRUD** | ✅ Done | List, get, add, update, remove, deactivate, activate |
| **Tier 2 — Profile** | ⚠️ Partial | `getUserProfile` does not explicitly load AM/DM assignments; list enrichment via `GeoEnrichmentUtil` |
| **Tier 3 — Geo assignment APIs** | ❌ Not done | No caller-scope restriction on `setDistrictsForUser` / `setUpazilasForUser` / `setBranchesForUser` |
| **Tier 4 — Report filter helpers** | ⚠️ Partial | `tagged-chiefdoms`, `tagged-branches`, `tagged-users` scoped; `tagged-districts` AM gap |
| **Tier 5 — Admin HF user proxies** | ⚠️ Partial | Scoped via user-service delegation |
| **Tier 6–8 — Community / validation** | ❌ Not done | Mobile lists, role lookups, peer supervisors — no geo filter |
| **Frontend routes/menu** | ✅ Done | `spice_web/src/routes.tsx` includes `AM_DM`; menu in `V2026_06_02_*` |
| **api_role_permission** | ❌ Not done | AM/DM rely on `WEB_BYPASS_ROLES` |

**Status legend:** ✅ Done · ⚠️ Partial · ❌ Not done

---

## Scope rules

| Role | Scope source | User management rule |
|------|--------------|----------------------|
| **Area Manager** | `user_chiefdom` (assigned upazilas/chiefdoms) | List/create/update/delete users whose resolved **chiefdom** falls within assigned chiefdoms |
| **Divisional Manager** | `user_district` (assigned districts) | Same for users within assigned **districts** |

Scope resolution uses `UserGeoScopeRepository.findUserGeoIds` and list SQL in `UserRepository` (`USER_GEO_CHIEFDOM_SUBQUERY`, `USER_GEO_DISTRICT_SUBQUERY`), covering:

- `user_chiefdom`, `user_district`, `user_village` → village geo
- `user_branch` → branch geo
- `user_organization` / `user.tenant_id` → district, chiefdom, health facility orgs

Out-of-scope access returns `ForbiddenException` with error code **1001**.

---

## Implementation hub

| Layer | Path | GeoScope usage |
|-------|------|----------------|
| GeoScope | `userservice/service/geoscope/GeoScopeServiceImpl.java` | Core enforcement |
| User geo queries | `userservice/repository/UserGeoScopeRepository.java` | `findUserGeoIds`, `findHealthFacilityGeo`, `findUserIdsByChiefdomIds` |
| User list SQL | `userservice/repository/UserRepository.java` | `USER_GEO_CHIEFDOM_SCOPE_FILTER`, `USER_GEO_DISTRICT_SCOPE_FILTER` |
| User CRUD | `OrganizationServiceImpl.java` — `addAdmin`, `updateAdmin`, `removeAdmin`, `deactivateAdmin` | `assertUserRequestInScope` on add/update; remove/deactivate delegate to scoped `UserServiceImpl` methods |
| User list / delete | `UserServiceImpl.java` — `getUsersByTenants`, `deleteOrganizationUser`, `deactivateOrganizationUser`, `getUserDetails`, `getUser`, `activateAdmin` | `applyUserListScope`, `assertUserAccessible` |
| Geo enrichment | `util/GeoEnrichmentUtil.java` | District/chiefdom summaries on list and detail responses |
| Controllers | `UserController.java`, `OrganizationController.java` | — |
| Admin proxies | `admin-service/.../HealthFacilityServiceImpl.java` → Feign to user-service | Indirect via user-service GeoScope |
| Tests | `userservice/service/geoscope/GeoScopeServiceTest.java`, `UserServiceTest.java` (AM/DM list scope cases) | — |

---

## Authorization note

`AREA_MANAGER` and `DIVISIONAL_MANAGER` are in `WEB_BYPASS_ROLES` (`common-service/.../Constants.java`). Service-layer GeoScope is **mandatory and implemented** for Tier 1.

`POST /user/admin-users` is granted to hierarchy admins in `V2024_07_16__REGION.sql` — AM/DM rely on bypass until explicit permissions are added.

---

## Tier 1 — Core user CRUD (Admin → Users)

Gateway: **`user-service`** (`/user/...`, `/organization/...`).

| # | Method | Endpoint | Service method | Status | GeoScope enforcement |
|---|--------|----------|--------------|--------|----------------------|
| 1 | POST | `/user/admin-users` | `getUsersByTenants` | ✅ | `resolveForCurrentUser` → empty if no access; `applyUserListScope`; SQL `USER_GEO_*_SCOPE_FILTER`; tenant filter cleared when geo-scoped |
| 2 | POST | `/user/details/{id}` | `getUserDetails` | ✅ | `assertUserAccessible` |
| 3 | GET/POST | `/user/{id}` | `getUser` | ✅ | `assertUserAccessible` |
| 4 | POST | `/organization/add-user` | `addAdmin` | ✅ | `assertUserRequestInScope` (tenant, districts, chiefdoms, villages, branches) |
| 5 | POST | `/organization/update-user` | `updateAdmin` | ✅ | `assertUserRequestInScope` |
| 6 | POST | `/organization/remove-user` | `removeAdmin` → `deleteOrganizationUser` | ✅ | `assertUserAccessible` on target user |
| 7 | POST | `/organization/deactivate-user` | `deactivateAdmin` → `deactivateOrganizationUser` | ✅ | `assertUserAccessible` |
| 8 | POST | `/user/activate-user` | `activateAdmin` | ✅ | `assertUserAccessible` |
| 9 | POST | `/user/update-active-status` | `activateDeactivateUser` | ❌ | Bulk tenant activation — no geo filter |

**List behavior details (implemented):**

- AM: filters by `chiefdomIds` from `user_chiefdom` (districts derived for optional district filter merge).
- DM: filters by `districtIds` from `user_district`.
- Geo-scoped admin list with `isSiteUsers=true` restricts to mobile roles + peer AM/DM; excludes hierarchy admin roles.
- `GeoEnrichmentUtil.enrichUserListResponses` adds district/chiefdom summaries from explicit assignments and villages/branches.

---

## Tier 2 — Session profile & login context

| # | Method | Endpoint | Service method | Status | Notes |
|---|--------|----------|--------------|--------|-------|
| 10 | POST | `/user/profile` | `getUserProfile` | ⚠️ | Returns roles and report privileges; does **not** explicitly attach `user_chiefdom` / `user_district` / `user_branch` — UI uses `tagged-*` APIs |
| 11 | POST | `/user/update` | `updateUser` | ✅ | Self-service profile; no geo assignment change for AM/DM |

**Auth (related):** `POST /auth-service/session` — AM/DM use `suite_access_name = 'web'` (updated in `V2026_06_02_001`).

---

## Tier 3 — Geographic assignment APIs

Used when SUPER_ADMIN (or AM/DM if allowed) assigns scope to users.

| # | Method | Endpoint | Service method | Status | Notes |
|---|--------|----------|--------------|--------|-------|
| 12 | POST | `/user/update-districts` | `setDistrictsForUser` | ❌ | No caller-scope validation |
| 13 | GET | `/user/{userId}/districts` | `getDistrictsByUserId` | ⚠️ | Read-only; no check that caller can view target user |
| 14 | POST | `/user/update-upazilas` | `setUpazilasForUser` | ❌ | No caller-scope validation |
| 15 | GET | `/user/{userId}/upazilas` | `getUpazilasByUserId` | ⚠️ | Read-only |
| 16 | POST | `/user/update-branches` | `setBranchesForUser` | ❌ | No caller-scope validation |
| 17 | GET | `/user/{userId}/branches` | `getBranchesByUserId` | ⚠️ | Read-only |
| 18 | POST | `/user/branches` | `getBranchesByUserIds` | ❌ | No scope filter on results |

---

## Tier 4 — Report / filter helpers

| # | Method | Endpoint | Service method | Status | Notes |
|---|--------|----------|--------------|--------|-------|
| 19 | GET | `/user/tagged-districts?divisionId=` | `getReportDistrictsForUser` | ⚠️ | DM: `user_district` ✅; AM: still uses `user_district` — should derive from `user_chiefdom` (GeoScope alignment) |
| 20 | GET | `/user/tagged-chiefdoms?districtId=` | `getReportUpazilasForUser` | ✅ | AM: assigned chiefdoms in district; DM: all chiefdoms in assigned districts |
| 21 | GET | `/user/tagged-branches?chiefdomId=` | `getReportBranchesForUser` | ✅ | Intersects with `user_branch` for AM/DM |
| 22 | POST | `/user/tagged-users` | `getUsersByBranchesAndRoles` | ✅ | Branch intersection for scoped roles |

---

## Tier 5 — Admin-service proxies (user CRUD via Feign)

Gateway: **`admin-service`** → **`user-service`**.

| # | Method | Endpoint | Delegates to | Status |
|---|--------|----------|--------------|--------|
| 23 | POST | `/healthfacility/user-add` | `organization/add-user` | ⚠️ |
| 24 | PUT | `/healthfacility/user-update` | `organization/update-user` | ⚠️ |
| 25 | POST | `/healthfacility/user-remove` | `organization/remove-user` | ⚠️ |
| 26 | POST | `/healthfacility/user-deactivate` | `organization/deactivate-user` | ⚠️ |
| 27 | POST | `/healthfacility/user-activate` | `user/activate-user` | ⚠️ |
| 28–30 | `/country/user-*` | `organization/*` | ❌ | Typically SUPER_ADMIN only |

Scoped via user-service GeoScope when Feign calls reach `OrganizationServiceImpl` / `UserServiceImpl`. Admin proxy does not independently verify HF geo.

**Frontend paths (verify backend routing):**

| Method | Endpoint (spice_web) | Backend target | Status |
|--------|----------------------|----------------|--------|
| POST | `/admin-service/district/user-add` | Should delegate to `organization/add-user` | ❌ Not found in admin-service Java sources |
| PUT | `/admin-service/district/user-update` | `organization/update-user` | ❌ Same |
| DELETE | `/admin-service/district/user-remove` | `organization/remove-user` | ❌ Same |
| POST | `/admin-service/chiefdom/user-add` | `organization/add-user` | ❌ Same |

---

## Tier 6 — Community / field users

| # | Method | Endpoint | Service method | Status |
|---|--------|----------|----------------|--------|
| 31 | POST | `/user/mobile-users` | Mobile user listing | ❌ |
| 32 | POST | `/user/users-by-tenant-id` | Users by tenant | ❌ |
| 33 | POST | `/user/get-by-tenants` | `getUsersByTenantIds` | ❌ |
| 34 | POST | `/user/get-by-rolename` | Users by role name | ❌ |
| 35 | POST | `/user/role-user-list` | Role-based list | ❌ |
| 36 | POST | `/user/user-list-by-role-names` | Multiple roles | ❌ |
| 37 | POST | `/user/shasthya-kormi-by-village-ids` | SK by villages | ❌ |

**Shasthya Kormi / Shebika (admin-service):** #38–40 — ❌ not scoped.

---

## Tier 7 — HF-specific user status (user-service)

| # | Method | Endpoint | Service method | Status |
|---|--------|----------|----------------|--------|
| 41 | POST | `/user/deactivate-healthfacility-user` | `deactivateHealthFacilityUser` | ❌ |
| 42 | POST | `/user/activate-healthfacility-user` | `activateHealthFacilityUser` | ❌ |

---

## Tier 8 — Validation & lookup

| # | Method | Endpoint | Status |
|---|--------|----------|--------|
| 43 | POST | `/user/validate-user` | ❌ |
| 44 | POST | `/user/validate-phonenumber` | ✅ (uniqueness only) |
| 45 | POST | `/user/roles-list` | ❌ |
| 46 | POST | `/user/validate-peer-supervisors` | ❌ |
| 47 | POST | `/user/peer-supervisors` | ❌ |
| 48 | POST | `/user/tenant-peer-supervisors` | ❌ |
| 49 | POST | `/user/user-villages/{userId}` | ❌ |

---

## Tier 9 — Organization lifecycle (exclude AM/DM)

Unchanged — block at API/menu layer:

`POST /organization/create-district`, `create-chiefdom`, `create-country`, `PUT /organization/delete`, `POST /organization/activate-deactivate`

---

## Tier 10 — Super-admin / system (exclude AM/DM)

Unchanged — do not grant to AM/DM: super-admin CRUD, `POST /user/create`, locked-users, unlock.

---

## Tier 11 — Spice-service & offline

| Service | Endpoint | Status |
|---------|----------|--------|
| spice-service | `/static-data/user-data` | ❌ Optional scoped districts/upazilas/branches |
| spice-service | Feign → `/user/mobile-users`, `/user/get-by-rolename` | ❌ Geo filter at source not applied |

---

## Minimum viable set (Admin → Users in spice_web)

| API | Status |
|-----|--------|
| `POST /user/admin-users` | ✅ |
| `POST /user/details/{id}` | ✅ |
| `POST /organization/add-user` | ✅ |
| `POST /organization/update-user` | ✅ |
| `POST /organization/remove-user` | ✅ |
| `POST /organization/deactivate-user` | ✅ |
| `POST /user/activate-user` | ✅ |
| `POST /user/profile` | ⚠️ (roles only; geo via tagged APIs) |
| `GET /user/tagged-districts`, `/tagged-chiefdoms`, `/tagged-branches` | ⚠️ (districts AM gap) |
| `POST admin-service/healthfacility/user-add\|user-update\|user-remove` | ⚠️ |

**Next priorities:** fix AM `tagged-districts`, Tier 3 caller-scope on geo assignment APIs, Tier 7 HF user status, Tier 6 community lists if AM/DM need them.

---

## Security validation checklist

| Operation | Implemented | Mechanism |
|-----------|-------------|-----------|
| AM create user | ✅ | `assertUserRequestInScope` — chiefdoms, villages, branches, tenant |
| AM update/delete user | ✅ | `assertUserRequestInScope` / `assertUserAccessible` |
| DM create user | ✅ | `assertUserRequestInScope` — districts, villages, branches, tenant |
| DM update/delete user | ✅ | Same |
| AM/DM list users | ✅ | `applyUserListScope` + SQL geo subqueries; tenant filter dropped when geo-scoped |
| AM/DM assign districts/upazilas to another user | ❌ | No caller-scope check on Tier 3 APIs |

---

## Files modified (implementation complete for Tier 1)

**User-service**

- `UserServiceImpl.java` — list scope, assert on get/delete/deactivate/activate
- `OrganizationServiceImpl.java` — `assertUserRequestInScope` on add/update; HF create geo check
- `UserRepository.java` — `USER_GEO_CHIEFDOM_SUBQUERY`, `USER_GEO_DISTRICT_SUBQUERY`, scope filters
- `UserGeoScopeRepository.java` — user/HF geo resolution for scope checks
- `service/geoscope/GeoScopeServiceImpl.java`, `GeoScope.java`, `GeoScopeService.java`
- `util/GeoEnrichmentUtil.java` — list enrichment

**Admin-service (proxies)**

- `HealthFacilityServiceImpl.java` — HF user methods delegate to scoped user-service

**Frontend**

- `spice_web/src/routes.tsx` — `AM_DM` on user and HF routes
- `spice_web/src/containers/user/UserList.tsx` — uses tagged APIs for filters
- `spice_web/src/components/userForm/*` — AM/DM district/chiefdom/branch fields

**Database**

- `V2026_06_02_001`–`003` — suite access and admin menu for AM/DM
- `api_role_permission` for Tier 1 user endpoints — **not yet added**

---

## Related documentation

- [AM_DM_HEALTH_FACILITY_API_IMPACT.md](./AM_DM_HEALTH_FACILITY_API_IMPACT.md)
- [design/BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md](./design/BRANCH_AM_DM_IMPLEMENTATION_DESIGN.md)
- [../../docs/geoscope/README.md](../../docs/geoscope/README.md)

---

## Revision history

| Date | Notes |
|------|-------|
| 2026-06-01 | Initial user API impact list from codebase analysis |
| 2026-06-11 | Updated with GeoScope implementation status (Tier 1 done, Tier 3/6–8 pending, report filter partial) |
