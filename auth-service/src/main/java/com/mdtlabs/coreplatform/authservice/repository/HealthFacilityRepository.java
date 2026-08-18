package com.mdtlabs.coreplatform.authservice.repository;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;

/**
 * <p>
 * Repository used at login to resolve the district code(s) a facility-scoped user (e.g. Nurse,
 * CHCP) belongs to via their organization's linked health facility, for users who have no direct
 * {@code user_village} assignment - see UHIS-1885.
 * </p>
 */
@Repository
public interface HealthFacilityRepository extends JpaRepository<HealthFacility, Long> {

    /**
     * Scalar projection deliberately avoids loading the full {@link HealthFacility} entity.
     * {@code Organization.formDataId} is the health facility's id for facility-linked orgs.
     */
    @Query("select distinct hf.district.code from HealthFacility hf where hf.id in "
            + "(select o.formDataId from Organization o where o.id in :organizationIds)")
    Set<String> findDistinctDistrictCodesByOrganizationIds(@Param("organizationIds") Set<Long> organizationIds);
}
