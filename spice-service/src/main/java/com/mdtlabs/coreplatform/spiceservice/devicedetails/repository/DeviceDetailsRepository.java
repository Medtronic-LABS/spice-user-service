package com.mdtlabs.coreplatform.spiceservice.devicedetails.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.common.model.entity.DeviceDetails;
import com.mdtlabs.coreplatform.common.model.entity.Site;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the user module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @author VigneshKumar created on Jun 20, 2022
 */
@Repository
public interface DeviceDetailsRepository extends JpaRepository<DeviceDetails, Long> {	
    
    
    /**
     * Gets device details by user id, tenant id and device id.
     *
     * @param userId - user id
     * @param tenantId - tenant id
     * @param deviceId - device id
     * @return DeviceDetails - entity
     */
    public DeviceDetails findByUserIdAndTenantIdAndDeviceId(Long userId, Long tenantId, String deviceId); 
    
    /**
     * Gets device details by ref id.
     *
     * @param refId - ref id
     * @return DeviceDetails - entity
     */
    public DeviceDetails findByRefId(String refId);
}
