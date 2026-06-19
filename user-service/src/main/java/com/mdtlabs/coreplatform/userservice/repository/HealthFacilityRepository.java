package com.mdtlabs.coreplatform.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;

@Repository
public interface HealthFacilityRepository extends JpaRepository<HealthFacility, Long> {
    /**
     * Finds health facility by tenantId and isDeleted false and isActive true
     * 
     * @param tenantId
     * @return HealthFacility
     */
    HealthFacility findByTenantIdAndIsDeletedFalseAndIsActiveTrue(Long tenantId);
}
