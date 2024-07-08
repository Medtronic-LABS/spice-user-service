package com.mdtlabs.coreplatform.userservice.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserSupervisor;
import com.mdtlabs.coreplatform.userservice.apiinterface.AdminServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.FhirServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserSupervisorRepository;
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

    @Autowired
    private UserSupervisorRepository userSupervisorRepository;

    @Autowired
    private RedisTemplate<String, Map<Long, List<Long>>> redisTemplate;

    @Autowired
    private FhirServiceApiInterface fhirServiceApiInterface;

    /**
     * {@inheritDoc}
     */
    public Organization createOrganization(Organization organization) {
        organization = organizationRepository.save(organization);
        redisTemplate.delete(Constants.ORGANIZATION_REDIS_KEY);
        return organization;
    }


    /**
     * {@inheritDoc}
     */
    public Long updateOrganization(OrganizationDTO organiation) {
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
    public void validateOrganization(String name, String formName) {
        Organization org = organizationRepository.findByNameAndFormNameAndIsDeletedAndIsActive(name, formName, false, true);
        if (!Objects.isNull(org)) {
            throw new SpiceValidation(1002);
        }
    }

    /**
     * {@inheritDoc}
     */
    public HealthFacility createHealthFacility(HealthFacilityRequestDTO request) {
        validateOrganization(request.getName(), Constants.FORM_NAME_HEALTH_FACILITY);
        userService.validateUsers(request.getUsers());
        Organization organization = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(), request.getParentTenantId());
        organization = createOrganization(organization);
        request.setTenantId(organization.getId());

        HealthFacilityRequestDTO fhirResponse =
                fhirServiceApiInterface.createOrganization(CommonUtil.getAuthToken(),
                        CommonUtil.getClient(), request);
        request.setFhirId(fhirResponse.getFhirId());
        HealthFacility healthFacility = adminServiceApiInterface.createHealthFacility(CommonUtil.getAuthToken(),
                UserContextHolder.getUserDto().getClient(),
                request).getBody();
        request.setId(healthFacility.getId());
        organization.setFormDataId(healthFacility.getId());
        organization = createOrganization(organization);
        List<User> users = new ArrayList<>();

        List<UserRequestDTO> existingUser = new ArrayList<>();
        List<Long> existingUserIds = new ArrayList<>();
        Map<String, Long> usernameSupervisorMap = new HashMap<>();

        List<Long> roleIds = new ArrayList<>();
        request.getUsers().forEach(user -> roleIds.addAll(user.getRoleIds()));
        Map<Long, Role> rolesMap = roleService.getRoleMap(roleIds);
        List<UserSupervisor> userSupervisors = new ArrayList<>();

        for (UserRequestDTO userRequestDTO : request.getUsers()) {
            if (Objects.isNull(userRequestDTO.getId())) {
                User user = mapUser(userRequestDTO,
                        organization,
                        userRequestDTO.getRoleIds().stream().map(id -> rolesMap.get(id)).collect(Collectors.toSet()));
                users.add(user);
            } else {
                existingUser.add(userRequestDTO);
                existingUserIds.add(userRequestDTO.getId());
            }
            usernameSupervisorMap.put(userRequestDTO.getUsername(), userRequestDTO.getSupervisorId());
        }
        if (!existingUser.isEmpty()) {
            users.addAll(mapExistingUsers(existingUser, organization, rolesMap, userSupervisors));
        }
        Map<String, String> userFhirIdMap = new HashMap<>();
        for (UserRequestDTO userRequestDTO : fhirResponse.getUsers()) {
            userFhirIdMap.put(userRequestDTO.getUsername(), userRequestDTO.getFhirId());
        }
        for (User user : users) {
            user.setFhirId(userFhirIdMap.get(user.getUsername()));
        }
        users = userService.createUsers(users, existingUserIds);

        for (User user : users) {
            if (!existingUserIds.contains(user.getId()) && !Objects.isNull(usernameSupervisorMap.get(user.getUsername()))) {
                userSupervisors.add(new UserSupervisor(user.getId(), usernameSupervisorMap.get(user.getUsername())));
            }
        }
        if (!userSupervisors.isEmpty()) {
            userSupervisorRepository.saveAll(userSupervisors);
        }
        if (!Objects.isNull(request.getLinkedSupervisorIds()) && !request.getLinkedSupervisorIds().isEmpty()) {
            userService.addPeerSupervisors(request.getLinkedSupervisorIds(), organization);
        }
        return healthFacility;
    }

    /**
     * {@inheritDoc}
     */
    public Country createRegion(CountryRequestDTO request) {
        validateOrganization(request.getName(), Constants.FORM_NAME_COUNTRY);
        userService.validateUsers(request.getUsers());
        Organization organization = new Organization(Constants.FORM_NAME_COUNTRY, request.getName(), request.getTenantId());
        organization = createOrganization(organization);
        request.setTenantId(organization.getId());
        Country country = adminServiceApiInterface.createCountry(CommonUtil.getAuthToken(), UserContextHolder.getUserDto().getClient(), request).getBody();
        organization.setFormDataId(country.getId());
        organization = createOrganization(organization);
        List<Long> roleIds = new ArrayList<>();
        request.getUsers().forEach(user-> roleIds.addAll(user.getRoleIds()));
        Map<Long, Role> rolesMap = roleService.getRoleMap(roleIds);
        List<User> users = mapUsers(request.getUsers(), organization, rolesMap);
        userService.createUsers(users);
        return country;
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO addAdmin(UserRequestDTO request) {
        Set<Role> roles = roleService.getRolesByIds(request.getRoleIds());
        if(roles.stream().allMatch(role -> Objects.equals(Constants.ROLE_SUPER_ADMIN, role.getName()))) {
            return addSuperAdmin(request, roles);
        }
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId());
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(1001);
        }
        if (!Objects.isNull(request.getVillageIds())) {
            request.setVillages(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(),
                    false,
                    true));
        }
        User user = null;

        if (!Objects.isNull(request.getId())) {
            user = mapExistingUser(request, organization, roles, false);
                    } else {
            user = mapUser(request, organization, roles);
        }
        UserRequestDTO userFhirDTO = fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(),
                CommonUtil.getClient(),
                request);
        if (Objects.isNull(userFhirDTO) || Objects.isNull(userFhirDTO.getFhirId())) {
            throw new SpiceValidation(2020, user.getUsername());
        }
        user.setFhirId(userFhirDTO.getFhirId());
        user = userService.createUser(user, Objects.isNull(request.getId()));
        if (!Objects.isNull(request.getSupervisorId())) {
            User supervisor = userService.getUserById(request.getSupervisorId());
            supervisor.getOrganizations().add(organization);
            userService.saveUser(supervisor);
            if (Objects.isNull(request.getId())) {
                UserSupervisor userSupervisor = new UserSupervisor(user.getId(), request.getSupervisorId());
                userSupervisorRepository.save(userSupervisor);
            } else {
                updateSupervisorForUser(user.getId(), request.getSupervisorId(), organization.getId());
            }
        }
        return new ModelMapper().map(user, UserResponseDTO.class);
    }

    /**
     * Add super admin user.
     *
     * @param request The UserRequestDTO object containing the data for the new user.
     * @return The UserResponseDTO object containing the data for the created user.
     */
    private UserResponseDTO addSuperAdmin(UserRequestDTO request, Set<Role> roles) {
        User user = new ModelMapper().map(request, User.class);
        setUserRoleAndSuiteAccess(user, null, roles);
        userService.createUser(user, Boolean.TRUE);
        return new UserResponseDTO();
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO updateAdmin(UserRequestDTO request) {
        Set<Role> roles = roleService.getRolesByIds(request.getRoleIds());
        if (roles.stream().allMatch(role -> Objects.equals(Constants.ROLE_SUPER_ADMIN, role.getName()))) {
            return updateSuperAdmin(request, roles);
        }
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId());
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(1001);
        }
        if (!Objects.isNull(request.getVillageIds())) {
            request.setVillages(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true));
        }
        User user = mapExistingUser(request, organization, roles, true);

        if (!Objects.isNull(request.getSupervisorId())) {
            updateSupervisorForUser(user.getId(), request.getSupervisorId(), organization.getId());
        }
        if (Objects.nonNull(user.getFhirId())) {
            request.setFhirId(user.getFhirId());
            fhirServiceApiInterface.updateUser(CommonUtil.getAuthToken(),
                    CommonUtil.getClient(), request);
        } else {
            UserRequestDTO userFhirDTO = fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(),
                    CommonUtil.getClient(),
                    request);
            if (Objects.isNull(userFhirDTO) || Objects.isNull(userFhirDTO.getFhirId())) {
                throw new SpiceValidation(2020, user.getUsername());
            }
            user.setFhirId(userFhirDTO.getFhirId());
        }
        user.setTenantId(request.getTenantId());
        user = userService.createUser(user, false);
        return new ModelMapper().map(user, UserResponseDTO.class);
    }

    /**
     * Update a super admin user.
     *
     * @param request The UserRequestDTO object containing the data for the user to be updated.
     * @param roles The set of roles to be assigned to the user.
     * @return A UserResponseDTO object containing the data of the updated user.
     */
    private UserResponseDTO updateSuperAdmin(UserRequestDTO request, Set<Role> roles) {
        ModelMapper mapper = new ModelMapper();
        SearchRequestDTO searchRequest = new SearchRequestDTO();
        User newUser = mapper.map(request, User.class);
        setUserRoleAndSuiteAccess(newUser, null, roles);
        User existingUser = userService.getUserById(request.getId());
        validateRoles(existingUser.getRoles().stream().map(Role::getName).collect(Collectors.toSet()),
                roles.stream().map(Role::getName).collect(Collectors.toSet()), existingUser);
        mapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        mapper.map(newUser, existingUser);
        searchRequest.setPhoneNumber(request.getPhoneNumber());
        searchRequest.setId(request.getId());
        userService.phoneNumberValidation(searchRequest);
        userService.saveUser(existingUser);
        return new UserResponseDTO();
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO removeAdmin(SearchRequestDTO request) {
        if (Objects.isNull(request.getTenantIds()) || request.getTenantIds().isEmpty()) {
            return removeSuperAdmin(request);
        }
        List<Organization> organizations = organizationRepository.findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds());
        if (Objects.isNull(organizations) || request.getTenantIds().size() != organizations.size()) {
            throw new DataNotFoundException(1001);
        }
        return userService.deleteOrganizationUser(request);
    }

    /**
     * Remove super admin user.
     *
     * @param request The SearchRequestDTO object containing the data for the user to be removed.
     * @return The UserResponseDTO object containing the data of the removed user.
     */
    private UserResponseDTO removeSuperAdmin(SearchRequestDTO request) {
        User user = userService.getUserById(request.getId());
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }
        if (!user.getRoles().stream().allMatch(role -> Objects.equals(Constants.ROLE_SUPER_ADMIN, role.getName()))) {
            throw new SpiceValidation(1108);
        }
        user.setActive(false);
        user.setDeleted(true);
        user = userService.saveUser(user);
        return new ModelMapper().map(user, UserResponseDTO.class);
    }

    /**
     * Maps the list of UserRequestDTO to User
     *
     * @param userRequests
     * @param organization
     * @return List<User>
     */
    private List<User> mapUsers(List<UserRequestDTO> userRequests, Organization organization, Map<Long, Role> rolesMap) {
        List<User> users = new ArrayList<>();

        for (UserRequestDTO userRequestDTO : userRequests) {
            User user = mapUser(userRequestDTO, organization, userRequestDTO.getRoleIds().stream().map(id -> rolesMap.get(id)).collect(Collectors.toSet()));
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
    private User mapUser(UserRequestDTO userRequestDTO, Organization organization, Set<Role> roles) {
        ModelMapper mapper = new ModelMapper();
        User user = mapper.map(userRequestDTO, User.class);
        setUserRoleAndSuiteAccess(user, organization, roles);
                user.setTenantId(organization.getId());
        return user;
    }

    /**
     * Sets user roles and suite access
     *
     * @param user
     * @param organization
     * @param roles
     */
    private void setUserRoleAndSuiteAccess(User user, Organization organization, Set<Role> roles) {
        user.setRoles(roles);
        user.setSuiteAccess(roles.stream().map(Role::getSuiteAccessName).collect(Collectors.toSet()));
        if (user.getRoles().stream().anyMatch(role -> Objects.equals(Constants.ROLE_SUPER_ADMIN, role.getName()))) {
            user.setOrganizations(null);
        } else {
            user.getOrganizations().add(organization);
        }
    }

    /**
     * Maps the list of UserRequestDTO to existing User
     *
     * @param userRequests
     * @param organization
     * @return List<User>
     */
    private List<User> mapExistingUsers(List<UserRequestDTO> userRequests, Organization organization, Map<Long, Role> rolesMap, List<UserSupervisor> userSupervisors) {
        List<Long> existingIds = userRequests.stream().map(UserRequestDTO::getId).toList();
        List<User> users = new ArrayList<>();
        Map<Long, User> usersMap = userService.getUsersByIdsAsMap(existingIds);
        Map<Long, UserSupervisor> userSuperVisorMap = getUserSupervisorAsMap(existingIds);
        for (UserRequestDTO userRequest : userRequests) {
            User user = usersMap.get(userRequest.getId());
            userMapper.setExistingUser(userRequest, user);
            setUserRoleAndSuiteAccess(user, organization, userRequest.getRoleIds().stream().map(id -> rolesMap.get(id)).collect(Collectors.toSet()));
            users.add(user);
            if (!Objects.isNull(userRequest.getSupervisorId())) {
                UserSupervisor userSupervisor = userSuperVisorMap.get(userRequest.getId());
                if (!Objects.isNull(userSupervisor)) {
                    if (userSupervisor.getSupervisorId() != userRequest.getSupervisorId()) {
                        userSupervisor.setActive(false);
                        userSupervisor.setDeleted(true);
                        userSupervisors.add(userSupervisor);
                        userSupervisors.add(new UserSupervisor(user.getId(), userRequest.getSupervisorId()));
                    }
                } else {
                    userSupervisors.add(new UserSupervisor(user.getId(), userRequest.getSupervisorId()));
                }
            }
        }
        return users;

    }

    /**
     * Maps the UserRequestDTO to existing User
     *
     * @param userRequest
     * @param organization
     * @return User
     */
    private User mapExistingUser(UserRequestDTO userRequest, Organization organization, Set<Role> roles, boolean isUpdate) {
        User user = userService.getUserById(userRequest.getId());
        if (!isUpdate && user.getOrganizations().stream().anyMatch(org -> Objects.equals(organization.getId(), org.getId()))) {
            throw new SpiceValidation(2021);
        }
        userMapper.setExistingUser(userRequest, user);
        validateRoles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()), roles.stream().map(Role::getName).collect(Collectors.toSet()), user);
        setUserRoleAndSuiteAccess(user, organization, roles);
        return user;
    }

    /**
     * Gets a supervisor as a Map for user
     *
     * @param ids
     * @return
     */
    private Map<Long, UserSupervisor> getUserSupervisorAsMap(List<Long> ids) {
        List<UserSupervisor> userSupervisors = userSupervisorRepository.findByUserIdInAndIsDeletedFalseAndIsActiveTrue(ids);
        Map<Long, UserSupervisor> userSupervisorsMap = new HashMap<>();
        if (!Objects.isNull(userSupervisors) && !userSupervisors.isEmpty()) {
            userSupervisors.forEach(userSupervisor -> {
                userSupervisorsMap.put(userSupervisor.getUserId(), userSupervisor);
            });
        }
        return userSupervisorsMap;
    }

    /**
     * Updates supervisor for user.
     *
     * @param userId
     * @param supervisorId
     */
    private void updateSupervisorForUser(Long userId, Long supervisorId, Long tenantId) {
        UserSupervisor userSupervisor = userSupervisorRepository.findByUserIdAndIsDeletedFalseAndIsActiveTrue(userId);
        if (!Objects.isNull(userSupervisor)) {
            if (!Objects.equals(userSupervisor.getSupervisorId(), supervisorId)) {
                userSupervisor.setActive(false);
                userSupervisor.setDeleted(true);
                userSupervisorRepository.save(userSupervisor);
                userSupervisorRepository.save(new UserSupervisor(userId, supervisorId));
            }
        } else {
            userSupervisorRepository.save(new UserSupervisor(userId, supervisorId));
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteHealthFacility(SearchRequestDTO request) {
        if (Objects.isNull(request.getId()) || Objects.isNull(request.getTenantId())) {
            throw new BadRequestException(20004);
        }
        Organization organization = getOrganization(request.getTenantId());
        organization.setActive(false);
        organization.setDeleted(true);
        createOrganization(organization);
        ResponseEntity<String> responseEntity = adminServiceApiInterface.deleteHealthFacility(CommonUtil.getAuthToken(), UserContextHolder.getUserDto().getClient(), request);
        fhirServiceApiInterface.deleteOrganization(CommonUtil.getAuthToken(), UserContextHolder.getUserDto().getClient(),  responseEntity.getBody());
        userService.deleteOrganizationUsers(request);
    }

    /**
     * {@inheritDoc}
     */
    public void updateHealthFacility(HealthFacilityRequestDTO request) {
        Organization organization = organizationRepository.findById(request.getTenantId()).get();
        if ((!Objects.isNull(request.getName()) && !organization.getName().equals(request.getName()))) {
            organization.setName(request.getName());
        }
        if (!Objects.isNull(request.getParentTenantId()) && !request.getParentTenantId().equals(organization.getParentOrganizationId())) {
            organization.setParentOrganizationId(request.getParentTenantId());
        }
        organizationRepository.save(organization);
        if (!Objects.isNull(request.getLinkedSupervisorIds())) {
            userService.addOrganizationForUsers(request.getLinkedSupervisorIds(), organization);
        }
    }

    /**
     * This method is used to validate the roles of a user. It checks the existing roles of the user and the new roles that are to be assigned.
     * If there are any inconsistencies, it modifies the user's properties or throws an exception.
     *
     * @param newRoles      The set of new roles that are to be assigned to the user.
     * @param existingRoles The set of existing roles that the user currently has.
     * @param user          The user object whose roles are to be validated and possibly updated.
     *
     * @throws BadRequestException if the user has the role 'ROLE_PEER_SUPERVISOR' in their existing roles but not in their new roles.
     */
    private void validateRoles(Set<String> existingRoles, Set<String>  newRoles, User user) {
        if (existingRoles.contains(Constants.ROLE_PEER_SUPERVISOR) && !newRoles.contains(Constants.ROLE_PEER_SUPERVISOR)) {
            throw new SpiceValidation(2023);
        }

        if (existingRoles.contains(Constants.ROLE_CHW) && !newRoles.contains(Constants.ROLE_CHW)) {
            Set<Long> villageIds = user.getVillages().stream().map(Village::getId).collect(Collectors.toSet());
            List<User> userList =
                    userService.getUserByVillageIds(villageIds, user.getId());
            Set<Long> userVillageIds = new HashSet<>();
            userList.forEach(userObject -> userVillageIds.addAll(userObject.getVillages().stream().map(BaseEntity::getId).toList()));
            if (!userVillageIds.containsAll(villageIds)) {
                throw new SpiceValidation(2024);
            }
            user.setVillages(null);
        }
        if (newRoles.contains(Constants.ROLE_SUPER_ADMIN)) {
            user.setOrganizations(null);
            user.setVillages(null);
            user.setTenantId(null);
        }
    }
}
