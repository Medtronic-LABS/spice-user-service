package com.mdtlabs.coreplatform.userservice.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OrganiationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.userservice.apiinterface.AdminServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.userservice.repository.VillageRepository;
import com.mdtlabs.coreplatform.userservice.service.OrganizationService;
import com.mdtlabs.coreplatform.userservice.service.RoleService;
import com.mdtlabs.coreplatform.userservice.service.UserService;

/**
 * <p>
 * This service class contain all the business logic for organization module and
 * perform all the organization operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class OrganizationServiceImpl implements OrganizationService {

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired 
    private UserService userService;

    @Autowired
    private AdminServiceApiInterface adminServiceApiInterface;

    @Autowired 
    private RoleService roleService;
    
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private VillageRepository villageRepository;


    /**
     * {@inheritDoc}
     */
    public Organization createOrganization(Organization organization) {
        organization = organizationRepository.save(organization);
        return organization;
    }


    /**
     * {@inheritDoc}
     */    public Long updateOrganization(OrganiationDTO organiation) {
        Organization updatingOrg = organizationRepository.findByIdAndIsDeletedFalse(organiation.getId());
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        mapper.map(organiation, updatingOrg);
        return createOrganization(updatingOrg).getId();
    }

    /**
     * {@inheritDoc}
     */
    public Organization getOrganization(Long id) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(id);
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(1001);
        }
        return organization;
    }

    /**
     * {@inheritDoc}
     */
    public List<Organization> getChildOrganization(Long id) {
        List<Organization> organization = organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(id);
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(1001);
        }
        return organization;
    }

    /**
     * {@inheritDoc}
     */
    public void deleteOrganization(Long id) {
        Organization organization = getOrganization(id);
        organization.setDeleted(Boolean.TRUE);
        List<Organization> childOrganization = getChildOrganization(id);
        childOrganization.forEach(org -> {
            org.setDeleted(Boolean.TRUE);
        });
        childOrganization.add(organization);
        organizationRepository.saveAll(childOrganization);
    }

    /**
     * {@inheritDoc}
     */
    public void validateOrganization(String name) {
        Organization org = organizationRepository.findByNameAndIsDeletedAndIsActive(name, false, true);
        if (!Objects.isNull(org)) {
            throw new SpiceValidation(1002);
        }
    }

    /**
     * {@inheritDoc}
     */
    public HealthFacility createHealthFacility(HealthFacilityRequestDTO request) {
        validateOrganization(request.getName());
        userService.validateUsers(request.getUsers());
        Organization organization = new Organization("healthfacility", request.getName(), request.getTenantId());
        organization = createOrganization(organization);
        request.setTenantId(organization.getId());
        HealthFacility healthFacility = adminServiceApiInterface.createHealthFacility(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), request).getBody();
        organization.setFormDataId(healthFacility.getId());
        organization = createOrganization(organization);
        List<User> users = new ArrayList<>();
        List<UserRequestDTO> existingUser = new ArrayList<>();
        for (UserRequestDTO userRequestDTO : request.getUsers()) {
            if (Objects.isNull(userRequestDTO.getId())) {
                User user = mapUser(userRequestDTO, organization);
                users.add(user);
            } else {
                existingUser.add(userRequestDTO);
            }
        }
        if (!existingUser.isEmpty()) {
            users.addAll(mapExistingUsers(existingUser, organization));
        }

        userService.createUsers(users, existingUser.stream().map(UserRequestDTO::getId).toList()); 
        userService.addOrganizationForUsers(request.getLinkedSupervisorIds(), organization);   
        return healthFacility;
    }

    /**
     * {@inheritDoc}
     */
    public Country createRegion(CountryRequestDTO request) {
        validateOrganization(request.getName());
        userService.validateUsers(request.getUsers());
        Organization organization = new Organization("country", request.getName(), request.getTenantId());
        organization = createOrganization(organization);
        request.setTenantId(organization.getId());
        Country country = adminServiceApiInterface.createCountry(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), request).getBody();
        organization.setFormDataId(country.getId());
        organization = createOrganization(organization);
        List<User> users = mapUsers(request.getUsers(), organization);
        userService.createUsers(users); 
        return country;
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO addAdmin(UserRequestDTO request) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId());
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(1001);
        }
        if (!Objects.isNull(request.getVillageIds())) {
            request.setVillages(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, false));
        }
        ModelMapper mapper = new ModelMapper();
        User user = mapUser(request, organization);
        user = userService.createUser(user);
        return mapper.map(user, UserResponseDTO.class);  
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO updateAdmin(UserRequestDTO request) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId());
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(1001);
        }
        if (!Objects.isNull(request.getVillageIds())) {
            request.setVillages(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, false));
        }
        // user.getOrganizations().add(organization); // updating village to USER
        return userService.updateOrganizationUser(request);  
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO removeAdmin(SearchRequestDTO request) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId());
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(1001);
        }
        return userService.deleteOrganizationUser(request);  
    }

    /**
     * Maps the list of UserRequestDTO to User
     * 
     * @param userRequests
     * @param organization
     * @return List<User>
     */
    private List<User> mapUsers(List<UserRequestDTO> userRequests, Organization organization) {
        List<User> users = new ArrayList<>();
        
        for (UserRequestDTO userRequestDTO : userRequests) {
            User user = mapUser(userRequestDTO, organization);
            users.add(user);
        }
        return users;
    }

    /**
     * Maps the UserRequestDTO to User
     * 
     * @param userRequestDTO
     * @param organization
     * @return User
     */
    private User mapUser(UserRequestDTO userRequestDTO, Organization organization) {
        ModelMapper mapper = new ModelMapper();
        User user = mapper.map(userRequestDTO, User.class);
        Set<Role> roles = roleService.getRolesByIds(userRequestDTO.getRoleIds());
        user.getRoles().addAll(roles);
        user.getSuiteAccess().addAll(roles.stream().map(Role::getSuiteAccessName).collect(Collectors.toSet()));
        user.getOrganizations().add(organization);
        user.setTenantId(organization.getId());
        return user;
    }

    /**
     * Maps the list of UserRequestDTO to existing User
     * @param userRequests
     * @param organization
     * @return List<User>
     */
    private List<User> mapExistingUsers(List<UserRequestDTO> userRequests, Organization organization) {
        List<User> users = new ArrayList<>();
        Map<Long, User> usersMap = userService.getUsersByIdsAsMap(userRequests.stream().map(UserRequestDTO::getId).toList());
        for (UserRequestDTO userRequest : userRequests) {
            User user = usersMap.get(userRequest.getId());
            userMapper.setExistingUser(userRequest, user, organization);
            Set<Role> roles = roleService.getRolesByIds(userRequest.getRoleIds());
            user.getRoles().addAll(roleService.getRolesByIds(userRequest.getRoleIds()));
            user.getSuiteAccess().addAll(roles.stream().map(Role::getSuiteAccessName).collect(Collectors.toSet()));
            user.getOrganizations().add(organization);
            users.add(user);
        }
        return users;

    }


    /**
     * Maps the UserRequestDTO to existing User
     * @param userRequest
     * @param organization
     * @return User
     */
    private User mapExistingUsers(UserRequestDTO userRequest, Organization organization) {
        List<User> users = new ArrayList<>();
        User user = userService.getUserById(userRequest.getId());
        userMapper.setExistingUser(userRequest, user, organization);
        Set<Role> roles = roleService.getRolesByIds(userRequest.getRoleIds());
        user.getRoles().addAll(roleService.getRolesByIds(userRequest.getRoleIds()));
        user.getSuiteAccess().addAll(roles.stream().map(Role::getSuiteAccessName).collect(Collectors.toSet()));
        user.getOrganizations().add(organization);
        users.add(user);
        return user;
    }
}
