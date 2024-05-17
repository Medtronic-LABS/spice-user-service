package com.mdtlabs.coreplatform.userservice.apiinterface;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;

/**
 * <p>
 * This interface is used for admin service feign.
 * </p>
 *
 * @author Karthick M.
 */
@FeignClient(name = "admin-service", url = "${app.admin-service}")
public interface AdminServiceApiInterface {

    @PostMapping("/healthfacility/create")
    ResponseEntity<HealthFacility> createHealthFacility(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                                        @RequestHeader(Constants.CLIENT) String client,
                                                        @RequestBody HealthFacilityRequestDTO request);


    @PostMapping("/country/create")
    ResponseEntity<Country> createCountry(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                          @RequestHeader(Constants.CLIENT) String client,
                                          @RequestBody CountryRequestDTO request);

    @PutMapping("/healthfacility/update")
    ResponseEntity<HealthFacility> updateHealthFacility(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                                        @RequestHeader(Constants.CLIENT) String client,
                                                        @RequestBody HealthFacilityRequestDTO request);


    @PostMapping("/healthfacility/delete")
    ResponseEntity<String> deleteHealthFacility(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                                @RequestHeader(Constants.CLIENT) String client,
                                                @RequestBody SearchRequestDTO request);
}
