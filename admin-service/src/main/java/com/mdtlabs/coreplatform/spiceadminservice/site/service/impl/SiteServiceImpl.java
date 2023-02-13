package com.mdtlabs.coreplatform.spiceadminservice.site.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ParentOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ResponseListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteUserDTO;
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

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Site addSite(Site site) {
        validateSite(site);
        return siteRepository.save(site);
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
        if (!Objects.isNull(site.getEmail()) && !CommonUtil.validateEmail(site.getEmail())) {
            throw new BadRequestException(00001);
        }
        if (!CommonUtil.validatePhoneNumber(site.getPhoneNumber())) {
            throw new BadRequestException(00002);
        }
    }

    /**
     * {@inheritDoc}
     */
    public ResponseListDTO getSites(RequestDTO requestDto) {
        String searchTerm = null;
        Pageable pageable = null;
        if (0 < requestDto.getLimit()) {
            pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit(), Constants.UPDATED_AT,
                    Constants.BOOLEAN_FALSE); 
        }
        if (!Objects.isNull(requestDto.getSearchTerm())) {
            searchTerm = requestDto.getSearchTerm().replaceAll(Constants.SEARCH_TERM, "");
        }
        Long countryId = null;
        Long accountId = null;
        Long operatingUnitId = null;
        Organization organization = userApiInterface.getOrganizationById(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), requestDto.getTenantId()).getBody();
        Page<Site> sites = null;
        ResponseListDTO response = new ResponseListDTO();
        if (!Objects.isNull(organization)) {
            countryId = organization.getFormName().equals(Constants.COUNTRY) ? organization.getFormDataId() : null;
            accountId = Objects.isNull(countryId) ? organization.getFormDataId() : null;
            operatingUnitId = Objects.isNull(accountId) ? organization.getFormDataId() : null;
            sites = siteRepository.getAllSite(searchTerm, countryId, accountId, operatingUnitId, pageable);
            response.setTotalCount(sites.getTotalElements());
        }
        if (!Objects.isNull(sites) && !sites.isEmpty()) {
            response.setData(modelMapper.map(sites.stream().toList(), new TypeToken<List<SiteListDTO>>() {
            }.getType()));
        }
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public Site updateSite(Site site) {
        validateSite(site);
        Site existingSite = siteRepository.findByIdAndIsDeletedFalse(site.getId());
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(site, existingSite);
        Organization organization = new Organization(site.getTenantId(), site.getName());
        userApiInterface.updateOrganization(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
            organization);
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
    public Integer getCount(Long countryId, Long accountId, Long operatingUnitId, boolean isActive) {
        return siteRepository.getCount(countryId, accountId, operatingUnitId, isActive);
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
            Map.of(Constants.LABEL, Objects.isNull(site.getCity()) ? Constants.EMPTY : site.getCity(), Constants.VALUE,
            Map.of(Constants.LATITUDE, site.getLatitude(), Constants.LONGITUDE, site.getLongitude())));
        siteDetailsDto
            .setSiteLevel((Map.of(Constants.LABEL, site.getSiteLevel(), Constants.VALUE, site.getSiteLevel())));
        return siteDetailsDto;
    }

    /**
     * {@inheritDoc}
     */
    public User addSiteAdmin(SiteUserDTO userDto) {
        User user = modelMapper.map(userDto, User.class);
        if (userDto.isRedRisk()) {
            Role role = new Role();
            role.setName(Constants.ROLE_RED_RISK_USER);
            user.getRoles().add(role);
        }
        return userApiInterface.addAdminUser(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), user)
                .getBody();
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
    public Map<Long, Integer> getCountByCountryIds(List<Long> countryIds) {
        return siteRepository.getCountByCountryIds(countryIds);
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
    public Map<Long, Integer> getCountByOperatingUnitIds(List<Long> operatingUnitIds) {
        return siteRepository.getCountByOperatingUnitIds(operatingUnitIds);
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
    public List<Map<String, Object>> getSiteCounts(Long countryId, List<Long> accountIds, boolean isActive) {
        return siteRepository.getSiteCounts(countryId, accountIds, isActive);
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
    public List<Map<String, Object>> getSiteCountByCountryIds(List<Long> list, Boolean booleanTrue) {
        return siteRepository.getSiteCountByCountryIds(list, booleanTrue);
    }

    /**
     * {@inheritDoc}
     */
    public List<Site> getSiteByCountry(CommonRequestDTO requestDTO){
    	return siteRepository.getSiteByCountryAndTenant(requestDTO.getSearchTerm(), requestDTO.getTenantId(), requestDTO.getCountryId());
    }
    
}
