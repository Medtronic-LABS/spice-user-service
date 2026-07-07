package com.mdtlabs.coreplatform.userservice.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
}
