package com.mdtlabs.coreplatform.spiceadminservice.site.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;
import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.logger.Logger;
import com.mdtlabs.coreplatform.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ParentOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteUserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserDetailsDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.County;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.Subcounty;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.repository.DataRepository;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceadminservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceadminservice.site.repository.SiteRepository;
import com.mdtlabs.coreplatform.spiceadminservice.site.service.SiteService;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.GetParameterRequest;
import software.amazon.awssdk.services.ssm.model.GetParameterResponse;

/**
 * <p>
 * This service class contain all the business logic for user module and perform
 * all the user operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class SiteServiceImpl implements SiteService {

    @Autowired
    private DataRepository dataRepository;

    private ModelMapper modelMapper = new ModelMapper();

    @Autowired
    private SiteRepository siteRepository;

    @Autowired
    private UserApiInterface userApiInterface;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${app.isCloud}")
    String isCloud;

    @Value("${app.mapApiKey}")
    String mapApiKey;

    @Value("${app.apiKeyPath}")
    String apiKeyPath;

    @Autowired
    private SsmClient ssmClient;
    
    @Autowired
    private RedisTemplate<String, List<Organization>> redisTemplate;

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Site addSite(Site site) {
        validateSite(site);
        Site newSite = siteRepository.save(site);
        redisTemplate.delete(Constants.ORGANIZATION_REDIS_KEY);
        return newSite;
    }

    /**
     * <p>
     * Validates Site details like Email ID and Phone number.
     * </p>
     *
     * @param site site details
     */
    private void validateSite(Site site) {
        if (Objects.isNull(site)) {
            throw new BadRequestException(1003);
        }
        boolean exists = false;
        if (Objects.isNull(site.getId()) || Constants.ZERO == site.getId()) {
            exists = siteRepository.existsByNameIgnoreCaseAndIsDeletedFalse(site.getName());
        } else {
            exists = siteRepository.existsByNameIgnoreCaseAndIsDeletedFalseAndIdNot(site.getName(), site.getId());
        }

        if (exists) {
            Logger.logError(site.getName() + " already exist(s)");
            throw new DataConflictException(27006, site.getName());
        }
    }

    /**
     * {@inheritDoc}
     */
    public ResponseListDTO getSites(RequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();;
        Pageable pageable = null;
        ResponseListDTO response = new ResponseListDTO();
        if (!CommonUtil.isValidSearchData(searchTerm, Constants.SEARCH_TERM)) {
            response.setTotalCount(0L);
            return response;
        }
        if (0 < requestDto.getLimit()) {
            pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit(), Constants.UPDATED_AT,
                    Constants.BOOLEAN_FALSE);
        }
        Long countryId = null;
        Long accountId = null;
        Long operatingUnitId = null;
        Organization organization = userApiInterface.getOrganizationById(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), requestDto.getTenantId()).getBody();
        Page<Site> sites = null;
        if (!Objects.isNull(organization)) {
            countryId = Constants.COUNTRY.equals(organization.getFormName()) ? organization.getFormDataId() : null;
            accountId = Constants.ACCOUNT.equals(organization.getFormName()) ? organization.getFormDataId() : null;
            operatingUnitId = Constants.OPERATING_UNIT.equals(organization.getFormName()) ? organization.getFormDataId()
                    : null;
            sites = siteRepository.getAllSite(searchTerm, countryId, accountId, operatingUnitId, pageable);
            response.setTotalCount(sites.getTotalElements());
        }
        if (!Objects.isNull(sites) && !sites.isEmpty()) {
            response.setData(new ModelMapper().map(sites.stream().toList(), new TypeToken<List<SiteListDTO>>() {
            }.getType()));
        }
        return response;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Site updateSite(Site site) {
        validateSite(site);
        Site existingSite = siteRepository.findByIdAndIsDeletedFalse(site.getId());
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(site, existingSite);
        Organization organization = new Organization(site.getTenantId(), site.getName());
        userApiInterface.updateOrganization(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
            modelMapper.map(organization, OrganizationDTO.class));
        return siteRepository.save(existingSite);
    }

    /**
     * {@inheritDoc}
     */
    public Site activateDeactivateSite(long id, boolean isActiveStatus) {
        Site siteToUpdate = siteRepository.findByIdAndIsActive(id, isActiveStatus);
        if (Objects.isNull(siteToUpdate)) {
            throw new BadRequestException(27007);
        }
        siteToUpdate.setActive(isActiveStatus);
        return siteRepository.save(siteToUpdate);
    }

    /**
     * {@inheritDoc}
     */
    public List<Site> getSitesByTenantIds(List<Long> tenants) {
        return siteRepository.findByIsDeletedFalseAndTenantIdIn(tenants);
    }

    /**
     * {@inheritDoc}
     */
    public List<Site> getSitesByOperatingUnitId(Long operatingUnitId) {
        return siteRepository.getByOperatingunitAndIsDeletedFalse(operatingUnitId);
    }

    /**
     * {@inheritDoc}
     */
    public Site getSiteById(Long siteId) {
        return siteRepository.findByIdAndIsDeletedFalse(siteId);
    }

    /**
     * {@inheritDoc}
     */
    public List<Long> activateOrDeactivateSites(Long countryId, Long accountId, Long operatingUnitId,
            boolean isActive) {
        List<Site> sites = siteRepository.findSite(countryId, accountId, operatingUnitId, !isActive);
        List<Long> tenantIds = new ArrayList<>();
        if (!sites.isEmpty()) {
            sites.stream().forEach(site -> {
                site.setActive(isActive);
                tenantIds.add(site.getTenantId());
            });
            siteRepository.saveAll(sites);
        }
        return tenantIds;
    }

    /**
     * {@inheritDoc}
     */
    public SiteDetailsDTO getSiteDetails(CommonRequestDTO requestData) {
        if (Objects.isNull(requestData.getId()) || Objects.isNull(requestData.getTenantId())) {
            throw new DataNotAcceptableException(20004);
        }
        Site site = siteRepository.findByIdAndIsDeletedFalseAndTenantId(requestData.getId(), requestData.getTenantId());
        if (Objects.isNull(site)) {
            throw new DataNotFoundException(27007);
        }

        SiteDetailsDTO siteDetails = modelMapper.map(site, SiteDetailsDTO.class);
        return constructSiteDetailsResponse(siteDetails, site);
    }

    /**
     * To construct site details data.
     *
     * @param siteDetailsDto - object containing site details
     * @param site           - Site object
     * @return SiteDetailsDTO - object containing site details
     */
    private SiteDetailsDTO constructSiteDetailsResponse(SiteDetailsDTO siteDetailsDto, Site site) {
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        siteDetailsDto.setOperatingUnit(modelMapper.map(site.getOperatingUnit(), ParentOrganizationDTO.class));
        Account account = dataRepository.getAccountById(site.getAccountId());
        siteDetailsDto.setAccount(modelMapper.map(account, ParentOrganizationDTO.class));
        Country country = dataRepository.getCountryByIdAndIsDeleted(site.getCountryId());
        siteDetailsDto.setCountry(modelMapper.map(country, ParentOrganizationDTO.class));
        County county = dataRepository.getCountyById(site.getCountyId());
        siteDetailsDto.setCounty(modelMapper.map(county, ParentOrganizationDTO.class));
        Subcounty subCounty = dataRepository.getSubCountyById(site.getSubCountyId());
        siteDetailsDto.setSubCounty(modelMapper.map(subCounty, ParentOrganizationDTO.class));
        siteDetailsDto.setCulture(modelMapper.map(site.getCulture(), ParentOrganizationDTO.class));
        siteDetailsDto.setCity(
                Map.of(Constants.LABEL, Objects.isNull(site.getCity()) ? Constants.EMPTY : site.getCity(),
                        Constants.VALUE,
                        Map.of(Constants.LATITUDE, site.getLatitude(), Constants.LONGITUDE, site.getLongitude())));
        siteDetailsDto
                .setSiteLevel((Map.of(Constants.LABEL, site.getSiteLevel(), Constants.VALUE, site.getSiteLevel())));
        return siteDetailsDto;
    }

    /**
     * {@inheritDoc}
     */
    public User addSiteAdmin(SiteUserDTO userDto) {
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        User user = modelMapper.map(userDto, User.class);
        if (userDto.isRedRisk()) {
            Role role = new Role();
            role.setName(Constants.ROLE_RED_RISK_USER);
            user.getRoles().add(role);
        }
        return userApiInterface.addAdminUser(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                modelMapper.map(user, UserDetailsDTO.class)).getBody();
    }

    /**
     * {@inheritDoc}
     */
    public User updateSiteAdmin(SiteUserDTO userDto) {
        ResponseEntity<User> response = userApiInterface.updateSiteUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), userDto);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    public Boolean deleteSiteAdmin(CommonRequestDTO requestDto) {
        ResponseEntity<Boolean> response = userApiInterface.deleteAdminUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), requestDto);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    public Set<Site> getSiteByIds(Set<Long> ids) {
        return siteRepository.findByIdInAndIsDeletedFalse(ids);
    }

    /**
     * {@inheritDoc}
     */
    public Site getSiteByRefId(String refId) {
        return siteRepository.findByRefId(refId);
    }

    /**
     * {@inheritDoc}
     */
    public List<Map<String, Object>> getSiteCountByOperatingUnitIds(List<Long> operatingUnitIds, boolean isActive) {
        return siteRepository.getSiteCountByOperatingUnitIds(operatingUnitIds, isActive);
    }

    /**
     * {@inheritDoc}
     */
    public List<Map<String, Object>> getCountByAccountIds(List<Long> accountIds) {
        return siteRepository.getCountByAccountIds(accountIds);
    }

    /**
     * {@inheritDoc}
     */
    public List<Map<String, Object>> getSiteCountByCountryIds(List<Long> list, Boolean booleanTrue) {
        return siteRepository.getSiteCountByCountryIds(list, booleanTrue);
    }

    /**
     * {@inheritDoc}
     */
    public List<Site> getSiteByCountry(CommonRequestDTO requestDTO) {
        List<Site> sites = null;
        sites = siteRepository.getSiteByCountryAndTenant(requestDTO.getSearchTerm(), requestDTO.getTenantId(),
                requestDTO.getCountryId());
        return Objects.isNull(sites) ? new ArrayList<>() : sites;
    }

    @Override
    public List<Map<String, String>> getCitiesList(RequestDTO requestDto) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<String> entity = new HttpEntity<String>(headers);
        List<Map<String, String>> citiesList = new ArrayList<>();
        String apiKey = Boolean.parseBoolean(isCloud) ? getApiKey(apiKeyPath) : mapApiKey;
        String url = Constants.HERE_MAP_AUTOCOMPLETE_URL + apiKey + Constants.QUERY
                + requestDto.getSearchTerm() + Constants.MAX_RESULT_LIMIT;
        ResponseEntity<String> responseValue = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
        if (HttpStatus.OK.equals(responseValue.getStatusCode())) {
            JSONObject response = new JSONObject(responseValue.getBody());
            if (response.has(Constants.SUGGESTIONS)) {
                JSONArray cities = response.getJSONArray(Constants.SUGGESTIONS);
                for (int index = 0; index < cities.length(); index++) {
                    JSONObject locationObj = cities.getJSONObject(index);
                    if (locationObj.getString(Constants.MATCH_LEVEL).equals(Constants.CITY)
                            || locationObj.getString(Constants.MATCH_LEVEL).equals(Constants.STATE)) {
                        Map<String, String> city = new HashMap<String, String>();
                        city.put(Constants.LABEL, locationObj.getString(Constants.LABEL));
                        city.put(Constants.VALUE, locationObj.getString(Constants.LOCATION_ID));
                        citiesList.add(city);
                    }
                }
            }
        }
        return citiesList;
    }

    @Override
    public Map<String, Object> getCityCoordinates(RequestDTO requestDto) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<String> entity = new HttpEntity<String>(headers);
        Map<String, Object> responseMap = new HashMap<String, Object>();
        Map<String, Number> valuesMap = new HashMap<String, Number>();
        String apiKey = Boolean.parseBoolean(isCloud) ? getApiKey(apiKeyPath) : mapApiKey;
        ResponseEntity<String> responseValue = restTemplate.exchange(
                Constants.GEOCODE_URL + apiKey + Constants.LOCATION_ID_URL + requestDto.getLocationId(),
                HttpMethod.GET, entity, String.class);
        JSONObject response;
        if (HttpStatus.OK.equals(responseValue.getStatusCode())) {
            response = new JSONObject(responseValue.getBody());
            JSONArray resultList = response.getJSONObject(Constants.RESPONSE).getJSONArray(Constants.VIEW);
            if (Constants.ZERO < resultList.length()) {
                JSONObject result = resultList.getJSONObject(Constants.ZERO).getJSONArray(Constants.RESULT)
                        .getJSONObject(Constants.ZERO);
                if (result.has(Constants.LOCATION)
                        && result.getJSONObject(Constants.LOCATION).has(Constants.ADDRESS)
                        && result.getJSONObject(Constants.LOCATION).getJSONObject(Constants.ADDRESS)
                                .has(Constants.COUNTY)) {
                    responseMap.put(Constants.COUNTY.toLowerCase(),
                            result.getJSONObject(Constants.LOCATION).getJSONObject(Constants.ADDRESS)
                                    .getString(Constants.COUNTY));
                }
                JSONObject valuesObj = result.getJSONObject(Constants.LOCATION)
                        .getJSONObject(Constants.DISPLAY_POSITION);
                valuesMap.put(Constants.LATITUDE, valuesObj.getNumber(Constants.LATITUDE));
                valuesMap.put(Constants.LONGITUDE, valuesObj.getNumber(Constants.LONGITUDE));
                responseMap.put(Constants.VALUE, valuesMap);
            }
        }
        return responseMap;
    }

    public String getApiKey(String path) {
        String apiKey = "";
        try {
            GetParameterRequest parameterRequest = GetParameterRequest.builder()
                    .name(path)
                    .withDecryption(Boolean.TRUE)
                    .build();
            GetParameterResponse parameterResponse = ssmClient.getParameter(parameterRequest);
            apiKey = parameterResponse.parameter().value();
        } catch (Exception e) {
            e.printStackTrace();
            throw new BadRequestException(1006);
        }
        return apiKey;
    }

}
