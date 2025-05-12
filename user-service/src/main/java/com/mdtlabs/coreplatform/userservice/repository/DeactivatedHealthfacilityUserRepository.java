package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.userservice.model.DeactivatedHealthFacilityUser;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the DeactivatedHealthfacilityUser module action in
 * database. In query annotation (nativeQuery = true) the below query perform
 * like SQL. Otherwise its perform like HQL default value for nativeQuery FALSE.
 * </p>
 *
 * @author Dhanalakshmi M created on Apr 18, 2025
 */
@Repository
public interface DeactivatedHealthfacilityUserRepository extends JpaRepository<DeactivatedHealthFacilityUser, Long> {

    String GET_HEALTH_FACILITY_USER = "select dhu from DeactivatedHealthFacilityUser as dhu join HealthFacility as hf "
            + " on hf.id = dhu.healthFacilityId WHERE (coalesce (:tenantIds) is null or hf.tenantId in (:tenantIds)) ";

    /**
     * This method is used to find an DeactivatedHealthFacilityUser by its id.
     *
     * @param hfId      The id of the hfId.
     * @return DeactivatedHealthFacilityUser The DeactivatedHealthFacilityUser that matches the given parameters.
     */
    DeactivatedHealthFacilityUser findByHealthFacilityId(Long hfId);

    /**
     * This method is used to find an DeactivatedHealthFacilityUser by its id.
     *
     * @param hfIds The ids of the health facilities.
     * @return List of DeactivatedHealthFacilityUsers that matches the given parameters is returned
     */
    List<DeactivatedHealthFacilityUser> findByHealthFacilityIdIn(Set<Long> hfIds);

    /**
     * This method is used to find an DeactivatedHealthFacilityUser by the given tenant id.
     *
     * @param tenantId The tenantId of the health facilities.
     * @return DeactivatedHealthFacilityUser that matches the given parameters is returned
     */
    @Query(value = GET_HEALTH_FACILITY_USER)
    DeactivatedHealthFacilityUser getHealthFacilityUserByTenantId(@Param(Constants.TENANT_IDS) Long tenantId);
}
