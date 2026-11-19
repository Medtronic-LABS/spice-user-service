package com.mdtlabs.coreplatform.userservice.repository;

import java.lang.reflect.Method;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.Modifying;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRepositoryTest {

    @Test
    @DisplayName("updateActiveVillageEffectiveFrom flushes before running, since every caller "
            + "invokes it immediately after userRepository.save(user) in the same transaction - "
            + "save() only enqueues the new user_village row, and this is a native query, so "
            + "Hibernate's auto-flush-before-JPQL heuristic doesn't cover it. Without an explicit "
            + "flush, the UPDATE would run before that row exists and match zero rows, silently "
            + "leaving a caller-supplied backdated effective_from unapplied.")
    void updateActiveVillageEffectiveFrom_flushesAutomatically() throws NoSuchMethodException {
        Method method = UserRepository.class.getMethod("updateActiveVillageEffectiveFrom", Long.class, java.util.Date.class);
        Modifying modifying = method.getAnnotation(Modifying.class);

        assertTrue(modifying.flushAutomatically(),
                "updateActiveVillageEffectiveFrom must flush before executing, or a backdated "
                        + "effective_from silently falls back to the column's own DEFAULT CURRENT_TIMESTAMP");
    }

        @Test
        @DisplayName("village-list queries ignore inactive and deleted user-village mappings")
        void villageListQueriesFilterInactiveMappings() {
        assertTrue(UserRepository.GET_SHASTHYA_KORMI_USERS_BY_VILLAGE_IDS
            .contains("uv.is_active = true and uv.is_deleted = false"));
        assertTrue(UserRepository.GET_PROGRAM_ORGANIZER_USERS_BY_VILLAGE_IDS
            .contains("uv.is_active = true and uv.is_deleted = false"));
        }

    @Test
    @DisplayName("SEARCH_TERM_BASE includes email, full name, and phone for geo-scoped native user list queries")
    void searchTermBase_includesEmailFullNameAndPhone() {
        assertTrue(UserRepository.SEARCH_TERM_BASE.contains("result.email"));
        assertTrue(UserRepository.SEARCH_TERM_BASE.contains("result.phoneNumber"));
        assertTrue(UserRepository.SEARCH_TERM_BASE.contains("CONCAT(result.firstName, ' ', result.lastName)"));
    }

    @Test
    @DisplayName("SUPER_ADMINS_SEARCH_TERM includes email, full name, and phone for native super-admin list queries")
    void superAdminsSearchTerm_includesEmailFullNameAndPhone() {
        assertTrue(UserRepository.SUPER_ADMINS_SEARCH_TERM.contains("result.email"));
        assertTrue(UserRepository.SUPER_ADMINS_SEARCH_TERM.contains("result.phoneNumber"));
        assertTrue(UserRepository.SUPER_ADMINS_SEARCH_TERM.contains("CONCAT(result.firstName, ' ', result.lastName)"));
    }

    @Test
    @DisplayName("GET_USERS_BASE still projects every result.* column GET_USERS_NATIVE_WHERE and "
            + "GET_USERS_WITH_SUPER_ADMINS_NATIVE filter on, after slimming it to an id-only projection")
    void getUsersBase_stillProjectsEveryColumnTheWhereClausesFilterOn() {
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as id"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as tenantId"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as username"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as countryId"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as isDeleted"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as isActive"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as firstName"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as lastName"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as email"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as phoneNumber"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as role_string"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" as roleNames"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" AS organizationId"));
        assertTrue(UserRepository.GET_USERS_BASE.contains(" AS reportOrganizationId"));
    }

    @Test
    @DisplayName("GET_USERS_BASE no longer joins the display-only tables or computes the "
            + "JSON_AGG columns that extractOrderedUserIds never reads")
    void getUsersBase_dropsDisplayOnlyJoinsAndJsonAggColumns() {
        assertFalse(UserRepository.GET_USERS_BASE.contains("insight_user_organization"));
        assertFalse(UserRepository.GET_USERS_BASE.contains("JSON_AGG"));
        assertFalse(UserRepository.GET_USERS_BASE.contains(" country "));
        assertFalse(UserRepository.GET_USERS_BASE.contains(" timezone "));
        assertFalse(UserRepository.GET_USERS_BASE.contains(" culture "));
        assertFalse(UserRepository.GET_USERS_BASE.contains(" designation "));
        assertFalse(UserRepository.GET_USERS_BASE.contains(" district "));
        assertFalse(UserRepository.GET_USERS_BASE.contains(" chiefdom "));
        assertFalse(UserRepository.GET_USERS_BASE.contains(" health_facility "));
    }

    @Test
    @DisplayName("GET_USERS_NATIVE_COUNT wraps GET_USERS_NATIVE in a count(*)")
    void getUsersNativeCount_wrapsGetUsersNative() {
        assertTrue(UserRepository.GET_USERS_NATIVE_COUNT.startsWith("SELECT count(*) FROM ("));
        assertTrue(UserRepository.GET_USERS_NATIVE_COUNT.contains(UserRepository.GET_USERS_NATIVE));
    }

    @Test
    @DisplayName("GET_USERS_WITH_SUPER_ADMINS_NATIVE_COUNT wraps GET_USERS_WITH_SUPER_ADMINS_NATIVE in a count(*)")
    void getUsersWithSuperAdminsNativeCount_wrapsGetUsersWithSuperAdminsNative() {
        assertTrue(UserRepository.GET_USERS_WITH_SUPER_ADMINS_NATIVE_COUNT.startsWith("SELECT count(*) FROM ("));
        assertTrue(UserRepository.GET_USERS_WITH_SUPER_ADMINS_NATIVE_COUNT
                .contains(UserRepository.GET_USERS_WITH_SUPER_ADMINS_NATIVE));
    }

    @Test
    @DisplayName("GET_ALL_USERS_NATIVE_EXISTS matches on tenant membership regardless of includesDisabled, "
            + "so includesDisabled=true + tenantIds still includes active tenant members instead of only "
            + "the deactivated userIds list")
    void getAllUsersNativeExists_tenantMatchIsNotGatedOnIncludesDisabledFalse() {
        assertFalse(UserRepository.GET_ALL_USERS_NATIVE_EXISTS.contains(
                "includesDisabled = false AND (COALESCE(:tenantIds) IS NULL"
                        + " OR uo.organization_id"));
        assertTrue(UserRepository.GET_ALL_USERS_NATIVE_EXISTS.contains(
                "OR uo.organization_id = ANY(CAST(:tenantIds AS bigint[])))"));
    }

    @Test
    @DisplayName("the village id projection is a native query on user_village that itself filters out ended "
            + "assignments, because a JPQL join on User.villages drops the join-table restriction")
    void villageIdProjection_selectsOnlyActiveAssignmentIds() {
        assertTrue(UserRepository.GET_USER_VILLAGE_IDS.startsWith("select uv.village_id from user_village uv "));
        assertTrue(UserRepository.GET_USER_VILLAGE_IDS.contains("uv.user_id = :userId"));
        assertTrue(UserRepository.GET_USER_VILLAGE_IDS.contains("uv.is_active = true"));
        assertTrue(UserRepository.GET_USER_VILLAGE_IDS.contains("uv.is_deleted = false"));
        assertFalse(UserRepository.GET_USER_VILLAGE_IDS.contains("join user.villages"));
    }

    @Test
    @DisplayName("UHIS-3327: geo scope filters evaluate the UNION ALL subquery once via = ANY(ARRAY(...)), "
            + "not IN (subquery), which Postgres plans as a per-row nested-loop semi join (~36 s on prod)")
    void geoScopeFilters_useAnyArrayInsteadOfInSubquery() {
        assertEquals(" AND result.id = ANY(ARRAY(" + UserRepository.USER_GEO_CHIEFDOM_SUBQUERY + "))",
                UserRepository.USER_GEO_CHIEFDOM_SCOPE_FILTER);
        assertEquals(" AND result.id = ANY(ARRAY(" + UserRepository.USER_GEO_DISTRICT_SUBQUERY + "))",
                UserRepository.USER_GEO_DISTRICT_SCOPE_FILTER);
        assertFalse(UserRepository.USER_GEO_CHIEFDOM_SCOPE_FILTER.contains("result.id IN ("));
        assertFalse(UserRepository.USER_GEO_DISTRICT_SCOPE_FILTER.contains("result.id IN ("));
    }

    @Test
    @DisplayName("UHIS-3327: every chiefdom/district scoped list query (data and count) carries the "
            + "= ANY(ARRAY(...)) geo filter exactly once")
    void scopedListQueries_includeGeoFilterOnce() {
        String chiefdom = UserRepository.USER_GEO_CHIEFDOM_SCOPE_FILTER;
        String district = UserRepository.USER_GEO_DISTRICT_SCOPE_FILTER;

        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE, chiefdom));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE_COUNT, chiefdom));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_DISTRICT_SCOPE, district));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_DISTRICT_SCOPE_COUNT, district));
        assertEquals(1, occurrences(UserRepository.GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_CHIEFDOM_SCOPE, chiefdom));
        assertEquals(1, occurrences(UserRepository.GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_CHIEFDOM_SCOPE_COUNT, chiefdom));
        assertEquals(1, occurrences(UserRepository.GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_DISTRICT_SCOPE, district));
        assertEquals(1, occurrences(UserRepository.GET_USERS_WITH_SUPER_ADMINS_NATIVE_WITH_DISTRICT_SCOPE_COUNT, district));
        // the scoped queries keep their other filters and still bind :chiefdomIds / :districtIds
        assertTrue(UserRepository.GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE.contains("scoped_geo.chiefdom_id IN (:chiefdomIds)"));
        assertTrue(UserRepository.GET_USERS_NATIVE_WITH_DISTRICT_SCOPE.contains("scoped_geo.district_id IN (:districtIds)"));
    }

    @Test
    @DisplayName("UHIS-3513: the facility scope filter matches on the org/tenant link only, never on "
            + "village coverage, which spans several facilities")
    void facilityScopeFilter_matchesOrgAndTenantLinkOnly() {
        String subquery = UserRepository.USER_FACILITY_SUBQUERY;

        // the two ways a user belongs to a facility
        assertTrue(subquery.contains("FROM user_organization uo"));
        assertTrue(subquery.contains("FROM \"user\" u"));
        // a village is served by several facilities, so it is not a membership signal
        assertFalse(subquery.contains("health_facility_village"));
        assertFalse(subquery.contains("user_village"));
        // keyed on the facility tenant id, which is what the facility filter sends
        assertTrue(subquery.contains("WHERE scoped_facility.tenant_id IN (:facilityTenantIds)"));
        // same planner treatment as the geo scope filters (UHIS-3327)
        assertTrue(UserRepository.USER_FACILITY_SCOPE_FILTER.contains("result.id = ANY(ARRAY("));
        assertFalse(UserRepository.USER_FACILITY_SCOPE_FILTER.contains("result.id IN ("));
    }

    @Test
    @DisplayName("UHIS-3513: the facility scoped list queries narrow the geo scope instead of replacing it")
    void facilityScopedListQueries_keepGeoFilterAndAddFacilityFilter() {
        String chiefdom = UserRepository.USER_GEO_CHIEFDOM_SCOPE_FILTER;
        String district = UserRepository.USER_GEO_DISTRICT_SCOPE_FILTER;
        String facility = UserRepository.USER_FACILITY_SCOPE_FILTER;

        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_CHIEFDOM_AND_FACILITY_SCOPE, chiefdom));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_CHIEFDOM_AND_FACILITY_SCOPE, facility));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_CHIEFDOM_AND_FACILITY_SCOPE_COUNT, chiefdom));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_CHIEFDOM_AND_FACILITY_SCOPE_COUNT, facility));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_DISTRICT_AND_FACILITY_SCOPE, district));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_DISTRICT_AND_FACILITY_SCOPE, facility));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_DISTRICT_AND_FACILITY_SCOPE_COUNT, district));
        assertEquals(1, occurrences(UserRepository.GET_USERS_NATIVE_WITH_DISTRICT_AND_FACILITY_SCOPE_COUNT, facility));
        // the plain geo queries must stay free of it, so an unselected facility filter costs nothing
        assertEquals(0, occurrences(UserRepository.GET_USERS_NATIVE_WITH_CHIEFDOM_SCOPE, facility));
        assertEquals(0, occurrences(UserRepository.GET_USERS_NATIVE_WITH_DISTRICT_SCOPE, facility));
    }

    private static int occurrences(String text, String part) {
        int count = 0;
        for (int i = text.indexOf(part); i >= 0; i = text.indexOf(part, i + part.length())) {
            count++;
        }
        return count;
    }
}
