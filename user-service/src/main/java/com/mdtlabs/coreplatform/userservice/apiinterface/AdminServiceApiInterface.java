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
 * AdminApiInterface is a admin service feign. The methods are used to perform various actions
 * such as creating Health facility, Updating Health facility, Deleting Health facility and Creating Country.
 * </p>
 *
 * @author Karthick Murugesan created on Feb 01, 2024
 */
@FeignClient(name = "admin-service", url = "${app.admin-service}")
public interface AdminServiceApiInterface {

    /**
     * <p>
     * Creates a health facility.
     * This method takes an authorization token, cookie, client, and a HealthFacilityRequestDTO as parameters and
     * creates a health facility.
     * </p>
     *
     * @param authorization The authorization token of the user.
     * @param cookie        The authorization cookie of the user.
     * @param client        The client from which the request is made.
     * @param request       The HealthFacilityRequestDTO containing the details of the health facility to be created.
     * @return A ResponseEntity containing the created HealthFacilityRequestDTO.
     */
    @PostMapping("/healthfacility/create")
    ResponseEntity<HealthFacilityRequestDTO> createHealthFacility(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                                        @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
                                                        @RequestHeader(Constants.CLIENT) String client,
                                                        @RequestBody HealthFacilityRequestDTO request);

    /**
     * <p>
     * Creates a Country.
     * This method takes an authorization token, cookie, client, and a CountryRequestDTO as parameters and creates a country.
     * </p>
     *
     * @param authorization The authorization token of the user.
     * @param cookie        The authorization cookie of the user.
     * @param client        The client from which the request is made.
     * @param request       The CountryRequestDTO containing the details of the country to be created.
     * @return A ResponseEntity containing the created Country.
     */
    @PostMapping("/country/create")
    ResponseEntity<Country> createCountry(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                          @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
                                          @RequestHeader(Constants.CLIENT) String client,
                                          @RequestBody CountryRequestDTO request);

    /**
     * <p>
     * Updates a HealthFacility.
     * This method takes an authorization token, cookie, client, and a HealthFacilityRequestDTO as parameters and
     * updates a health facility.
     * </p>
     *
     * @param authorization The authorization token of the user.
     * @param cookie        The authorization cookie of the user.
     * @param client        The client from which the request is made.
     * @param request       The HealthFacilityRequestDTO containing the updated details of the health facility.
     * @return A ResponseEntity containing the updated HealthFacility.
     */
    @PutMapping("/healthfacility/update")
    ResponseEntity<HealthFacility> updateHealthFacility(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                                        @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
                                                        @RequestHeader(Constants.CLIENT) String client,
                                                        @RequestBody HealthFacilityRequestDTO request);

    /**
     * <p>
     * Deletes a HealthFacility.
     * This method takes an authorization token, cookie, client, and a SearchRequestDTO as parameters and deletes a health
     * facility.
     * </p>
     *
     * @param authorization The authorization token of the user.
     * @param cookie        The authorization cookie of the user.
     * @param client        The client from which the request is made.
     * @param request       The SearchRequestDTO containing the details of the health facility to be deleted.
     * @return A ResponseEntity containing a message about the operation result.
     */
    @PostMapping("/healthfacility/delete")
    ResponseEntity<String> deleteHealthFacility(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                                @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
                                                @RequestHeader(Constants.CLIENT) String client,
                                                @RequestBody SearchRequestDTO request);
}
