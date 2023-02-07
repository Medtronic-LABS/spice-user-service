package com.mdtlabs.coreplatform.spiceservice.devicedetails.service;

import java.util.Map;

import com.mdtlabs.coreplatform.common.model.entity.DeviceDetails;

/**
 * <p>
 * This is an interface to perform any actions in deviceDetails related
 * entities.
 * </p>
 *
 * @author Nandhakumar Karthikeyan created on Jun 20, 2022
 *
 */
public interface DeviceDetailsService {

    /**

	 * This service validates the device details.
	 *
	 * @param deviceDetails  - entity
	 * @return deviceDetails - map of entities
	 */
    public Map<String, Long> validateDeviceDetails(DeviceDetails deviceDetails);

    /**
	 * This service retrieves the device details by Id.
	 *
	 * @param refId          - referenceId
	 * @return deviceDetails - entity
	 */
    public DeviceDetails getDeviceByRefId(String refId);

    /**
     * This method is used to get device details by ref id.
     *
     * @param device_info_id - device info id
     * @return DeviceDetails - entity
     */
    public DeviceDetails findByRefId(String deviceInfoId);

}
