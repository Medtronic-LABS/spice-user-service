package com.mdtlabs.coreplatform.userservice.bootstrap;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.util.PasswordCredentials;
import com.mdtlabs.coreplatform.userservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;

/**
 * Creates the super user and the job user on first run, from the installer's settings, so that no account or
 * password lives in a migration.
 * <p>
 * For each of the two roles: if no account has the role yet and the settings are present, create one. An existing
 * account is never changed, and a missing setting only logs what to set. The "password" settings hold the credential
 * the clients send at login (the HMAC-SHA512 hex of the password, 128 lowercase hex characters), not the password
 * itself; this is also what offline-service and fhir-mapper send for the job user, so one value serves all three.
 * It is stored the same way as any other credential ({@link PasswordCredentials#replace}).
 * </p>
 * <p>
 * The accounts are created in one transaction behind an advisory lock, because there is no unique index on the
 * username and several replicas can start together.
 * </p>
 */
@Component
public class FirstRunBootstrap implements ApplicationRunner {

    /** What a web or mobile client sends: HMAC-SHA512 as lowercase hex. A plain password fails this on purpose. */
    static final Pattern CREDENTIAL = Pattern.compile("[0-9a-f]{128}");

    private static final String LOCK = "SELECT pg_advisory_xact_lock(hashtext('spice-first-run-bootstrap'))";

    private static final String ROLE_HAS_ACCOUNT = "SELECT count(*) FROM public.\"user\" u "
            + "JOIN public.user_role ur ON ur.user_id = u.id JOIN public.role r ON r.id = ur.role_id "
            + "WHERE r.name = ? AND u.is_deleted = false";

    private final UserRepository userRepository;

    private final RoleRepository roleRepository;

    private final JdbcTemplate jdbcTemplate;

    private final TransactionTemplate transactionTemplate;

    @Value("${app.password-hashing-enabled:false}")
    private boolean passwordHashingEnabled;

    @Value("${app.bootstrap.super-user.username:}")
    private String superUsername;

    @Value("${app.bootstrap.super-user.password:}")
    private String superCredential;

    @Value("${app.bootstrap.super-user.first-name:Super}")
    private String superFirstName;

    @Value("${app.bootstrap.super-user.last-name:User}")
    private String superLastName;

    @Value("${app.bootstrap.super-user.email:}")
    private String superEmail;

    @Value("${app.bootstrap.super-user.phone-number:}")
    private String superPhoneNumber;

    @Value("${app.bootstrap.job-user.username:}")
    private String jobUsername;

    @Value("${app.bootstrap.job-user.password:}")
    private String jobCredential;

    public FirstRunBootstrap(UserRepository userRepository, RoleRepository roleRepository, JdbcTemplate jdbcTemplate,
                             PlatformTransactionManager transactionManager) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    private record Account(String roleName, String username, String credential, String firstName, String lastName,
                           String email, String phoneNumber, String usernameSetting, String passwordSetting) { }

    @Override
    public void run(ApplicationArguments args) {
        bootstrap(new Account(Constants.ROLE_SUPER_USER, superUsername, superCredential, superFirstName,
                superLastName, superEmail, superPhoneNumber, "SUPER_USER_NAME", "SUPER_USER_PASSWORD"));
        bootstrap(new Account(Constants.ROLE_JOB_USER, jobUsername, jobCredential, "Job", "User", null, null,
                "JOB_USER_NAME", "JOB_USER_PASSWORD"));
    }

    private void bootstrap(Account account) {
        try {
            transactionTemplate.executeWithoutResult(status -> create(account));
        } catch (RuntimeException exception) {
            // The service still starts; the log says which account is missing.
            Logger.logError("[BOOTSTRAP] Could not create the " + account.roleName() + " account: "
                    + exception.getMessage());
        }
    }

    private void create(Account account) {
        jdbcTemplate.execute(LOCK);
        Integer existing = jdbcTemplate.queryForObject(ROLE_HAS_ACCOUNT, Integer.class, account.roleName());
        if (existing != null && existing > 0) {
            return;
        }
        if (isBlank(account.username()) || isBlank(account.credential())) {
            Logger.logWarn("[BOOTSTRAP] No " + account.roleName() + " account exists and none was created. Set "
                    + account.usernameSetting() + " and " + account.passwordSetting() + " to create it at start-up.");
            return;
        }
        if (!CREDENTIAL.matcher(account.credential()).matches()) {
            Logger.logError("[BOOTSTRAP] " + account.passwordSetting() + " must be the HMAC-SHA512 of the password as "
                    + "128 lowercase hex characters, the value the login sends, not the password itself. "
                    + "The " + account.roleName() + " account was not created.");
            return;
        }
        if (userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(account.username()) != null) {
            Logger.logError("[BOOTSTRAP] " + account.usernameSetting() + " is already used by another account. The "
                    + account.roleName() + " account was not created.");
            return;
        }
        Role role = roleRepository.getRoleByName(account.roleName());
        if (role == null) {
            Logger.logError("[BOOTSTRAP] The role " + account.roleName() + " does not exist, so the account was not "
                    + "created. Apply the baseline (db/baseline) or the migrations first.");
            return;
        }
        User user = new User();
        user.setUsername(account.username());
        user.setFirstName(account.firstName());
        user.setLastName(account.lastName());
        user.setEmail(blankToNull(account.email()));
        user.setPhoneNumber(blankToNull(account.phoneNumber()));
        user.setSuiteAccess(new HashSet<>(Set.of(role.getSuiteAccessName())));
        user.setRoles(new HashSet<>(Set.of(role)));
        PasswordCredentials.replace(user, account.credential(), passwordHashingEnabled);
        userRepository.save(user);
        Logger.logInfo("[BOOTSTRAP] Created the " + account.roleName() + " account '" + account.username() + "'.");
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String blankToNull(String value) {
        return isBlank(value) ? null : value;
    }
}
