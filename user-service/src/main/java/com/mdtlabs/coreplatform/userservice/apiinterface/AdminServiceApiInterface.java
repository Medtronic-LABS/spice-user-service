package com.mdtlabs.coreplatform.userservice.apiinterface;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;

@FeignClient(name = "admin-service", url = "${app.admin-service}")
public interface AdminServiceApiInterface {

    @PostMapping("/healthfacility/create")
    public ResponseEntity<HealthFacility> createHealthFacility(@RequestHeader(Constants.AUTHORIZATION) String authorization, 
        @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId, @RequestBody HealthFacilityRequestDTO request);


    @PostMapping("/country/create")
    public ResponseEntity<Country> createCountry(@RequestHeader(Constants.AUTHORIZATION) String authorization, 
        @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId, @RequestBody CountryRequestDTO request);
    
}
