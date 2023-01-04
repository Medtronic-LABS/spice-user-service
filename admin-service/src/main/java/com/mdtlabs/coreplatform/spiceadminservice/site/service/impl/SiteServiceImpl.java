package com.mdtlabs.coreplatform.spiceadminservice.site.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteListDTO;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Site;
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
    SiteRepository siteRepository;

    @Autowired
    private UserApiInterface userApiInterface;

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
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
    public Map<String, Object> getSiteList(RequestDTO requestDto) {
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
        Site existingSite = siteRepository.findById(site.getId()).get();
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(site, existingSite);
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

}
