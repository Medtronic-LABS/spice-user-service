package com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.common.util.Pagination;
import com.mdtlabs.coreplatform.spiceadminservice.UserApiInterface;
import com.mdtlabs.coreplatform.spiceadminservice.operatingunit.repository.OperatingUnitRepository;
import com.mdtlabs.coreplatform.spiceadminservice.operatingunit.service.OperatingUnitService;

/**
 * This Class contains the business logic for operating unit entity.
 *
 * @author N
 *
 */
@Service
public class OperatingUnitServiceImpl implements OperatingUnitService {

    @Autowired
    OperatingUnitRepository operatingUnitRepository;

    @Autowired
    UserApiInterface userApiInterface;

    /**
     * {@inheritDoc}
     */
    public Map<String, Object> getOperatingUnitList(RequestDTO requestDto) {
        String searchTerm = requestDto.getSearchTerm();
        int totalCount = 0;
        if (0 == requestDto.getSkip()) {
            totalCount = operatingUnitRepository.countByIsDeletedFalse();
        }
        Pageable pageable = Pagination.setPagination(requestDto.getSkip(), requestDto.getLimit());

        if (!Objects.isNull(searchTerm) && 0 > searchTerm.length()) {
            searchTerm = searchTerm.replaceAll("[^a-zA-Z0-9]*", "");
        }
        List<Operatingunit> operatingunits = operatingUnitRepository.findOperatingUnitList(searchTerm, pageable)
                .stream().collect(Collectors.toList());
        List<OperatingUnitListDTO> operatingUnitListDtos = new ArrayList<>();
        if (!operatingunits.isEmpty()) {
            for (Operatingunit operatingunit : operatingunits) {
                OperatingUnitListDTO operatingUnitListDto = new OperatingUnitListDTO();
                operatingUnitListDto.setId(operatingunit.getId());
                operatingUnitListDto.setName(operatingunit.getName());
                operatingUnitListDto.setTenantId(operatingunit.getTenantId());
                Map<String, List<Long>> childOrgList = userApiInterface.getChildOrganizations(CommonUtil.getAuthToken(),
                        UserSelectedTenantContextHolder.get(), UserSelectedTenantContextHolder.get(), "account");
                operatingUnitListDto.setSiteCount(childOrgList.get("siteIds").size());
                operatingUnitListDtos.add(operatingUnitListDto);
            }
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
        ResponseEntity<User> response = userApiInterface.addAdminUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), user);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    public User updateOUAdmin(@Valid User user) {
        ResponseEntity<User> response = userApiInterface.updateAdminUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), user);
        return response.getBody();
    }

    /**
     * {@inheritDoc}
     */
    public Boolean deleteOUAdmin(CommonRequestDTO requestDTO) {
        ResponseEntity<Boolean> response = userApiInterface.deleteAdminUser(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), requestDTO);
        return response.getBody();
    }

}
