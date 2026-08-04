package com.mdtlabs.coreplatform.userservice.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRepositoryTest {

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
}
