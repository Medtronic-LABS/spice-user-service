package com.mdtlabs.coreplatform.userservice.it;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;

/**
 * <p>
 * Inserts the rows the integration tests need straight through JDBC, so the data exists regardless of the
 * persistence-context behaviour under test. Roles, the country and the super user come from the Flyway seed.
 * </p>
 */
final class UserItData {

    static final long ROLE_SUPER_USER = 1L;
    static final long ROLE_CHA = 12L;
    static final long ROLE_CHW = 34L;
    static final long ROLE_SK = 35L;
    static final long ROLE_AREA_MANAGER = 36L;
    static final long ROLE_PO = 38L;
    static final long ROLE_REPORT_ADMIN = 18L;
    static final long COUNTRY_ID = 1L;
    static final long SUPER_USER_ID = 1L;
    static final long SEED_TENANT_ID = 2L;
    static final String REPORT_PRIVILEGE_A = "IT_PRIVILEGE_A";
    static final String REPORT_PRIVILEGE_B = "IT_PRIVILEGE_B";

    private static final String INSERT_ORGANIZATION = "insert into organization (form_data_id, name, form_name, parent_organization_id) "
            + "values (?, ?, ?, ?) returning id";
    private static final String INSERT_VILLAGE = "insert into village (name, country_id) values (?, ?) returning id";
    private static final String INSERT_USER = "insert into \"user\" (first_name, last_name, gender, phone_number, username, "
            + "country_code, suite_access, tenant_id, country_id, timezone_id, is_active, is_deleted, email, "
            + "forget_password_count, invalid_login_attempts, password_reset_attempts, is_blocked, "
            + "is_password_reset_enabled, is_terms_and_conditions_accepted) "
            + "values (?, ?, 'Male', ?, ?, '880', array['mob'], ?, 1, 2, ?, false, ?, 0, 0, 0, false, false, false) "
            + "returning id";

    private final JdbcTemplate jdbc;

    UserItData(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    long organization(String name, long formDataId) {
        return jdbc.queryForObject(INSERT_ORGANIZATION, Long.class, formDataId, name, "healthfacility", SEED_TENANT_ID);
    }

    long village(String name) {
        return jdbc.queryForObject(INSERT_VILLAGE, Long.class, name, COUNTRY_ID);
    }

    long user(String username, long tenantId, boolean active) {
        return jdbc.queryForObject(INSERT_USER, Long.class, username, username, String.valueOf(username.hashCode() & Integer.MAX_VALUE),
                username, tenantId, active, username + "@example.com");
    }

    void role(long userId, long roleId) {
        jdbc.update("insert into user_role (user_id, role_id) values (?, ?)", userId, roleId);
    }

    void organizations(long userId, long... organizationIds) {
        for (long organizationId : organizationIds) {
            jdbc.update("insert into user_organization (user_id, organization_id) values (?, ?)", userId, organizationId);
        }
    }

    void insightOrganization(long userId, long organizationId) {
        jdbc.update("insert into insight_user_organization (user_id, organization_id) values (?, ?)", userId, organizationId);
    }

    void reportOrganization(long userId, long organizationId) {
        jdbc.update("insert into report_user_organization (user_id, organization_id) values (?, ?)", userId, organizationId);
    }

    void villages(long userId, long... villageIds) {
        for (long villageId : villageIds) {
            jdbc.update("insert into user_village (user_id, village_id) values (?, ?)", userId, villageId);
        }
    }

    /**
     * Seeds an ended assignment: the closed history row {@code user_village}'s delete trigger leaves behind.
     */
    void endedVillage(long userId, long villageId) {
        jdbc.update("insert into user_village (user_id, village_id, is_active, is_deleted, effective_to) "
                + "values (?, ?, false, true, current_timestamp)", userId, villageId);
    }

    void supervisor(long userId, long supervisorId, long tenantId) {
        jdbc.update("insert into user_supervisor (user_id, supervisor_id, tenant_id) values (?, ?, ?)", userId, supervisorId,
                tenantId);
    }

    void reportPrivileges(long roleId, List<String> privileges) {
        jdbc.update("delete from report_privileges where role_id = ?", roleId);
        privileges.forEach(privilege -> jdbc.update(
                "insert into report_privileges (role_id, report_privileges) values (?, ?)", roleId, privilege));
    }

    long count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }
}
