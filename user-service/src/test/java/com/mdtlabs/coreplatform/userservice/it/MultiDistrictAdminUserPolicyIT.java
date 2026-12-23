package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.service.geoscope.MultiDistrictAdminUserPolicy;

/**
 * UHIS-3796 part (d), against the real database and the Flyway-seeded roles: the role query the DSO user
 * checks rely on, and which seeded roles hide a user from a DSO.
 */
class MultiDistrictAdminUserPolicyIT extends AbstractUserServiceIT {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MultiDistrictAdminUserPolicy policy;

    @Test
    void findRolesByUserId_returnsEveryRoleWithItsGroup() {
        long userId = data.user("uhis3796_am_report_" + System.nanoTime(), UserItData.SEED_TENANT_ID, true);
        data.role(userId, UserItData.ROLE_AREA_MANAGER);
        data.role(userId, UserItData.ROLE_REPORT_ADMIN);

        List<Role> roles = userRepository.findRolesByUserId(userId);

        Set<String> names = roles.stream().map(Role::getName).collect(Collectors.toSet());
        assertEquals(Set.of("AREA_MANAGER", "REPORT_ADMIN"), names);
        assertTrue(roles.stream().anyMatch(role -> "REPORT_ADMIN".equals(role.getName())
                && "REPORTS".equals(role.getGroupName())));
    }

    @Test
    void hiddenRoleNames_fromTheSeededRoles_hideHoDsoAndAdmins_butNotAssignableOrReportRoles() {
        List<String> hidden = policy.hiddenRoleNames();

        assertTrue(hidden.containsAll(List.of("HO", "MULTI_DISTRICT_ADMIN", "SUPER_ADMIN", "SUPER_USER",
                "REGION_ADMIN")), hidden.toString());
        assertFalse(hidden.contains("REPORT_ADMIN"));
        MultiDistrictAdminUserPolicy.ASSIGNABLE_ROLE_NAMES.forEach(name -> assertFalse(hidden.contains(name), name));
    }

    @Test
    void assertUserManageable_dsoCaller_allowsAnAreaManagerWithReportAdmin_refusesAReportOnlyUser() {
        long areaManager = data.user("uhis3796_am_" + System.nanoTime(), UserItData.SEED_TENANT_ID, true);
        data.role(areaManager, UserItData.ROLE_AREA_MANAGER);
        data.role(areaManager, UserItData.ROLE_REPORT_ADMIN);
        long reportOnly = data.user("uhis3796_report_" + System.nanoTime(), UserItData.SEED_TENANT_ID, true);
        data.role(reportOnly, UserItData.ROLE_REPORT_ADMIN);
        loggedInAsDso();

        assertDoesNotThrow(() -> policy.assertUserManageable(areaManager));
        assertThrows(ForbiddenException.class, () -> policy.assertUserManageable(reportOnly));
    }

    private void loggedInAsDso() {
        long dsoId = data.user("uhis3796_dso_" + System.nanoTime(), UserItData.SEED_TENANT_ID, true);
        long dsoRoleId = data.count("select id from role where name = 'MULTI_DISTRICT_ADMIN'");
        data.role(dsoId, dsoRoleId);
        UserContextDTO caller = new UserContextDTO();
        caller.setId(dsoId);
        UserContextHolder.setUserDto(caller);
    }
}
