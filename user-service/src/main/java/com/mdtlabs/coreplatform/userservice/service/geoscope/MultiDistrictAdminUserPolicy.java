package com.mdtlabs.coreplatform.userservice.service.geoscope;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScopeResolver;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.userservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;

/**
 * Which users a {@code MULTI_DISTRICT_ADMIN} ("DSO" in Bangladesh) may create, see and change (UHIS-3796).
 *
 * <p>Location rules elsewhere read {@code role.geo_scope_level}, never role names. This class is the
 * exception, on purpose: <em>which roles</em> a DSO may hand out is a product decision about role
 * names (UHIS-3796 comment 54457, decided 2026-12-12), not a geography rule, so it is keyed on names.
 * Every method is a no-op for any caller who is not a DSO, so other roles are unchanged.</p>
 *
 * <ul>
 *   <li><b>Create and update:</b> a DSO may assign only {@link #ASSIGNABLE_ROLE_NAMES}. On update it may
 *       also keep a {@code REPORTS}-group role the user already holds (for example an Area Manager who is
 *       also a Report Admin), but not add one. A role whose {@code geo_scope_level} is {@code DIVISION}
 *       is refused even when it is in the list, because a DIVISION user's access would reach districts
 *       outside the DSO's own. Since UHIS-3896 moved the telecounselors to DISTRICT no role is
 *       DIVISION-scoped (asserted by {@code TelecounselorGeoScopeMigrationIT}), so this check is
 *       defensive: it fires only if a role is moved back to DIVISION later.</li>
 *   <li><b>See and change:</b> a DSO manages a user only if the user holds at least one assignable role
 *       and every other role is in the {@code REPORTS} group. So HO users, other DSOs, admins and
 *       report-only users are hidden and refused. The user's location is checked separately by
 *       {@link GeoScopeService}.</li>
 * </ul>
 */
@Component
public class MultiDistrictAdminUserPolicy {

    public static final String ROLE_MULTI_DISTRICT_ADMIN = "MULTI_DISTRICT_ADMIN";

    /** The roles a DSO may assign (UHIS-3796 comment 54457). Role names, see the class comment. */
    public static final Set<String> ASSIGNABLE_ROLE_NAMES = Set.of(
            Constants.ROLE_SHASTIYA_KORMI,
            Constants.ROLE_PROGRAM_ORGANIZER,
            Constants.ROLE_FIELD_ORGANIZER,
            Constants.ROLE_AREA_MANAGER,
            Constants.ROLE_DIVISIONAL_MANAGER,
            Constants.ROLE_NURSE,
            Constants.ROLE_CHCP,
            Constants.ROLE_HE,
            Constants.ROLE_TECHNICAL_TELECOUNSELOR,
            Constants.ROLE_NON_TECHNICAL_TELECOUNSELOR);

    private static final int FORBIDDEN_ERROR_CODE = 1001;
    private static final int VALIDATION_ERROR_CODE = 21011;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public MultiDistrictAdminUserPolicy(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    /**
     * True when the logged-in user is a DSO. Reads the token first, then the database, because the token's
     * roles can be stale (a role granted after login); same fallback {@code isHeadOffice} uses.
     */
    public boolean appliesToCurrentUser() {
        UserContextDTO caller = UserContextHolder.getUserDto();
        if (caller == null || caller.getId() == null) {
            return false;
        }
        boolean inToken = caller.getRoles() != null && caller.getRoles().stream()
                .anyMatch(role -> role != null && ROLE_MULTI_DISTRICT_ADMIN.equals(role.getName()));
        return inToken || userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                caller.getId(), ROLE_MULTI_DISTRICT_ADMIN);
    }

