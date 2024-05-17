package com.mdtlabs.coreplatform.userservice.apiinterface;

import feign.FeignException;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;

/**
 * <p>
 * This API interface used to interact with FHIR mapper
 * </p>
 *
 * @author Ragul Venkatesan created on Mar 04, 2024
 */

@FeignClient(name = "fhir-service", url = "${app.fhir-service}")
public interface FhirServiceApiInterface {

    @PostMapping("/user/create")
    UserRequestDTO createUser(@RequestHeader(Constants.AUTHORIZATION) String token,
                              @RequestHeader(Constants.CLIENT) String client,
                              @RequestBody UserRequestDTO userRequestDTO) throws FeignException;

    @PostMapping("/organization/create")
    HealthFacilityRequestDTO createOrganization(@RequestHeader(Constants.AUTHORIZATION) String token,
                                                @RequestHeader(Constants.CLIENT) String client,
                                                @RequestBody HealthFacilityRequestDTO healthFacilityRequestDTO) throws FeignException;

    @PostMapping("/user/update")
    UserRequestDTO updateUser(@RequestHeader(Constants.AUTHORIZATION) String token,
                              @RequestHeader(Constants.CLIENT) String client,
                              @RequestBody UserRequestDTO userRequestDTO) throws FeignException;

    @PostMapping("/organization/update")
    HealthFacilityRequestDTO updateOrganization(@RequestHeader(Constants.AUTHORIZATION) String token,
                                                @RequestHeader(Constants.CLIENT) String client,
                                                @RequestBody HealthFacilityRequestDTO healthFacilityRequestDTO) throws FeignException;

    @PostMapping("/user/delete")
    UserRequestDTO deleteUser(@RequestHeader(Constants.AUTHORIZATION) String token,
                              @RequestHeader(Constants.CLIENT) String client,
                              @RequestBody String userId) throws FeignException;

    @PostMapping("/organization/delete")
    HealthFacilityRequestDTO deleteOrganization(@RequestHeader(Constants.AUTHORIZATION) String token,
                                                @RequestHeader(Constants.CLIENT) String client,
                                                @RequestBody String healthFacilityId) throws FeignException;

    @PostMapping("/users/delete")
    UserRequestDTO deleteUsers(@RequestHeader(Constants.AUTHORIZATION) String token,
                                @RequestHeader(Constants.CLIENT) String client,
                                @RequestBody List<String> userIds) throws FeignException;                                            

}
