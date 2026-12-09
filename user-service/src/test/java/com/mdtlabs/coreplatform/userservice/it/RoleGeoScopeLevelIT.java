package com.mdtlabs.coreplatform.userservice.it;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.userservice.repository.RoleRepository;

/**
 * <p>
 * UHIS-3593 P2 regression, against the real database (not a mock): {@code role.geo_scope_level}
 * is {@code NOT NULL} with no application-level default before this fix, so a plain {@code new
 * Role()} built in Java - the shape {@code RoleServiceImpl.addRole}/{@code updateRole} take - would
 * insert an explicit NULL via Hibernate and fail the column constraint. {@link Role#geoScopeLevel}
 * now defaults to {@code "NONE"} in Java, independent of the column's own SQL default, so this
 * save succeeds. Also exercises the {@code role_geo_scope_level_check} CHECK constraint
 * (V2026_12_08_001) directly against Postgres.
 * </p>
 */
class RoleGeoScopeLevelIT extends AbstractUserServiceIT {

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void savingANewRoleWithoutSettingGeoScopeLevel_defaultsToNoneInsteadOfViolatingNotNull() {
        Role role = new Role();
        role.setName("UHIS_3593_IT_TEST_ROLE_" + System.nanoTime());
        role.setSuiteAccessName("mob");

        Role saved = roleRepository.saveAndFlush(role);

        assertEquals("NONE", saved.getGeoScopeLevel());
        Role reloaded = roleRepository.findById(saved.getId()).orElseThrow();
        assertEquals("NONE", reloaded.getGeoScopeLevel());
    }

    @Test
    void savingARoleWithAnUnrecognizedGeoScopeLevel_violatesTheCheckConstraint() {
        Role role = new Role();
        role.setName("UHIS_3593_IT_TEST_BOGUS_ROLE_" + System.nanoTime());
        role.setSuiteAccessName("mob");
        role.setGeoScopeLevel("BOGUS");

        assertThrows(DataIntegrityViolationException.class, () -> roleRepository.saveAndFlush(role));
    }

    @Test
    void savingARoleWithARecognizedGeoScopeLevel_succeeds() {
        Role role = new Role();
        role.setName("UHIS_3593_IT_TEST_CHIEFDOM_ROLE_" + System.nanoTime());
        role.setSuiteAccessName("mob");
        role.setGeoScopeLevel("CHIEFDOM");

        Role saved = roleRepository.saveAndFlush(role);

        assertEquals("CHIEFDOM", saved.getGeoScopeLevel());
        assertNotNull(saved.getId());
    }
}