    /**
     * Refuses a create or update by a DSO that assigns a role it may not assign. Runs before anything is
     * written. {@code targetUserId} is null on create; on update the user's current {@code REPORTS} roles
     * may be kept.
     *
     * @param requestedRoles the roles the request assigns
     * @param targetUserId   the user being updated, or null on create
     */
    public void assertRolesAssignable(Collection<Role> requestedRoles, Long targetUserId) {
        if (requestedRoles == null || requestedRoles.isEmpty() || !appliesToCurrentUser()) {
            return;
        }
        List<Long> keptReportRoleIds = targetUserId == null ? List.of()
                : userRepository.findRolesByUserId(targetUserId).stream()
                        .filter(MultiDistrictAdminUserPolicy::isReportsRole)
                        .map(Role::getId)
                        .toList();
        boolean hasAssignableRole = false;
        for (Role role : requestedRoles) {
            if (role == null) {
                continue;
            }
            if (ASSIGNABLE_ROLE_NAMES.contains(role.getName())) {
                if (GeoScopeResolver.LEVEL_DIVISION.equals(role.getGeoScopeLevel())) {
                    throw notAssignable(role);
                }
                hasAssignableRole = true;
            } else if (!(isReportsRole(role) && keptReportRoleIds.contains(role.getId()))) {
                throw notAssignable(role);
            }
        }
        if (!hasAssignableRole) {
            // Only kept report roles: the user would drop out of the DSO's reach the moment it is saved.
            throw new BadRequestException(VALIDATION_ERROR_CODE, "Select at least one role you are allowed to assign");
        }
    }

    /**
     * Refuses a DSO acting on a user it may not manage (see the class comment). The DSO's own account is
     * always allowed, so it can open its own details. Location is not checked here.
     *
     * @param userId the target user
     */
    public void assertUserManageable(Long userId) {
        if (userId == null || !appliesToCurrentUser()) {
            return;
        }
        if (Objects.equals(userId, UserContextHolder.getUserDto().getId())) {
            return;
        }
        if (!isManageable(userRepository.findRolesByUserId(userId))) {
            throw new ForbiddenException(FORBIDDEN_ERROR_CODE);
        }
    }

    /**
     * {@link #assertUserManageable} as a test, for filtering a list (UHIS-3796): true for a non-DSO caller and for
     * the DSO's own account, otherwise whether the DSO may manage the user's roles.
     *
     * @param userId the target user
     * @return true when the caller may see the user
     */
    public boolean isUserManageable(Long userId) {
        if (userId == null || !appliesToCurrentUser()) {
            return true;
        }
        if (Objects.equals(userId, UserContextHolder.getUserDto().getId())) {
            return true;
        }
        return isManageable(userRepository.findRolesByUserId(userId));
    }

    /**
     * The role filter for a DSO's user list: the roles the list would otherwise show, narrowed to the
     * assignable ones; all assignable roles when there was no filter. May be empty.
     *
     * @param roleNames the role filter computed for the list, or null for none
     * @return the narrowed filter
     */
    public List<String> visibleRoleNames(List<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            return new ArrayList<>(ASSIGNABLE_ROLE_NAMES);
        }
        return roleNames.stream().filter(ASSIGNABLE_ROLE_NAMES::contains).distinct().toList();
    }

    /**
     * Roles that hide a user from a DSO's list: every role that is neither assignable nor in the
     * {@code REPORTS} group. Read from the database so a role added later is hidden by default.
     *
     * @return role names to exclude
     */
    public List<String> hiddenRoleNames() {
        return roleRepository.findAll().stream()
                .filter(role -> role != null && role.getName() != null)
                .filter(role -> !ASSIGNABLE_ROLE_NAMES.contains(role.getName()) && !isReportsRole(role))
                .map(Role::getName)
                .distinct()
                .toList();
    }

    static boolean isManageable(Collection<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            return false;
        }
        boolean hasAssignableRole = false;
        for (Role role : roles) {
            if (role == null) {
                continue;
            }
            if (ASSIGNABLE_ROLE_NAMES.contains(role.getName())) {
                hasAssignableRole = true;
            } else if (!isReportsRole(role)) {
                return false;
            }
        }
        return hasAssignableRole;
    }

    private static boolean isReportsRole(Role role) {
        return Constants.GROUP_NAME_REPORTS.equals(role.getGroupName());
    }

    private static BadRequestException notAssignable(Role role) {
        String label = role.getDisplayName() != null ? role.getDisplayName() : role.getName();
        return new BadRequestException(VALIDATION_ERROR_CODE,
                String.format("You are not allowed to assign the %s role", label));
    }
}
