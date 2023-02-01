package com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDetailsDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.ParentOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SearchRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceadminservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceadminservice.operatingunit.repository.OperatingUnitRepository;
import com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service.OperatingUnitService;
import com.mdtlabs.coreplatform.spiceadminservice.site.service.SiteService;

/**
 * This Class contains the business logic for operating unit entity.
 *
 * @author N
 *
 */
@Service
public class OperatingUnitServiceImpl implements OperatingUnitService {

    @Autowired
    private OperatingUnitRepository operatingUnitRepository;

    @Autowired
    private SiteService siteService;

    @Autowired
    private UserApiInterface userApiInterface;

    private ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getOperatingUnitList(RequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();
        int totalCount = 0;
        Pageable pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit());

        if (!Objects.isNull(searchTerm) && 0 > searchTerm.length()) {
            searchTerm = searchTerm.replaceAll(Constants.SEARCH_TERM, "");
        }
        List<OperatingUnitListDTO> operatingUnitListDtos = new ArrayList<>();
        Organization organization = userApiInterface.getOrganizationById(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), requestDto.getTenantId()).getBody();
        Long countryId = organization.getFormName().equals(Constants.COUNTRY) ? organization.getFormDataId() : null;
        Long accountId = Objects.isNull(countryId) ? organization.getFormDataId() : null;

        if (!Objects.isNull(organization)) {
            List<Operatingunit> operatingunits = operatingUnitRepository
                    .findOperatingUnits(searchTerm, countryId, accountId, pageable).stream()
                    .collect(Collectors.toList());
            if (!operatingunits.isEmpty()) {
                for (Operatingunit operatingunit : operatingunits) {
                    OperatingUnitListDTO operatingUnitListDto = new OperatingUnitListDTO(operatingunit.getId(),
                            operatingunit.getName(), operatingunit.getTenantId());
                    operatingUnitListDto.setSiteCount(
                            siteService.getCount(null, null, operatingunit.getId(), Constants.BOOLEAN_TRUE));
                    operatingUnitListDtos.add(operatingUnitListDto);
                }
            }
        }

        if (Objects.isNull(searchTerm) || requestDto.getSearchTerm().isBlank()) {
            totalCount = operatingUnitRepository.getCount(null, organization.getFormDataId(), Constants.BOOLEAN_TRUE);
        } else if (!Objects.isNull(searchTerm) && !requestDto.getSearchTerm().isBlank()) {
            totalCount = operatingUnitRepository.getOperatingUnitsCount(searchTerm, countryId, accountId);
        }
        Map<String, Object> response = Map.of(Constants.COUNT, totalCount, Constants.DATA, operatingUnitListDtos);
        return response;
    }

    /**
     * {@inheritDoc}
     */
    public User addOUAdmin(User user) {
        Role role = new Role();
        role.setName(Constants.ROLE_OPERATING_UNIT_ADMIN);
        user.setRoles(Set.of(role));
        return userApiInterface.addAdminUser(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), user)
                .getBody();
    }

    /**
     * {@inheritDoc}
     */
    public User updateOUAdmin(User user) {
        return userApiInterface.updateAdminUser(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), user)
                .getBody();
    }

    /**
     * {@inheritDoc}
     */
    public Boolean deleteOUAdmin(CommonRequestDTO requestDTO) {
        return userApiInterface
                .deleteAdminUser(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), requestDTO)
                .getBody();
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getAllOperatingUnits(SearchRequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();
        int totalCount = 0;
        Pageable pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit(), Constants.UPDATED_AT,
                Constants.BOOLEAN_FALSE);

        if (!Objects.isNull(searchTerm) && 0 > searchTerm.length()) {
            searchTerm = searchTerm.replaceAll(Constants.SEARCH_TERM, "");
        }
        List<Operatingunit> operatingunits = new ArrayList<>();

        Long countryId = null;
        Long accountId = null;

        Organization organization = userApiInterface.getOrganizationById(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), requestDto.getTenantId()).getBody();
        List<OperatingUnitDTO> operatingUnitDTOs = new ArrayList<>();
        if (!Objects.isNull(organization)) {
            countryId = organization.getFormName().equals(Constants.COUNTRY) ? organization.getFormDataId() : null;
            accountId = Objects.isNull(countryId) ? organization.getFormDataId() : null;

            operatingunits = operatingUnitRepository.getOperatingUnits(searchTerm, countryId, accountId, pageable);

            modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
            operatingUnitDTOs = modelMapper.map(operatingunits, new TypeToken<List<OperatingUnitDTO>>() {
            }.getType());
        }
        if (Objects.isNull(searchTerm) || requestDto.getSearchTerm().isBlank()) {
            totalCount = operatingUnitRepository.getCount(countryId, organization.getFormDataId(), Constants.BOOLEAN_TRUE);
        } else if ((!Objects.isNull(searchTerm)
            && !requestDto.getSearchTerm().isBlank())) {
            totalCount = operatingUnitRepository.getOperatingUnitsCount(searchTerm, countryId, accountId);
        }

        return Map.of(Constants.COUNT, totalCount, Constants.DATA, operatingUnitDTOs);
    }

    /**
     * {@inheritDoc}
     */
    public List<Long> activateOrDeactivateOUs(Long countryId, Long accountId, boolean isActive) {
        List<Operatingunit> operatingunits = operatingUnitRepository.findByCountryIdAndAccountIdAndIsActive(countryId,
                accountId, !isActive);
        List<Long> tenantIds = new ArrayList<>();
        if (!operatingunits.isEmpty()) {
            operatingunits.stream().forEach(ou -> {
                ou.setActive(isActive);
                tenantIds.add(ou.getTenantId());
            });
            operatingUnitRepository.saveAll(operatingunits);
        }
        return tenantIds;
    }

    /**
     * {@inheritDoc}
     */
    public void activateOrDeactivateOU(long id, boolean isActive) {
        Operatingunit operatingunit = operatingUnitRepository.findByIdAndIsDeletedFalseAndIsActive(id, isActive);
        if (Objects.isNull(operatingunit)) {
            throw new DataNotFoundException(29010);
        }
        operatingunit.setActive(isActive);
        operatingUnitRepository.save(operatingunit);
        List<Long> tenantIds = new ArrayList<>();
        tenantIds.addAll(siteService.activateOrDeactivateSites(null, null, operatingunit.getId(), isActive));
        userApiInterface.activateOrDeactivateUser(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                tenantIds, isActive);
    }

    /**
     * {@inheritDoc}
     */
    public OperatingUnitDetailsDTO getOUDetails(CommonRequestDTO requestDTO) {
        if (Objects.isNull(requestDTO.getId()) || Objects.isNull(requestDTO.getTenantId())) {
            throw new DataNotAcceptableException(20004);
        }

        Operatingunit operatingunit = operatingUnitRepository.findByIdAndIsActiveAndIsDeletedAndTenantId(
                requestDTO.getId(), Constants.BOOLEAN_TRUE, Constants.BOOLEAN_FALSE, requestDTO.getTenantId());
        if (Objects.isNull(operatingunit)) {
            throw new DataNotFoundException(26008);
        }
        OperatingUnitDetailsDTO ouDTO = new OperatingUnitDetailsDTO();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        ouDTO = modelMapper.map(operatingunit, OperatingUnitDetailsDTO.class);
        List<User> users = userApiInterface.getUsersByTenantIds(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), List.of(operatingunit.getTenantId()));
        if (!Objects.isNull(users) && !users.isEmpty()) {
            ouDTO.setUsers(modelMapper.map(users, new TypeToken<List<UserOrganizationDTO>>() {
            }.getType()));
        }
        if (!Objects.isNull(operatingunit.getAccount().getId())) {
            ParentOrganizationDTO accountDTO = modelMapper.map(operatingunit.getAccount(), ParentOrganizationDTO.class);
            ouDTO.setAccount(accountDTO);
        }
        return ouDTO;
    }

    /**
     * {@inheritDoc}
     */
    public Integer getCount(Long countryId, Long accountId, boolean isActive) {
        return operatingUnitRepository.getCount(countryId, accountId, isActive);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Operatingunit createOperatingUnit(Operatingunit operatingUnit) {

        Operatingunit existingOperatingUnit = operatingUnitRepository
                .findByNameIgnoreCaseAndIsDeletedFalse(operatingUnit.getName().strip());
        if (!Objects.isNull(existingOperatingUnit)) {
            throw new DataConflictException(29011);
        }
        operatingUnit.setName(operatingUnit.getName().strip());
        return operatingUnitRepository.save(operatingUnit);
    }

    /**
     * {@inheritDoc}
     */
    public Map<Long, Integer> getCountByCountryIds(List<Long> countryIds) {
        return operatingUnitRepository.getCountByCountryIds(countryIds);
    }

    /**
     * {@inheritDoc}
     */
    public Map<Long, Integer> getCountByAccountIds(List<Long> accountIds) {
        return operatingUnitRepository.getCountByAccountIds(accountIds);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Operatingunit updateOperatingUnit(Operatingunit operatingunit) {
        Operatingunit existingOperatingunit = operatingUnitRepository
                .findByIdAndIsDeletedFalseAndIsActive(operatingunit.getId(), Constants.BOOLEAN_TRUE);

        if (Objects.isNull(existingOperatingunit)) {
            throw new DataNotFoundException(26008);
        }
        if (!Objects.isNull(operatingunit.getName())) {
            existingOperatingunit.setName(operatingunit.getName());
            Organization organization = new Organization();
            organization.setName(operatingunit.getName());
            organization.setId(operatingunit.getTenantId());
            userApiInterface.updateOrganization(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                    organization);
        }
        return operatingUnitRepository.save(existingOperatingunit);
    }

    /**
     * {@inheritDoc}
     */
    public List<Map<String, Object>> getOUCounts(Long countryId, boolean isActive) {
        return operatingUnitRepository.getOUCounts(countryId, isActive);
    }
}
