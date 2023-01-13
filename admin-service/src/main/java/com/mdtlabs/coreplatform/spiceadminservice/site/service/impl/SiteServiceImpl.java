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
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ParentOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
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
    private SiteRepository siteRepository;

    @Autowired
    private UserApiInterface userApiInterface;

    @Autowired
    private DataRepository dataRepository;

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Site addSite(Site site) {

        if (Objects.isNull(site)) {
            throw new SpiceValidation(12006);
        }

        if (!Objects.isNull(site.getEmail()) && !CommonUtil.validateEmail(site.getEmail())) {
            throw new SpiceValidation(00001);
        }

        if (!Objects.isNull(site.getPhoneNumber()) && !CommonUtil.validatePhoneNumber(site.getPhoneNumber())) {
            throw new SpiceValidation(00002);
        }

        return siteRepository.save(site);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getSites(RequestDTO requestDto) {
        String searchTerm = null;
        Pageable pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit(), Constants.UPDATED_AT,
                Constants.BOOLEAN_FALSE);
        if (!Objects.isNull(requestDto.getSearchTerm())) {
            searchTerm = requestDto.getSearchTerm().replaceAll(Constants.SEARCH_TERM, "");
        }
        List<Site> sites = new ArrayList<>();
        Long countryId = null;
        Long accountId = null;
        Long opreatingUnitId = null;
        Organization organizationResponse = userApiInterface.getOrganizationById(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), requestDto.getTenantId()).getBody();
        if (!Objects.isNull(organizationResponse)) {
            if (Constants.COUNTRY.equals(organizationResponse.getFormName())) {
                countryId = organizationResponse.getFormDataId();
                organizationResponse.getFormDataId();
            } else if (Constants.ACCOUNT.equals(organizationResponse.getFormName())) {
                accountId = organizationResponse.getFormDataId();
                organizationResponse.getFormDataId();
            } else if (Constants.OPERATING_UNIT.equals(organizationResponse.getFormName())) {
                opreatingUnitId = organizationResponse.getFormDataId();
                organizationResponse.getFormDataId();
            }
            sites = siteRepository.getAllSite(searchTerm, countryId, accountId, opreatingUnitId, pageable);
        }
        int count = siteRepository.getAllSiteCount(searchTerm, countryId, accountId, opreatingUnitId);
        List<SiteListDTO> siteListDTOs = new ArrayList<>();
        if (!Objects.isNull(sites)) {
            siteListDTOs = modelMapper.map(sites, new TypeToken<List<SiteListDTO>>() {
            }.getType());
        }
        Map<String, Object> response = Map.of(Constants.COUNT, count, Constants.DATA, siteListDTOs);
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public Site updateSite(Site site) {
        if (Objects.isNull(site)) {
            throw new SpiceValidation(12006);
        }
        if (!Objects.isNull(site.getEmail()) && !CommonUtil.validateEmail(site.getEmail())) {
            throw new SpiceValidation(00001);
        }
        if (!Objects.isNull(site.getPhoneNumber()) && !CommonUtil.validatePhoneNumber(site.getPhoneNumber())) {
            throw new SpiceValidation(00002);
        }
        Site existingSite = siteRepository.findByIdAndIsDeletedFalse(site.getId());
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(site, existingSite);
        Organization organization = new Organization();
        organization.setId(site.getTenantId());
        organization.setName(site.getName());
        userApiInterface.updateOrganization(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
            organization);
        return siteRepository.save(existingSite);
    }

    /**
     * {@inheritDoc}
     */
    public Site activateDeactivateSite(long id, boolean isActiveStatus) {

        Site siteToUpdate = siteRepository.findById(id).get();
        if (Objects.isNull(siteToUpdate)) {
            throw new SpiceValidation(27007);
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
		return siteRepository.getCount(countryId, accountId, operatingUnitId,isActive);
	}
	
	/**
	 * {@inheritDoc}
	 */
    public List<Long> activateDeactivateSites(Long countryId, Long accountId, Long operatingUnitId, boolean isActive) {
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
            throw new DataNotAcceptableException(12012);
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
     * @param siteDetailsDTO - object containing site details
     * @param site           - Site object
     * @return SiteDetailsDTO - object containing site details
     */
    private SiteDetailsDTO constructSiteDetailsResponse(SiteDetailsDTO siteDetailsDTO, Site site) {
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        siteDetailsDTO.setOperatingUnit(modelMapper.map(site.getOperatingUnit(), ParentOrganizationDTO.class));
        Account account = dataRepository.getAccountById(site.getAccountId());
        siteDetailsDTO.setAccount(modelMapper.map(account, ParentOrganizationDTO.class));
        Country country = dataRepository.getCountryByIdAndIsDeleted(site.getCountryId());
        siteDetailsDTO.setCountry(modelMapper.map(country, ParentOrganizationDTO.class));
        County county = dataRepository.getCountyById(site.getCountyId());
        siteDetailsDTO.setCounty(modelMapper.map(county, ParentOrganizationDTO.class));
        Subcounty subCounty = dataRepository.getSubCountyById(site.getSubCountyId());
        siteDetailsDTO.setSubCounty(modelMapper.map(subCounty, ParentOrganizationDTO.class));
        siteDetailsDTO.setCulture(modelMapper.map(site.getCulture(), ParentOrganizationDTO.class));
        siteDetailsDTO.setCity(Map.of(Constants.LABEL, site.getCity(), Constants.VALUE,
            Map.of(Constants.LATITUDE, site.getLatitude(), Constants.LONGITUDE, site.getLongitude())));
        siteDetailsDTO
            .setSiteLevel((Map.of(Constants.LABEL, site.getSiteLevel(), Constants.VALUE, site.getSiteLevel())));
        return siteDetailsDTO;
    }

    /**
     * {@inheritDoc}
     */
    public User addSiteAdmin(SiteUserDTO userDto) {
        User user = new User();
        if (!Objects.isNull(userDto)) {
            user = modelMapper.map(userDto, User.class);
        }
        if (userDto.isRedRisk()) {
            Role role = new Role();
            role.setName(Constants.ROLE_RED_RISK_USER);
            user.getRoles().add(role);
        }
        ResponseEntity<User> response = userApiInterface.addAdminUser(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), user);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    public User updateSiteAdmin(SiteUserDTO userDto) {
        User user = new User();
        boolean isRedRiskUser = false;
        if (!Objects.isNull(userDto)) {
            user = modelMapper.map(userDto, User.class);
        }
        isRedRiskUser = user.getRoles().stream()
            .anyMatch(role -> role.getName().equalsIgnoreCase(Constants.ROLE_RED_RISK_USER));
        if (userDto.isRedRisk()) {
            if (!isRedRiskUser) {
                Role role = new Role();
                role.setName(Constants.ROLE_RED_RISK_USER);
                user.getRoles().add(role);
            }
        } else {
            if (isRedRiskUser) {
                user.getRoles().removeIf(role -> role.getName().equalsIgnoreCase(Constants.ROLE_RED_RISK_USER));
            }
        }
        ResponseEntity<User> response = userApiInterface.updateAdminUser(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), user);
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
    public Map<Long, Integer> getCountByAccountIds(List<Long> accountIds) {
        return siteRepository.getCountByAccountIds(accountIds);
    }
    
    /**
     * {@inheritDoc}
     */
    public Map<Long, Integer> getCountByOperatingUnitIds(List<Long> operatingUnitIds) {
        return siteRepository.getCountByOperatingUnitIds(operatingUnitIds);
    }
}
