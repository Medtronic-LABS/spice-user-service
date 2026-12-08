package com.mdtlabs.coreplatform.userservice.bootstrap;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.SimpleTransactionStatus;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials;
import com.mdtlabs.coreplatform.userservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FirstRunBootstrapTest {

    private static final String SUPER_CREDENTIAL = "a".repeat(128);
    private static final String JOB_CREDENTIAL = "b".repeat(128);

    private UserRepository userRepository;
    private RoleRepository roleRepository;
    private JdbcTemplate jdbc;
    private FirstRunBootstrap bootstrap;

    @BeforeEach
    void setUp() {
        userRepository = Mockito.mock(UserRepository.class);
        roleRepository = Mockito.mock(RoleRepository.class);
        jdbc = Mockito.mock(JdbcTemplate.class);
        var transactions = Mockito.mock(PlatformTransactionManager.class);
        when(transactions.getTransaction(any())).thenReturn(new SimpleTransactionStatus());
        bootstrap = new FirstRunBootstrap(userRepository, roleRepository, jdbc, transactions);
        set("superUsername", "root");
        set("superCredential", SUPER_CREDENTIAL);
        set("superFirstName", "Super");
        set("superLastName", "User");
        set("superEmail", "");
        set("superPhoneNumber", "");
        set("jobUsername", "jobuser");
        set("jobCredential", JOB_CREDENTIAL);
        set("passwordHashingEnabled", false);
        noAccountsYet();
        when(roleRepository.getRoleByName("SUPER_USER")).thenReturn(role("SUPER_USER", "admin"));
        when(roleRepository.getRoleByName("JOB_USER")).thenReturn(role("JOB_USER", "job"));
    }

    private void set(String field, Object value) {
        ReflectionTestUtils.setField(bootstrap, field, value);
    }

    private void noAccountsYet() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class), any())).thenReturn(0);
    }

    private static Role role(String name, String suiteAccess) {
        Role role = new Role();
        role.setName(name);
        role.setSuiteAccessName(suiteAccess);
        return role;
    }

    private void run() {
        bootstrap.run(new DefaultApplicationArguments());
    }

    private java.util.List<User> saved() {
        var captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, Mockito.atLeast(0)).save(captor.capture());
        return captor.getAllValues();
    }

    @Test
    void createsBothAccountsOnAnEmptyInstall() {
        set("superEmail", "root@example.org");

        run();

        var users = saved();
        assertEquals(2, users.size());
        var superUser = users.get(0);
        assertEquals("root", superUser.getUsername());
        assertEquals("root@example.org", superUser.getEmail());
        assertEquals("SUPER_USER", superUser.getRoles().iterator().next().getName());
        assertEquals(java.util.Set.of("admin"), superUser.getSuiteAccess());
        var jobUser = users.get(1);
        assertEquals("jobuser", jobUser.getUsername());
        assertNull(jobUser.getEmail());
        assertEquals(java.util.Set.of("job"), jobUser.getSuiteAccess());
    }

    @Test
    void storesTheCredentialLikeAnyOtherPassword() {
        run();

        var superUser = saved().get(0);
        assertNull(superUser.getPassword(), "the legacy column is no longer written, even with the flag off (UHIS-3487)");
        assertNotNull(superUser.getPasswordHash());
        assertTrue(PasswordCredentials.matches(superUser, SUPER_CREDENTIAL));
    }

    @Test
    void storesAnArgon2idHashWhenHashingIsOn() {
        set("passwordHashingEnabled", true);

        run();

        var superUser = saved().get(0);
        assertNull(superUser.getPassword());
        assertNotNull(superUser.getPasswordHash());
        assertTrue(PasswordCredentials.matches(superUser, SUPER_CREDENTIAL));
    }

    @Test
    void takesTheLockBeforeLookingForExistingAccounts() {
        run();

        InOrder order = Mockito.inOrder(jdbc);
        order.verify(jdbc).execute(contains("pg_advisory_xact_lock"));
        order.verify(jdbc).queryForObject(anyString(), eq(Integer.class), eq("SUPER_USER"));
    }

    @Test
    void neverTouchesARoleThatAlreadyHasAnAccount() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class), eq("SUPER_USER"))).thenReturn(1);

        run();

        var users = saved();
        assertEquals(1, users.size());
        assertEquals("jobuser", users.get(0).getUsername());
        verify(userRepository, never()).findByUsernameIgnoreCaseAndIsDeletedFalse("root");
    }

    @Test
    void createsNothingWhenTheSettingsAreMissing() {
        set("superUsername", "");
        set("jobCredential", "  ");

        run();

        verify(userRepository, never()).save(any());
    }

    @Test
    void refusesAPlainPasswordInPlaceOfTheCredential() {
        set("superCredential", "correct horse battery staple");
        set("jobCredential", "A".repeat(128));

        run();

        verify(userRepository, never()).save(any());
    }

    @Test
    void refusesAUsernameThatAnotherAccountUses() {
        when(userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse("root")).thenReturn(new User());

        run();

        var users = saved();
        assertEquals(1, users.size());
        assertEquals("jobuser", users.get(0).getUsername());
    }

    @Test
    void createsNothingWhenTheRoleIsMissing() {
        when(roleRepository.getRoleByName("SUPER_USER")).thenReturn(null);
        when(roleRepository.getRoleByName("JOB_USER")).thenReturn(null);

        run();

        verify(userRepository, never()).save(any());
    }

    @Test
    void aFailureOnOneAccountDoesNotStopTheOtherOrTheStartUp() {
        when(roleRepository.getRoleByName("SUPER_USER")).thenThrow(new IllegalStateException("db down"));

        run();

        var users = saved();
        assertEquals(1, users.size());
        assertEquals("jobuser", users.get(0).getUsername());
        verify(userRepository, times(1)).save(any());
    }

    private static String contains(String part) {
        return org.mockito.ArgumentMatchers.contains(part);
    }
}
