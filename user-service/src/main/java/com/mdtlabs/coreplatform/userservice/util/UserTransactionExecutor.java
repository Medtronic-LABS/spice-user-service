package com.mdtlabs.coreplatform.userservice.util;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/**
 * <p>
 * Runs short database units of work in their own transaction. It is a separate bean on purpose: the transactional
 * methods are public and called through the Spring proxy, so callers in the same class (where {@code @Transactional}
 * on a self-invoked method would be ignored) can still wrap just the persistence work and keep Feign / network calls
 * outside the transaction.
 * </p>
 * <p>
 * With {@code spring.jpa.open-in-view=false} an entity returned by a repository call outside a transaction is
 * detached, so a lazy association that is read later (by service code, ModelMapper, or by Jackson through the DTO
 * getters that re-map {@link Role}) fails with {@code LazyInitializationException}. {@link #loadUser} and
 * {@link #loadUsers} run the finder and initialise the requested associations inside the transaction, so the
 * returned entities can be read after it has closed.
 * </p>
 */
@Component
public class UserTransactionExecutor {

    /**
     * The lazy {@link User} associations that can be initialised. {@link #ROLES} also initialises the lazy
     * collections of each {@link Role} ({@code reportPrivileges}, {@code countryRoles}), which the response DTOs read
     * when they are serialised.
     */
    public enum Association {
        ROLES, ORGANIZATIONS, VILLAGES, INSIGHT_ORGANIZATIONS, REPORT_ORGANIZATIONS
    }

    /**
     * Runs the finder in a read-only transaction and initialises the given associations of the result.
     *
     * @param finder       the repository lookup, it must not call any remote service
     * @param associations the associations the caller reads after the transaction
     * @return the user with the associations initialised, or null when the finder returns null
     */
    @Transactional(readOnly = true)
    public User loadUser(Supplier<User> finder, Association... associations) {
        User user = finder.get();
        if (Objects.nonNull(user)) {
            initialize(user, associations);
        }
        return user;
    }

    /**
     * Runs the finder in a read-only transaction and initialises the given associations of every user returned.
     *
     * @param finder       the repository lookup, it must not call any remote service
     * @param associations the associations the caller reads after the transaction
     * @return the users with the associations initialised, or null when the finder returns null
     */
    @Transactional(readOnly = true)
    public List<User> loadUsers(Supplier<List<User>> finder, Association... associations) {
        List<User> users = finder.get();
        if (Objects.nonNull(users)) {
            initialize(users, associations);
        }
        return users;
    }

    /**
     * Runs the database work in a read-write transaction, so entities loaded, changed and saved inside it stay
     * managed and the change is flushed on commit.
     *
     * @param work the repository work, it must not call any remote service
     * @param <T>  the result type
     * @return what the work returned
     */
    @Transactional
    public <T> T write(Supplier<T> work) {
        return work.get();
    }

    /**
     * Same as {@link #write(Supplier)} for work without a result.
     *
     * @param work the repository work, it must not call any remote service
     */
    @Transactional
    public void execute(Runnable work) {
        work.run();
    }

    /**
     * Initialises the associations of the user. Must run inside a transaction on a managed user.
     *
     * @param user         the user, may be null
     * @param associations the associations to initialise
     */
    public static void initialize(User user, Association... associations) {
        if (Objects.isNull(user)) {
            return;
        }
        for (Association association : associations) {
            switch (association) {
                case ROLES -> initializeRoles(user.getRoles());
                case ORGANIZATIONS -> Hibernate.initialize(user.getOrganizations());
                case VILLAGES -> Hibernate.initialize(user.getVillages());
                case INSIGHT_ORGANIZATIONS -> Hibernate.initialize(user.getInsightUserOrganization());
                case REPORT_ORGANIZATIONS -> Hibernate.initialize(user.getReportUserOrganization());
            }
        }
    }

    /**
     * Initialises the associations of every user. Must run inside a transaction on managed users.
     *
     * @param users        the users, may be null
     * @param associations the associations to initialise
     */
    public static void initialize(Collection<User> users, Association... associations) {
        if (Objects.nonNull(users)) {
            users.forEach(user -> initialize(user, associations));
        }
    }

    private static void initializeRoles(Collection<Role> roles) {
        Hibernate.initialize(roles);
        if (Objects.nonNull(roles)) {
            roles.forEach(role -> {
                Hibernate.initialize(role.getReportPrivileges());
                Hibernate.initialize(role.getCountryRoles());
            });
        }
    }
}
