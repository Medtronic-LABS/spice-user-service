package com.mdtlabs.coreplatform.userservice.apiinterface;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.userservice.FeignConfig;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DistrictRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ChiefdomRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.AdminServiceApiResponse;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaShebikaDTO;
import com.mdtlabs.coreplatform.userservice.model.HealthFacilityWithItemsRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.KormiWithShebikasRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UpdateDisplayValuesRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.SuccessMessage;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * AdminApiInterface is a admin service feign. The methods are used to perform various actions
 * such as creating Health facility, Updating Health facility, Deleting Health facility and Creating Country.
 * </p>
 *
 * @author Karthick Murugesan created on Feb 01, 2024
 */
@FeignClient(name = "admin-service", url = "${app.admin-service}", configuration = FeignConfig.class)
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
    ResponseEntity<HealthFacility> createHealthFacility(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                                        @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
                                                        @RequestHeader(Constants.CLIENT) String client,
                                                        @RequestBody HealthFacilityWithItemsRequestDTO request);

    /**
     * <p>
     * Validate a health facility.
     * This method takes an authorization token, cookie, client, and a HealthFacilityRequestDTO as parameters and
     * validate a health facility name.
     * </p>
     *
     * @param authorization The authorization token of the user.
     * @param cookie        The authorization cookie of the user.
     * @param client        The client from which the request is made.
     * @param request       The HealthFacilityRequestDTO containing the details of the health facility to be created.
     * @return A ResponseEntity containing the validated HealthFacilityRequestDTO.
     */
    @PostMapping("/healthfacility/verify")
    ResponseEntity<HealthFacility> verifyHealthFacility(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                                          @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
                                                          @RequestHeader(Constants.CLIENT) String client,
                                                          @RequestBody HealthFacilityWithItemsRequestDTO request);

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

    /**
     * <p>
     * This method is used to create a new district with the given district details and authorization and
     * tenant id headers.
     * </p>
     *
     * @param authorization {@link String} The "Authorization" header is typically used to send a token or credentials to
     *                      authenticate the user making the request
     * @param client        {@link String} The client name used to authenticate the user based on the type of user(Mobile or Admin)
     * @param districtRequest {@link DistrictRequestDTO} The data required to create a new district is given.
     * @return {@link District} The created district is returned
     */
    @PostMapping("/district/create")
    ResponseEntity<District> createDistrict(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                        @RequestHeader(Constants.CLIENT) String client,
                                        @RequestBody DistrictRequestDTO districtRequest);

    /**
     * <p>
     * This method is used to create a new operating unit with the provided data and authorization token.
     * </p>
     *
     * @param authorization       {@link String} The "Authorization" header is typically used to send a token or credentials to
     *                            authenticate the user making the request
     * @param client              {@link String} The client name used to authenticate the user based on the type of user(Mobile or Admin)
     * @param chiefdomRequestDTO {@link ChiefdomRequestDTO}  The data required to create a new operating unit is given.
     * @return {@link Chiefdom} The created operating unit is returned
     */
    @PostMapping("/chiefdom/create")
    ResponseEntity<Chiefdom> createChiefdom(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                              @RequestHeader(Constants.CLIENT) String client,
                                              @RequestBody ChiefdomRequestDTO chiefdomRequestDTO);

    /**
     * <p>
     * Get HealthFacility by given ID
     * </p>
     *
     * @param authorization {@link String} The "Authorization" header is typically used to send a token or credentials to
     *                      authenticate the user making the request
     * @param client {@link String} The client name used to authenticate the user based on the type of user(Mobile or Admin)
     * @param id
     * @return HealthFacility of the given ID
     */
    @PostMapping("/healthfacility-by-id/{id}")
    HealthFacility getHealthFacilityById(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                         @RequestHeader(Constants.CLIENT) String client,
                                         @PathVariable("id") Long id);

    /**
     * Checks whether the given postal code is unique among health facilities.
     * When excludeTenantId is provided (e.g. when editing), that facility is excluded from the check.
     *
     * @param authorization   The authorization token.
     * @param cookie          The authorization cookie (optional).
     * @param client          The client identifier.
     * @param postalCode      The postal code to check (case-insensitive).
     * @param excludeTenantId Optional tenant ID to exclude (e.g. current facility's tenantId when updating).
     * @return true if the postal code is unique, false otherwise.
     */
    @PostMapping("/healthfacility/check-postal-code-unique")
    Boolean checkPostalCodeUnique(@RequestHeader(Constants.AUTHORIZATION) String authorization,
                                 @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
                                 @RequestHeader(Constants.CLIENT) String client,
                                 @RequestParam("postalCode") String postalCode,
                                 @RequestParam(value = "excludeTenantId", required = false) Long excludeTenantId);

    /**
     * <p>
     * Updates the display values for a specific country.
     * </p>
     *
     * @param authorization The authorization token of the user.
     * @param cookie        The authorization cookie of the user.
     * @param client        The client from which the request is made.
     * @param request       The UpdateDisplayValuesRequestDTO containing the country
     *                      ID and display values.
     * @return A ResponseEntity containing the success response.
     */
    @PutMapping("/country-customization/update-display-values")
    ResponseEntity<SuccessMessage<Country>> updateCountryDisplayValues(
            @RequestHeader(Constants.AUTHORIZATION) String authorization,
            @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
            @RequestHeader(Constants.CLIENT) String client,
            @RequestBody UpdateDisplayValuesRequestDTO request);

    /**
     * Retrieves Shasthya Shebikas (SS) assigned to one or more Shastiya Kormi (SK) users.
     * <p>
     * This method communicates with the admin-service to retrieve all SS entities
     * assigned to the specified SK user IDs. Returns a map where the key is the SK user ID
     * and the value is a list of SS DTOs assigned to that SK user.
     * </p>
     *
     * @param authorization The authorization token provided in the "Authorization" header.
     * @param tenantId      The tenant ID provided in the "TenantId" header.
     * @param shasthyaKormiIds The list of SK user IDs for which SS are to be retrieved.
     * @return Admin-service {@code ApiResponse} whose {@code data} is a map from SK user ID to SS lists.
     */
    @PostMapping("/shasthya-shebika/by-shasthya-kormi-id")
    AdminServiceApiResponse<Map<Long, List<ShasthyaShebikaDTO>>> getShasthyaShebikasByShasthyaKormiId(
            @RequestHeader(Constants.AUTHORIZATION) String authorization,
            @RequestHeader(Constants.HEADER_TENANT_ID) Long tenantId,
            @RequestBody List<Long> shasthyaKormiIds);

    /**
     * Creates or updates a Shasthya Kormi user and their Shasthya Shebikas (same flow as POST /healthfacility/user-add
     * when shasthyaShebikas is present). When {@code request.shasthyaKormi.id} is set, the user is updated and
     * shebikas are created/updated; otherwise a new Kormi user and shebikas are created.
     *
     * @param authorization The authorization token.
     * @param cookie        The authorization cookie (optional).
     * @param client        The client identifier.
     * @param request       The Kormi user and list of shebika items.
     */
    @PostMapping("/shasthya-shebika/kormi-with-shebikas")
    void createOrUpdateKormiWithShebikas(
            @RequestHeader(Constants.AUTHORIZATION) String authorization,
            @RequestHeader(value = Constants.COOKIE_HEADER, required = false) String cookie,
            @RequestHeader(Constants.CLIENT) String client,
            @RequestBody KormiWithShebikasRequestDTO request);

    /**
     * <p>
     * Removes (soft deletes) every Shasthya Shebika (SS) assigned to a Shastiya Kormi (SK) user,
     * along with their sub-village assignments. Called as part of SK user deletion so the SK's
     * SS do not keep sub-villages locked once the SK no longer exists.
     * </p>
     * <p>
     * A non-2xx response or any Feign failure here is deliberately left uncaught by callers:
     * the SK deletion must fail (and roll back) if this cascade does not succeed, rather than
     * leaving the SK deleted with orphaned SS/sub-village mappings. No retry is performed.
     * </p>
     *
     * @param authorization The authorization token of the user.
     * @param client        The client from which the request is made.
     * @param shasthyaKormiId The ID of the Shastiya Kormi user whose SS are being removed.
     */
    @PutMapping("/shasthya-shebika/remove-by-shasthya-kormi-id/{id}")
    ResponseEntity<Void> removeShasthyaShebikasByKormiId(
            @RequestHeader(Constants.AUTHORIZATION) String authorization,
            @RequestHeader(Constants.CLIENT) String client,
            @PathVariable("id") Long shasthyaKormiId);
}
