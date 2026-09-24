package com.mdtlabs.coreplatform.authservice.service.impl;

import java.util.HashSet;
import java.util.Objects;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.authservice.AuthServiceConstants;
import com.mdtlabs.coreplatform.authservice.authenticationserver.DistrictCodeResolver;
import com.mdtlabs.coreplatform.authservice.repository.UserRepository;
import com.mdtlabs.coreplatform.authservice.service.MigrationImpersonationService;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ContextsDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Audit;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.repository.AuditLogRepository;
import com.mdtlabs.coreplatform.commonservice.common.security.InternalAssertionService;

/**
 * <p>
 * See {@link MigrationImpersonationService}.
 * </p>
 */
@Service
public class MigrationImpersonationServiceImpl implements MigrationImpersonationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private InternalAssertionService internalAssertionService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Autowired
    private DistrictCodeResolver districtCodeResolver;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public ContextsDTO mintAssertionForUser(UserContextDTO caller, Long targetUserId) {
        assertCallerIsAuthorized(caller);
        User targetUser = userRepository.findById(targetUserId)
                .filter(user -> !user.isDeleted())
                .orElseThrow(() -> new DataNotFoundException(20004));

        UserContextDTO targetContext = buildUserContext(targetUser);
        String assertion = internalAssertionService.mint(targetContext);
        auditImpersonation(caller, targetUser);

        ContextsDTO response = new ContextsDTO(targetContext, null);
        response.setInternalAssertion(assertion);
        return response;
    }

    /**
     * <p>
     * Only a {@code JOB_USER} caller that also holds {@code ROLE_MIGRATION_IMPERSONATOR} may mint
     * an assertion for an arbitrary user id - deliberately narrower than every other JOB_USER use,
     * since this is the one path that can stand in for an inactive user.
     * </p>
     */
    private void assertCallerIsAuthorized(UserContextDTO caller) {
        boolean isAuthorized = Objects.nonNull(caller) && Boolean.TRUE.equals(caller.getIsJobUser())
                && caller.getRoles().stream()
                        .anyMatch(role -> Constants.ROLE_MIGRATION_IMPERSONATOR.equalsIgnoreCase(role.getName()));
        if (!isAuthorized) {
            throw new ForbiddenException(20003);
        }
    }

    /**
     * <p>
     * Mirrors {@code AuthenticationSuccess.getLoggedInUser()}'s construction of a
     * {@link UserContextDTO} from a {@link User}, but from a directly loaded (possibly inactive)
     * row rather than a Spring Security principal, and always as a non-job, non-super user - the
     * impersonated identity's own roles are carried across as-is.
     * </p>
     */
    private UserContextDTO buildUserContext(User user) {
        UserContextDTO userContextDTO = new ModelMapper().map(user, UserContextDTO.class);
        userContextDTO.setOrganizationIds(Objects.nonNull(user.getOrganizations())
                ? user.getOrganizations().stream().map(BaseEntity::getId).collect(Collectors.toSet())
                : new HashSet<>());
        userContextDTO.setIsSuperUser(user.getRoles().stream()
                .anyMatch(role -> role.getName().equalsIgnoreCase(Constants.ROLE_SUPER_USER)));
        userContextDTO.setIsJobUser(false);
        userContextDTO.setDistrictCode(districtCodeResolver.resolve(user));
        // Non-null placeholder, never the caller's own live token: AuthenticationFilter's fast
        // path only checks this field for non-null before trusting a verified assertion.
        userContextDTO.setAuthorization(AuthServiceConstants.INTERNAL_ASSERTION_AUTH_PLACEHOLDER);
        return userContextDTO;
    }

    /**
     * <p>
     * Records every impersonation mint as its own {@link Audit} row - this isn't a normal entity
     * CRUD event, so it isn't picked up by the Hibernate audit listener (UHIS-1526) and must be
     * written explicitly.
     * </p>
     */
    private void auditImpersonation(UserContextDTO caller, User targetUser) {
        Audit audit = new Audit();
        audit.setEntity(User.class.getSimpleName());
        audit.setAction(AuthServiceConstants.AUDIT_ACTION_MIGRATION_IMPERSONATION);
        audit.setEntityId(targetUser.getId());
        audit.setColumnName(AuthServiceConstants.AUDIT_COLUMN_IMPERSONATED_BY);
        audit.setNewValue(caller.getUsername());
        audit.setCreatedBy(caller.getId());
        audit.setUpdatedBy(caller.getId());
        auditLogRepository.save(audit);
    }
}
