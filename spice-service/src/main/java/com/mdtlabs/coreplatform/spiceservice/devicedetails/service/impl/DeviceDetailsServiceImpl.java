package com.mdtlabs.coreplatform.spiceservice.devicedetails.service.impl;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.entity.DeviceDetails;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.spiceservice.devicedetails.repository.DeviceDetailsRepositary;
import com.mdtlabs.coreplatform.spiceservice.devicedetails.service.DeviceDetailsService;

/**
 * This class implements the DeviceDetailsService interface and contains actual
 * business logic to perform operations on PatientVisit entity.
 *
 * @author Nandhakumar Karthikeyan
 */
@Service
public class DeviceDetailsServiceImpl implements DeviceDetailsService {
    
    @Autowired
    private DeviceDetailsRepositary deviceDetailsRepositary;

    
    /**
	 * {@inheritDoc}
	 */
    public Map<String, Long> validateDeviceDetails(DeviceDetails deviceDetails) {
        DeviceDetails response;
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        UserDTO userDto = UserContextHolder.getUserDto();
        DeviceDetails existingDeviceDetails = deviceDetailsRepositary
        	.findByUserIdAndTenantIdAndDeviceId(userDto.getId(), deviceDetails.getTenantId(),
        	deviceDetails.getDeviceId());
        if (!Objects.isNull(existingDeviceDetails)) {
            mapper.map(deviceDetails, existingDeviceDetails);
            existingDeviceDetails.setLastLoggedIn(new Date());
            response = deviceDetailsRepositary.save(existingDeviceDetails);
        } else {
            deviceDetails.setUserId(userDto.getId());
            deviceDetails.setLastLoggedIn(new Date());
            response = deviceDetailsRepositary.save(deviceDetails);
        }
        return Map.of("id", response.getId());
    }
    
    
    public DeviceDetails getDeviceByRefId(String refId) {
        return deviceDetailsRepositary.findByRefId(refId);
    }

}