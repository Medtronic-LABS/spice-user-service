package com.mdtlabs.coreplatform.userservice.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.userservice.util.UserTransactionExecutor.Association;

class UserTransactionExecutorTest {

    private final UserTransactionExecutor executor = new UserTransactionExecutor();

    private static User userWithRole() {
        User user = new User();
        user.setId(1L);
        Role role = new Role(2L, "ROLE");
        role.setReportPrivileges(new HashSet<>(Set.of("PRIVILEGE")));
        role.setCountryRoles(new ArrayList<>());
        user.setRoles(new HashSet<>(Set.of(role)));
        return user;
    }

    @Test
    void loadUser_returnsTheFinderResult() {
        User user = userWithRole();

        assertSame(user, executor.loadUser(() -> user, Association.values()));
    }

    @Test
    void loadUser_returnsNullWhenTheFinderFindsNothing() {
        assertNull(executor.loadUser(() -> null, Association.ROLES));
    }

    @Test
    void loadUsers_returnsTheFinderResult() {
        List<User> users = List.of(userWithRole());

        assertSame(users, executor.loadUsers(() -> users, Association.ROLES, Association.ORGANIZATIONS));
    }

    @Test
    void loadUsers_returnsNullWhenTheFinderReturnsNull() {
        assertNull(executor.loadUsers(() -> null, Association.ROLES));
    }

    @Test
    void initialize_toleratesNullAndPlainCollections() {
        UserTransactionExecutor.initialize((User) null, Association.values());
        UserTransactionExecutor.initialize((List<User>) null, Association.values());
        User user = userWithRole();
        user.setRoles(null);

        UserTransactionExecutor.initialize(user, Association.values());
        UserTransactionExecutor.initialize(List.of(userWithRole()), Association.values());
        assertTrue(user.getOrganizations().isEmpty());
    }

    @Test
    void write_runsTheWorkAndReturnsItsResult() {
        AtomicInteger runs = new AtomicInteger();

        assertEquals("done", executor.write(() -> {
            runs.incrementAndGet();
            return "done";
        }));
        executor.execute(runs::incrementAndGet);
        assertEquals(2, runs.get());
    }

    @Test
    void write_propagatesTheFailureOfTheWork() {
        assertThrows(IllegalStateException.class, () -> executor.execute(() -> {
            throw new IllegalStateException();
        }));
    }

    @Test
    void theUnitsOfWorkAreTransactionalOnPublicMethodsOfTheBean() throws NoSuchMethodException {
        Method loadUser = UserTransactionExecutor.class.getMethod("loadUser", java.util.function.Supplier.class,
                Association[].class);
        Method loadUsers = UserTransactionExecutor.class.getMethod("loadUsers", java.util.function.Supplier.class,
                Association[].class);
        Method write = UserTransactionExecutor.class.getMethod("write", java.util.function.Supplier.class);
        Method execute = UserTransactionExecutor.class.getMethod("execute", Runnable.class);

        assertTrue(loadUser.getAnnotation(Transactional.class).readOnly());
        assertTrue(loadUsers.getAnnotation(Transactional.class).readOnly());
        assertEquals(false, write.getAnnotation(Transactional.class).readOnly());
        assertEquals(false, execute.getAnnotation(Transactional.class).readOnly());
    }
}
