package com.mdtlabs.coreplatform.spiceadminservice.data.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.County;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Subcounty;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceadminservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceadminservice.account.service.AccountService;
import com.mdtlabs.coreplatform.spiceadminservice.data.repository.CountryRepository;
import com.mdtlabs.coreplatform.spiceadminservice.data.repository.CountyRepository;
import com.mdtlabs.coreplatform.spiceadminservice.data.repository.SubCountyRepository;
import com.mdtlabs.coreplatform.spiceadminservice.data.service.DataService;
import com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service.OperatingUnitService;
import com.mdtlabs.coreplatform.spiceadminservice.regioncustomization.service.RegionCustomizationService;
import com.mdtlabs.coreplatform.spiceadminservice.site.service.SiteService;

/**
 * This class is responsible for performing operations on Country, county and
 * sub-county entities.
 *
 * @author Niraimathi S
 */
@Service
public class DataServiceImpl implements DataService {

    @Autowired
    private CountyRepository countyRepository;

    @Autowired
    private CountryRepository countryRepository;

    @Autowired
    private SubCountyRepository subCountyRepository;

    @Autowired
    private RegionCustomizationService regionCustomizationService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private OperatingUnitService operatingUnitService;

    @Autowired
    private SiteService siteService;

    @Autowired
    private UserApiInterface userApiInterface;

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Country createCountry(Country country) {
        if (Objects.isNull(country)) {
            throw new BadRequestException(12006);
        }
        List<Country> existingCountryByCodeOrName = countryRepository
                .findByCountryCodeOrNameIgnoreCase(country.getCountryCode(), country.getName().strip());
        if (!existingCountryByCodeOrName.isEmpty()) {
            throw new DataConflictException(19001);
        }
        country.setName(country.getName().strip());
        return countryRepository.save(country);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Country updateCountry(Country country) {
        if (Objects.isNull(country)) {
            throw new BadRequestException(12006);
        } else {
            Country countryById = countryRepository.findByIdAndIsDeleted(country.getId(), false);
            if (Objects.isNull(countryById)) {
                throw new DataNotFoundException(19004);
            }
            List<Country> existingCountryByCodeOrName = countryRepository
                    .findByCountryCodeOrNameIgnoreCase(country.getCountryCode(), country.getName().strip());
            Map<String, Long> nameMap = new HashMap<>();
            Map<String, Long> codeMap = new HashMap<>();
            for (Country element : existingCountryByCodeOrName) {
                nameMap.put(element.getName(), element.getId());
                codeMap.put(element.getCountryCode(), element.getId());
            }
            if (nameMap.keySet().contains(country.getName()) && nameMap.get(country.getName()) != country.getId()) {
                throw new DataConflictException(19001);
            }
            if (codeMap.keySet().contains(country.getCountryCode())
                    && codeMap.get(country.getCountryCode()) != country.getId()) {
                throw new DataConflictException(19007);
            }
            Organization organization = new Organization();
            organization.setId(country.getTenantId());
            organization.setName(country.getName());
            userApiInterface.updateOrganization(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                    organization);
            return countryRepository.save(country);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Country> getAllCountries(RequestDTO requestObject) {
        Pageable pageable = Pagination.setPagination(requestObject.getSkip(), requestObject.getLimit(),
                FieldConstants.NAME, Constants.BOOLEAN_TRUE);
        Page<Country> countries;
        if (!Objects.isNull(requestObject.getSearchTerm()) && 0 < requestObject.getSearchTerm().length()) {
            String formattedSearchTerm = requestObject.getSearchTerm().replaceAll("[^a-zA-Z0-9]*", "");
            countries = countryRepository.searchCountries(formattedSearchTerm, pageable);
            return countries.stream().collect(Collectors.toList());
        }
        countries = countryRepository.getAllCountries(pageable);
        return countries.stream().collect(Collectors.toList());

    }

    /**
     * {@inheritDoc}
     */
    @Override
    public County addCounty(County county) {
        if (Objects.isNull(county)) {
            throw new BadRequestException(12006);
        }
        County existingCounty = countyRepository.findByCountryIdAndName(county.getCountryId(), county.getName());
        if (!Objects.isNull(existingCounty)) {
            throw new DataConflictException(19002);
        }
        return countyRepository.save(county);
    }

    /**
     * {@inheritDoc}}
     */
    @Override
    public County getCountyById(long id) {
        County county = countyRepository.findByIdAndIsDeleted(id, false);
        if (Objects.isNull(county)) {
            throw new DataNotFoundException(19005);
        }
        return county;
    }

    /**
     * {@inheritDoc}}
     */
    @Override
    public List<County> getAllCountyByCountryId(long id) {
        return countyRepository.findByCountryId(id);
    }

    /**
     * {@inheritDoc}}
     */
    @Override
    public CountryOrganizationDTO getCountryById(long countryId) {
        Country country = countryRepository.findByIdAndIsDeleted(countryId, false);
        if (Objects.isNull(country)) {
            throw new DataNotFoundException(19004);
        }
        CountryOrganizationDTO countryOrganizationDto = new CountryOrganizationDTO();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        countryOrganizationDto = modelMapper.map(country, CountryOrganizationDTO.class);
        List<User> users = userApiInterface.getUsersByTenantIds(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), List.of(country.getTenantId()));
        if (!Objects.isNull(users)) {
            countryOrganizationDto.setUsers(modelMapper.map(users, new TypeToken<List<UserOrganizationDTO>>() {
            }.getType()));
        }
        return countryOrganizationDto;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public County updateCounty(County county) {
        getCountyById(county.getId());
        County countyDetails = countyRepository.findByCountryIdAndName(county.getCountryId(), county.getName());
        if (!Objects.isNull(countyDetails) && county.getId() != countyDetails.getId()) {
            throw new DataConflictException(19002);
        }
        return countyRepository.save(county);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Subcounty createSubCounty(Subcounty subCounty) {
        if (Objects.isNull(subCounty)) {
            throw new BadRequestException(12006);
        } else {
            Subcounty existingSubCounty = subCountyRepository.findByName(subCounty.getName());
            if (!Objects.isNull(existingSubCounty)) {
                throw new DataConflictException(19003);
            }
            Subcounty subCountyResponse = subCountyRepository.save(subCounty);
            return subCountyResponse;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Subcounty updateSubCounty(Subcounty subCounty) {
        getSubCountyById(subCounty.getId());
        Subcounty subCountyDetails = subCountyRepository.findByCountryIdAndCountyIdAndName(subCounty.getCountryId(),
                subCounty.getCountyId(), subCounty.getName());
        if (!Objects.isNull(subCountyDetails) && subCountyDetails.getId() != subCounty.getId()) {
            throw new DataConflictException(19003);
        }
        return subCountyRepository.save(subCounty);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Subcounty getSubCountyById(long id) {
        Subcounty subCounty = subCountyRepository.findByIdAndIsDeleted(id, false);
        if (Objects.isNull(subCounty)) {
            throw new DataNotFoundException(19006);
        }
        return subCounty;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Subcounty> getAllSubCounty(long countryId, long countyId) {
        return subCountyRepository.getAllSubCounty(countryId, countyId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Subcounty> getAllSubCountyByCountryId(Long countryId) {
        return subCountyRepository.findByCountryId(countryId);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getCountryList(RequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();
        int totalCount = 0;
        if (0 == requestDto.getSkip()) {
            totalCount = countryRepository.countByIsDeletedFalse();
        }
        Pageable pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit(), Constants.CREATED_AT,
                Constants.BOOLEAN_FALSE);
        if (!Objects.isNull(searchTerm) && 0 > searchTerm.length()) {
            searchTerm = searchTerm.replaceAll("[^a-zA-Z0-9]*", "");
        }
        List<Country> countries = countryRepository.searchCountries(searchTerm, pageable).stream()
                .collect(Collectors.toList());
        List<CountryListDTO> countryListDtos = new ArrayList<>();
        if (0 == requestDto.getSkip()) {
            totalCount = countryRepository.getCountryCountByName(searchTerm);
        }

        if (!countries.isEmpty()) {
            for (Country country : countries) {
                CountryListDTO countryListDto = new CountryListDTO();
                countryListDto.setId(country.getId());
                countryListDto.setName(country.getName());
                countryListDto.setTenantId(country.getTenantId());
                countryListDto.setAccountsCount(accountService.getCountByCountryId(country.getId()));
                countryListDto.setOUCount(operatingUnitService.getCount(country.getId(), null, Constants.BOOLEAN_TRUE));
                countryListDto.setSiteCount(siteService.getCount(country.getId(), null, null, Constants.BOOLEAN_TRUE));
                countryListDtos.add(countryListDto);
            }
        }
        Map<String, Object> response = Map.of(Constants.COUNT, totalCount, Constants.DATA, countryListDtos);
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public Country findCountryById(Long countryId) {
        Country country = countryRepository.findByIdAndIsDeleted(countryId, false);
        if (Objects.isNull(country)) {
            throw new DataNotFoundException(19004);
        }
        return country;
    }

    /**
     * {@inheritDoc}
     */
    public User addRegionAdmin(User user) {
        Role role = new Role();
        role.setName(Constants.ROLE_REGION_ADMIN);
        user.setRoles(Set.of(role));
        ResponseEntity<User> response = userApiInterface.addAdminUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), user);
        if (!Objects.isNull(response.getBody())) {
            user = response.getBody();
        }
        return user;
    }

    /**
     * {@inheritDoc}
     */
    public User updateRegionAdmin(User user) {
        ResponseEntity<User> response = userApiInterface.updateAdminUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), user);
        if (!Objects.isNull(response.getBody())) {
            user = response.getBody();
        }
        return user;

    }

    /**
     * {@inheritDoc}
     */
    public Boolean deleteRegionAdmin(CommonRequestDTO requestDto) {
        ResponseEntity<Boolean> response = userApiInterface.deleteAdminUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), requestDto);
        Boolean isUserDeleted = true;
        if (!Objects.isNull(response.getBody())) {
            isUserDeleted = response.getBody();
        }
        return isUserDeleted;
    }

    /**
     * {@inheritDoc}
     */
    public List<Country> getAllCountries(Boolean isActive) {
        List<Country> countries = new ArrayList<>();
        countries = countryRepository.findByIsActive(isActive);
        return countries;
    }

    /**
     * {@inheritDoc}
     */
    public Country getCountryByTenantId(Long tenantId) {
        return countryRepository.findByTenantIdAndIsDeletedFalse(tenantId);
    }

    /**
     * {@inheritDoc}
     */
    public boolean activateOrDeactiveRegion(Long tenantId, Boolean isActive) {
        Country country = countryRepository.findByTenantIdAndIsDeletedFalseAndIsActive(tenantId, !isActive);
        if (Objects.isNull(country)) {
            throw new DataNotFoundException(19010);
        }
        country.setActive(isActive);
        countryRepository.save(country);
        List<Long> tenantIds = new ArrayList<>();
        tenantIds.addAll(accountService.activateOrDeactivateAccounts(List.of(country.getId()), isActive));
        tenantIds.addAll(operatingUnitService.activateOrDeactivateOperatingUnits(country.getId(), null, isActive));
        tenantIds.addAll(siteService.activateOrDeactivateSites(country.getId(), null, null, isActive));

        tenantIds.add(tenantId);
        userApiInterface.activateOrDeactivateOrg(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                tenantIds, isActive);

        userApiInterface.activateOrDeactivateUser(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                tenantIds, isActive);
        return true;
    }

    /**
     * {@inheritDoc}
     */
    public List<Subcounty> getAllSubCountyByCountyId(long countyId) {
        return subCountyRepository.findByCountyIdAndIsDeletedFalse(countyId);
    }

}
