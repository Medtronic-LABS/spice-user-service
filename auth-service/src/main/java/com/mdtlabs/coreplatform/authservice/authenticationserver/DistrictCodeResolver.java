package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.authservice.repository.DistrictRepository;
import com.mdtlabs.coreplatform.authservice.repository.HealthFacilityRepository;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/**
 * <p>
 * Resolves the single district code a user's assigned villages belong to, for ambient
 * FHIR read-partition scoping (UHIS-1885). Shared by {@link AuthenticationSuccess} (a real
 * {@code /session} login) and the migration-impersonation assertion path (UHIS-2542, which builds
 * a {@code UserContextDTO} directly from a - possibly inactive - {@link User} row rather than from
 * a Spring Security principal), so the two never drift apart on this rule.
 * </p>
 */
@Component
public class DistrictCodeResolver {

    @Autowired
    private DistrictRepository districtRepository;

    @Autowired
    private HealthFacilityRepository healthFacilityRepository;

    /**
     * <p>
     * Resolves the district code, or {@code null} if the user is a Telecounselor (whose access is
     * intentionally cross-district, UHIS-1969), has no villages or organization-linked health
     * facility (and is not chiefdom-scoped), or those span more than one district.
     * </p>
     *
     * @param user {@link User} the user to resolve a district for
     * @return the resolved district code, or {@code null}
     */
    public String resolve(User user) {
        boolean isTelecounselor = user.getRoles().stream()
                .anyMatch(role -> Constants.TELECOUNSELOR_ROLES.contains(role.getName()));
        if (isTelecounselor) {
            return null;
        }
        if (Objects.nonNull(user.getVillages()) && !user.getVillages().isEmpty()) {
            Set<Long> villageIds = user.getVillages().stream().map(BaseEntity::getId).collect(Collectors.toSet());
            Set<String> districtCodes = districtRepository.findDistinctCodesByVillageIds(villageIds);
            return districtCodes.size() == 1 ? districtCodes.iterator().next() : null;
        }
        // Facility-scoped roles (e.g. Nurse, CHCP) have no user_village row - fall back to the
        // district of their organization's linked health facility instead.
        if (Objects.nonNull(user.getOrganizations()) && !user.getOrganizations().isEmpty()) {
            Set<Long> organizationIds = user.getOrganizations().stream().map(BaseEntity::getId).collect(Collectors.toSet());
            Set<String> districtCodes = healthFacilityRepository.findDistinctDistrictCodesByOrganizationIds(organizationIds);
            return districtCodes.size() == 1 ? districtCodes.iterator().next() : null;
        }
        // Chiefdom-scoped roles (e.g. HE) are allocated via user_chiefdom and have neither villages
        // nor organizations - without this they resolve to null and every FHIR read goes to _ALL.
        boolean isChiefdomScoped = user.getRoles().stream()
                .anyMatch(role -> Constants.CHIEFDOM_SCOPED_ROLES.contains(role.getName()));
        if (isChiefdomScoped) {
            Set<String> districtCodes = districtRepository.findDistinctCodesByUserChiefdoms(user.getId());
            return districtCodes.size() == 1 ? districtCodes.iterator().next() : null;
        }
        return null;
    }
}
