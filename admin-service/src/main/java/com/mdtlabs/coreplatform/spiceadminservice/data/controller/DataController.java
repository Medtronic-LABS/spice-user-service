package com.mdtlabs.coreplatform.spiceadminservice.data.controller;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.annotations.UserTenantValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountyDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SubCountyDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserDetailsDTO;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.County;
import com.mdtlabs.coreplatform.common.model.entity.Subcounty;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.spiceadminservice.data.service.DataService;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessCode;
import com.mdtlabs.coreplatform.spiceadminservice.message.SuccessResponse;

/**
 * <p>
 * This controller class helps to perform actions on Country, Count and
 * Sub County Entities.
 * </p>
 *
 * @author Niraimathi S created on feb 09, 2023
 */
@RestController
@RequestMapping("/data")
@Validated
public class DataController {

    @Autowired
    private DataService dataService;

    private ModelMapper modelMapper = new ModelMapper();

    private static final List<String> noDataList = Arrays.asList(Constants.NO_DATA_FOUND);

    /**
     * <p>
     * Gets all countries by request dto.
     * </p>
     *
     * @param requestDto - request dto
     * @return List - list of country dto
     */
    @GetMapping("/country-list")
    public SuccessResponse<List<CountryDTO>> getAllCountries(@RequestBody RequestDTO requestDto) {
        Logger.logInfo("Getting All Country Details");
        List<Country> countries = dataService.getAllCountries(requestDto);
        if (!countries.isEmpty()) {
            List<CountryDTO> countryDtos = modelMapper.map(countries, new TypeToken<List<CountryDTO>>() {
            }.getType());
            return new SuccessResponse(SuccessCode.GET_COUNTRIES, countryDtos, countryDtos.size(),
                    HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_COUNTRIES, noDataList, Constants.ZERO, HttpStatus.OK);
    }

    /**
     * <p>
     * This method adds a new county.
     * </p>
     *
     * @param county - entity
     * @return County entity.
     */
    @PostMapping("/county/create")
    public SuccessResponse<County> addCounty(@Valid @RequestBody CountyDTO countyDto) {
        Logger.logInfo("Adding a new country ");
        dataService.addCounty(modelMapper.map(countyDto, County.class));
        return new SuccessResponse<>(SuccessCode.COUNTY_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * This method gets a county from the database using id.
     * </p>
     *
     * @param id - county id
     * @return County - entity
     */
    @GetMapping("/county/get/{id}")
    public SuccessResponse<County> getCountyById(@PathVariable(value = Constants.ID) long id) {
        Logger.logInfo("Get a county by ID");
        return new SuccessResponse<>(SuccessCode.GET_COUNTY, dataService.getCountyById(id), HttpStatus.OK);
    }

    /**
     * <p>
     * Used to retrieve all counties under a country based on country id.
     * </p>
     *
     * @param id - county id
     * @return List of County entities.
     */
    @GetMapping("/county-list/{id}")
    public List<County> getAllCountyByCountryId(@PathVariable(value = Constants.ID) long id) {
        Logger.logInfo("Getting all County based on Country");
        return dataService.getAllCountyByCountryId(id);
    }

    /**
     * <p>
     * This method is used to add a new Country.
     * </p>
     *
     * @param country - country dto
     * @return Country Entity.
     */
    @PostMapping("/country/create")
    public Country createCountry(@Valid @RequestBody CountryDTO countryDto) {
        return dataService.createCountry(modelMapper.map(countryDto, Country.class));
    }

    /**
     * <p>
     * Used to update a country detail like name, etc.
     * </p>
     *
     * @param country - country entity
     * @return country - Entity
     */
    @UserTenantValidation
    @PutMapping("/country/update")
    public SuccessResponse<Country> updateCountry(@Valid @RequestBody CountryDTO countryDto) {
        Logger.logInfo("Updates a Country");
        dataService.updateCountry(modelMapper.map(countryDto, Country.class));
        return new SuccessResponse<>(SuccessCode.COUNTRY_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to add a new sub county.
     * </p>
     *
     * @param subCounty - sub county entity
     * @return subcounty - Entity.
     */
    @PostMapping("/subcounty")
    public SuccessResponse<SubCountyDTO> createSubCounty(@Valid @RequestBody SubCountyDTO subCountyDto) {
        Logger.logInfo("Creates a SubCounty based on Request");
        dataService.createSubCounty(modelMapper.map(subCountyDto, Subcounty.class));
        return new SuccessResponse<>(SuccessCode.SUBCOUNTY_SAVE, HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to retrieve single country details using country Id.
     * </p>
     *
     * @param countryId - country id
     * @return Country Entity
     */
    @UserTenantValidation
    @PostMapping("/country/details")
    public SuccessResponse<CountryOrganizationDTO> getCountryById(@RequestBody CommonRequestDTO request) {
        Logger.logInfo("Getting a Country details by on ID");
        return new SuccessResponse<>(SuccessCode.GET_COUNTRY,
                dataService.getCountryById(request.getId()), HttpStatus.OK);
    }

    /**
     * <p>
     * Used to update a sub County detail like name, etc.
     * </p>
     *
     * @return subCounty Entity
     */
    @PutMapping("/subcounty")
    public SuccessResponse<Subcounty> updateSubCountry(@Valid @RequestBody SubCountyDTO subCountyDto) {
        Logger.logInfo("Updates a SUbCounty");
        dataService.updateSubCounty(modelMapper.map(subCountyDto, Subcounty.class));
        return new SuccessResponse<>(SuccessCode.SUBCOUNTY_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * This method is used to retrieve single countries details using country Id.
     * </p>
     *
     * @param subCountyId - sub county id
     * @return Country Entity
     */
    @GetMapping("/subcounty/{id}")
    public SuccessResponse<Subcounty> getSubCountyById(@PathVariable(value = Constants.ID) long subCountyId) {
        Logger.logInfo("Getting a list of County based on Country");
        return new SuccessResponse<>(SuccessCode.GET_SUBCOUNTY, dataService.getSubCountyById(subCountyId),
                HttpStatus.OK);
    }

    /**
     * <p>
     * Gets all sub counties based on country and county id.
     * </p>
     *
     * @param countryId - country id
     * @param countyId  - county id
     * @return List of SubCounty entities.
     */
    @GetMapping("/subcounty-list/{countryid}/{countyid}")
    public SuccessResponse<List<Subcounty>> getAllSubCounty(@PathVariable(value = "countryid") long countryId,
            @PathVariable(value = "countyid") long countyId) {
        Logger.logInfo("Getting a SubCountry based on CountryId and countyId");
        List<Subcounty> subCounties = dataService.getAllSubCounty(countryId, countyId);
        if (subCounties.isEmpty()) {
            return new SuccessResponse(SuccessCode.GET_SUBCOUNTIES, noDataList, Constants.ZERO, HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_SUBCOUNTIES, subCounties, subCounties.size(),
                HttpStatus.OK);
    }

    /**
     * <p>
     * Gets country list with child organization counts.
     * </p>
     *
     * @param requestDto request data
     * @return List of countryListDTO
     */
    @PostMapping("/country/list")
    public SuccessResponse<List<CountryListDTO>> getCountryList(@RequestBody RequestDTO requestDto) {
        Map<String, Object> response = dataService.getCountryList(requestDto);
        Integer totalCount = (Objects.isNull(response.get(Constants.COUNT))) ? Constants.ZERO
            : Integer.parseInt(response.get(Constants.COUNT).toString());
        if (Constants.ZERO == totalCount) {
            return new SuccessResponse(SuccessCode.GET_COUNTRY, (List<CountryListDTO>)response.get(Constants.DATA),
                    HttpStatus.OK);
        }
        return new SuccessResponse(SuccessCode.GET_COUNTRY, (List<CountryListDTO>)response.get(Constants.DATA),
                totalCount, HttpStatus.OK);
    }

    /**
     * <p>
     * To get add sub county list based on country id.
     * </p>
     *
     * @param countryId country Id
     * @return List of Subcounty
     */
    @GetMapping("/subcounty-list/{id}")
    public List<Subcounty> getAllSubCountyByCountryId(@PathVariable(value = Constants.ID) long countryId) {
        return dataService.getAllSubCountyByCountryId(countryId);
    }

    /**
     * <p>
     * Gets country by Id without users.
     * </p>
     *
     * @param countryId country Id
     * @return Country entity
     */
    @GetMapping("/get-country/{id}")
    public Country getCountry(@PathVariable(value = Constants.ID) long countryId) {
        return dataService.findCountryById(countryId);
    }

    /**
     * <p>
     * Adds an region admin user.
     * </p>
     *
     * @param user - user details
     * @return User - user entity.
     */
    @UserTenantValidation
    @PostMapping("/country/user-add")
    public SuccessResponse<User> addRegionAdmin(@RequestBody @Valid UserDetailsDTO userDto) {
        dataService.addRegionAdmin(modelMapper.map(userDto, User.class));
        return new SuccessResponse<>(SuccessCode.REGION_ADMIN_SAVE, HttpStatus.CREATED);
    }

    /**
     * <p>
     * Updates an region admin user.
     * </p>
     *
     * @param user - updated user details
     * @return User - User entity
     */
    @UserTenantValidation
    @PutMapping("/country/user-update")
    public SuccessResponse<User> updateRegionAdmin(@RequestBody @Valid UserDetailsDTO userDto) {
        dataService.updateRegionAdmin(modelMapper.map(userDto, User.class));
        return new SuccessResponse<>(SuccessCode.REGION_ADMIN_UPDATE, HttpStatus.OK);
    }

    /**
     * <p>
     * To remove an region admin user.
     * </p>
     *
     * @param requestDto - request data containing user Id and tenantId.
     * @return User - user entity
     */
    @UserTenantValidation
    @DeleteMapping("/country/user-remove")
    public SuccessResponse<User> removeRegionAdmin(@RequestBody CommonRequestDTO requestDto) {
        dataService.deleteRegionAdmin(requestDto);
        return new SuccessResponse<>(SuccessCode.REGION_ADMIN_DELETE, HttpStatus.OK);

    }

    /**
     * <p>
     * Gets list of country which are active.
     * </p>
     *
     * @param isActive - true or false
     * @return List - list of country
     */
    @UserTenantValidation
    @GetMapping("/countries")
    public SuccessResponse<List<Country>> getCountries(@RequestParam Boolean isActive) {
        Logger.logInfo("Getting All Country Details");
        List<Country> countries = dataService.getAllCountries(isActive);
        return new SuccessResponse(SuccessCode.GET_COUNTRIES, countries, Constants.ZERO, HttpStatus.OK);
    }

    /**
	 * <p>
	 * To deactivate an region by its tenantId.
	 * </p>
	 *
	 * @param id  tenantId
	 * @return Boolean  Activation confirmation
	 */
    @GetMapping("/country/deactivate/{id}")
    public SuccessResponse<String> deactivateRegion(@PathVariable Long id) {
        dataService.activateOrDeactiveRegion(id, Constants.BOOLEAN_FALSE);
        return new SuccessResponse<>(SuccessCode.DEACTIVATE_COUNTRY, HttpStatus.OK);
    }
	
	/**
	 * <p>
	 * Get all sub counties based on county Id.
	 * </p>
	 *
	 * @param countyId  countyId
	 * @return List - List of sub county entities.
	 */
	@GetMapping("/subcounty-by-county-id/{id}")
    public SuccessResponse<List<Subcounty>> getAllSubCountyByCountyId(@PathVariable(FieldConstants.ID) long countyId) {
		List<Subcounty> subCounties =  dataService.getAllSubCountyByCountyId(countyId);
        if (Objects.isNull(subCounties)) {
            subCounties = new ArrayList<>();
        }
        return new SuccessResponse(SuccessCode.GET_COUNTRY, subCounties,
                subCounties.size(), HttpStatus.OK);
    }
}
