package com.mdtlabs.coreplatform.userservice.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.RequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteUserDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserListDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.UserOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
import com.mdtlabs.coreplatform.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.common.model.entity.Country;
import com.mdtlabs.coreplatform.common.model.entity.Culture;
import com.mdtlabs.coreplatform.common.model.entity.Operatingunit;
import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.Role;
import com.mdtlabs.coreplatform.common.model.entity.Site;
import com.mdtlabs.coreplatform.common.model.entity.User;
import com.mdtlabs.coreplatform.common.util.CommonUtil;
import com.mdtlabs.coreplatform.userservice.AdminApiInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.userservice.service.OrganizationService;
import com.mdtlabs.coreplatform.userservice.service.RoleService;
import com.mdtlabs.coreplatform.userservice.service.UserService;
import com.mdtlabs.coreplatform.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.common.logger.Logger;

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
    private AdminApiInterface adminApiInterface;
    
    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    private ModelMapper modelMapper = new ModelMapper();
    
    @Autowired
    private RedisTemplate<String, List<Organization>> redisTemplate;

    /**
     * <p>
     * To add a new organization.
     * </p>
     *
     * @param organization
     * @return
     */
    private Organization addOrganization(Organization organization) {
        try {
            organization.setSequence(0L);
            organization = organizationRepository.save(organization);
            redisTemplate.delete(Constants.ORGANIZATION_REDIS_KEY);
        } catch (Exception exception) {
            Logger.logError(exception.getMessage(), exception);
        }
        return organization;
    }

    /**
     * {@inheritDoc}
     */
    public Organization updateOrganization(Organization organization) {
        Organization existingOrganization = organizationRepository.findByIdAndIsDeletedFalse(organization.getId());
        if (Objects.isNull(existingOrganization)) {
            throw new DataNotFoundException(5001);
        }
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(organization, existingOrganization);
        return organizationRepository.save(existingOrganization);
    }

    /**
     * {@inheritDoc}
     */
    public Organization getOrganizationById(long organizationId) {
        return organizationRepository.getOrganizationById(organizationId);
    }

    /**
     * {@inheritDoc}
     */
    public void validateParentOrganization(Long parentOrganizationId, User user) {
        List<Long> parentOrganizationIds = user.getOrganizations().stream().map(Organization::getParentOrganizationId)
            .toList();
        if (!parentOrganizationIds.contains(parentOrganizationId)) {
            throw new DataNotAcceptableException(5002);
        }
    }
    
    /**
     * {@inheritDoc}
     */
    public Map<String, List<Long>> getChildOrganizations(long tenantId, String formName) {
        Map<String, List<Long>> childIds = new HashMap<>();
        List<Organization> childOrgs;
        List<Long> childOrgIds = new ArrayList<>();
        List<Long> childOrgIdsToDelete = new ArrayList<>();
        if (formName.equalsIgnoreCase(FieldConstants.COUNTRY)) {
            childOrgs = organizationRepository.findByParentOrganizationId(tenantId);
            childOrgIds = childOrgs.stream().map(BaseEntity::getId).toList();
            childIds.put(Constants.ACCOUNT_IDS, childOrgIds);
            childOrgIdsToDelete.addAll(childOrgIds);
        }
        if (formName.equalsIgnoreCase(FieldConstants.COUNTRY) || formName.equalsIgnoreCase(Constants.ACCOUNT)) {
            if (formName.equalsIgnoreCase(Constants.ACCOUNT)) {
                childOrgs = organizationRepository.findByParentOrganizationId(tenantId);
            } else {
                childOrgs = organizationRepository.findByParentOrganizationIdIn(childOrgIds);
            }
            childOrgIds = childOrgs.stream().map(BaseEntity::getId).toList();
            childIds.put(Constants.OPERATING_UNIT_IDS, childOrgIds);
            childOrgIdsToDelete.addAll(childOrgIds);
        }
        if (formName.equalsIgnoreCase(Constants.COUNTRY) || formName.equalsIgnoreCase(Constants.ACCOUNT)
                || formName.equalsIgnoreCase(Constants.OPERATING_UNIT)) {
            if (formName.equalsIgnoreCase(Constants.OPERATING_UNIT)) {
                childOrgs = organizationRepository.findByParentOrganizationId(tenantId);
            } else {
                childOrgs = organizationRepository.findByParentOrganizationIdIn(childOrgIds);
            }
            childOrgIds = childOrgs.stream().map(BaseEntity::getId).toList();
            childIds.put(Constants.SITE_IDS, childOrgIds);
            childOrgIdsToDelete.addAll(childOrgIds);
        }
        return childIds;
    }

    /**
     * {@inheritDoc}
     */
    public User addAdminUsers(User user, boolean isRedRisk) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(user.getTenantId());
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(5001);
        }
        Map<String, String> loggedUserRole = getLoggedUserDefaultRole();
        List<String> roleNames = user.getRoles().stream().map(Role::getName).toList();
        Set<Role> roles = getRoles(roleNames, loggedUserRole.get(Constants.LOGGED_USER_ROLE_NAME), Integer.parseInt(loggedUserRole.get(Constants.ROLE_LEVEL)));
        if (Objects.isNull(user.getId()) || Constants.ZERO == user.getId()) {
            user.getOrganizations().add(organization);
            user.setRoles(roles);
        } else {
            User existingUser = userService.getUserById(user.getId());
            userMapper.setExistingUser(user, existingUser, organization);
            userService.redRiskUserUpdate(existingUser, isRedRisk);
            Set<String> existingRoleNames = existingUser.getRoles().stream().map(Role::getName)
                .collect(Collectors.toSet());
            roles.stream().forEach(role -> {
                if (!existingRoleNames.contains(role.getName())) {
                    existingUser.getRoles().add(role);
                }
            });
            return userService.addUser(existingUser);
        }
        return userService.addUser(user);
    }

    /**
     * {@inheritDoc}
     */
    public User updateAdminUsers(User user) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(user.getTenantId());
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(5001);
        }
        user = userService.updateOrganizationUser(user, Constants.BOOLEAN_FALSE, Constants.BOOLEAN_FALSE);
        return user;
    }

    /**
     * {@inheritDoc}
     */
    public Boolean deleteAdminUsers(CommonRequestDTO requestDto) {
        return userService.deleteOrganizationUser(requestDto);
    }

    /**
     * {@inheritDoc}
     */
    public Boolean activateOrDeactivateOrganization(List<Long> formdataIdList, boolean doActivate) {
        if (!Objects.isNull(formdataIdList)) {
            Set<Organization> organizations = organizationRepository.findByIsDeletedFalseAndIsActiveAndIdIn(!doActivate,
                formdataIdList);
            List<Organization> savedOrganizations = new ArrayList<>();
            if (!Objects.isNull(organizations)) {
                organizations.stream().forEach(organization -> organization.setActive(doActivate));
                savedOrganizations = organizationRepository.saveAll(organizations);
            }
            return !Objects.isNull(savedOrganizations);
        }
        return Boolean.FALSE;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void createCountry(CountryOrganizationDTO countryRequestDto) {
        validateAdminUsers(countryRequestDto.getUsers());
        Organization organization = new Organization(Constants.COUNTRY, countryRequestDto.getName(), null, null);
        organization = addOrganization(organization);
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        CountryDTO countryDto = modelMapper.map(countryRequestDto, CountryDTO.class);
        countryDto.setTenantId(organization.getId());
        Country countryResponse = adminApiInterface
            .createCountry(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), countryDto).getBody();
        if (!Objects.isNull(countryResponse)) {
            organization.setFormDataId(countryResponse.getId());
            List<User> users = modelMapper.map(countryRequestDto.getUsers(), new TypeToken<List<User>>() {
            }.getType());
            for (User user : users) {
                user.setCountry(countryResponse);
            }
            addOrganizationUsers(users, List.of(Constants.ROLE_REGION_ADMIN), organization, 
                Constants.BOOLEAN_FALSE, null);
            addOrganization(organization);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void createAccount(AccountOrganizationDTO accountDto) {
        validateAdminUsers(accountDto.getUsers());
        Organization organization = new Organization(Constants.ACCOUNT, accountDto.getName(),
            accountDto.getParentOrganizationId(), accountDto.getParentOrganizationId());
        organization = addOrganization(organization);
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        AccountWorkflowDTO account = modelMapper.map(accountDto, AccountWorkflowDTO.class);
        account.setTenantId(organization.getId());
        account.setClinicalWorkflow(accountDto.getClinicalWorkflow());
        account.setCustomizedWorkflow(accountDto.getCustomizedWorkflow());
        Account accountResponse = adminApiInterface.createAccount(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), account);
        if (!Objects.isNull(accountResponse)) {
            organization.setFormDataId(accountResponse.getId());
            List<User> users = modelMapper.map(accountDto.getUsers(), new TypeToken<List<User>>() {
            }.getType());
            addOrganizationUsers(users, List.of(Constants.ROLE_ACCOUNT_ADMIN), organization, 
                Constants.BOOLEAN_FALSE, null);
            addOrganization(organization);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void createOU(OperatingUnitOrganizationDTO operatingUnitRequestDto) {
        validateAdminUsers(operatingUnitRequestDto.getUsers());
        Organization organization = new Organization(Constants.OPERATING_UNIT, operatingUnitRequestDto.getName(),
            operatingUnitRequestDto.getParentOrganizationId(), operatingUnitRequestDto.getParentOrganizationId());
        organization = addOrganization(organization);
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        OperatingUnitDTO operatingunitDto = modelMapper.map(operatingUnitRequestDto, OperatingUnitDTO.class);
        operatingunitDto.setTenantId(organization.getId());
        Operatingunit operatingunitResponse = adminApiInterface.createOperatingUnit(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), operatingunitDto);
        if (!Objects.isNull(operatingunitResponse)) {
            organization.setFormDataId(operatingunitResponse.getId());
            List<User> users = modelMapper.map(operatingUnitRequestDto.getUsers(), new TypeToken<List<User>>() {
            }.getType());
            addOrganizationUsers(users, List.of(Constants.ROLE_OPERATING_UNIT_ADMIN), organization,
                Constants.BOOLEAN_FALSE, null);
            addOrganization(organization);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void createSite(SiteOrganizationDTO siteRequestDto) {
        validateSiteUsers(siteRequestDto);
        Organization organization = new Organization(Constants.SITE, siteRequestDto.getName(),
            siteRequestDto.getParentOrganizationId(), siteRequestDto.getParentOrganizationId());
        organization = addOrganization(organization);
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        SiteDTO siteDto = modelMapper.map(siteRequestDto, SiteDTO.class);
        siteDto.setCulture(new Culture(siteRequestDto.getCultureId()));
        siteDto.setTenantId(organization.getId());
        Site siteResponse = adminApiInterface.createSite(CommonUtil.getAuthToken(),
            UserSelectedTenantContextHolder.get(), siteDto);
        if (!Objects.isNull(siteResponse)) {
            organization.setFormDataId(siteResponse.getId());
            Map<Long, Boolean> redRisks = new HashMap<>();
            siteRequestDto.getUsers().forEach(user -> {
                if (user.isRedRisk()) {
                    user.getRoles().add(new Role(null, Constants.ROLE_RED_RISK_USER));
                }
                redRisks.put(user.getId(), user.isRedRisk());
            });
            addOrganizationUsers(modelMapper.map(siteRequestDto.getUsers(), new TypeToken<List<User>>() {
            }.getType()), null, organization,
                Constants.BOOLEAN_TRUE, redRisks);
            addOrganization(organization);
        }
    }

    /**
     * <p>
     * To validate and add users under organization.
     * </p>
     *
     * @param organizationUsers
     * @param roles
     * @param organization
     * @param isSiteUser
     */
    private void addOrganizationUsers(List<User> organizationUsers, List<String> roles, Organization organization,
            Boolean isSiteUser, Map<Long, Boolean> redRisks) {
        if (Objects.isNull(organizationUsers) || organizationUsers.isEmpty()) {
            throw new DataNotAcceptableException(5000);
        }
        List<String> newUsernames = new ArrayList<>();
        Set<Long> existingUserIds = new HashSet<>();
        organizationUsers.stream().forEach(user -> {
            if (Objects.isNull(user.getId()) || Constants.ZERO == user.getId()) {
                newUsernames.add(user.getUsername().toLowerCase());
            } else {
                existingUserIds.add(user.getId());
            }
        });
        userService.validateUsers(newUsernames);
        Role role = null;
        if (Objects.equals(Constants.BOOLEAN_FALSE, isSiteUser)) {
            String roleName = roles.get(Constants.ZERO);
            if (!roleName.isEmpty()) {
                role = roleService.getRoleByName(roleName);
            }
        }
        Map<Long, User> existingUsers = !existingUserIds.isEmpty() ? userService.getUserByIds(existingUserIds)
                : new HashMap<>();
        addUsers(organizationUsers, organization, existingUsers, newUsernames, role, isSiteUser, redRisks);
        
    }
    
    /**
     * <p>
     * To add users under organization.
     * </p>
     *
     * @param organizationUsers
     * @param organization
     * @param existingUsers
     * @param newUsernames
     * @param role
     * @param isSiteUser
     */
    private void addUsers(List<User> organizationUsers, Organization organization, Map<Long, User> existingUsers,
        List<String> newUsernames, Role role, Boolean isSiteUser, Map<Long, Boolean> redRisks) {
        List<User> users = new ArrayList<>();
        Set<Role> siteUserRoles;
        for (User user : organizationUsers) {
            if (Objects.isNull(user.getId()) || Constants.ZERO == user.getId()) {
                user.setUsername(user.getUsername().toLowerCase());
                user.setTenantId(organization.getId());
                user.getOrganizations().add(organization);
                if (!Boolean.TRUE.equals(isSiteUser)) {
                    user.setRoles(Set.of(role));
                } else {
                    siteUserRoles = roleService.getRolesByName(user.getRoles().stream().map(Role::getName).toList());
                    user.setRoles(siteUserRoles);
                }
                users.add(user);
            } else {
                User existingUser = existingUsers.get(user.getId());
                userMapper.setExistingUser(user, existingUser, organization);
                if (Boolean.TRUE.equals(isSiteUser)) {
                    userService.redRiskUserUpdate(existingUser, redRisks.get(user.getId()));
                }
                users.add(existingUser);
            }
        }
        userService.addUsers(users, newUsernames);
    }

    /**
     * {@inheritDoc}
     */
    public User updateSiteUser(SiteUserDTO userDto) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(userDto.getTenantId());
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(5001);
        }
        return userService.updateOrganizationUser(modelMapper.map(userDto, User.class), Constants.BOOLEAN_TRUE,
                userDto.isRedRisk());
    }
    
    /**
     * {@inheritDoc}
     */
    public Organization getOrganizationByFormDataIdAndName(long formDataId, String formName) {
        return organizationRepository.findByFormDataIdAndFormNameAndIsDeleted(formDataId, formName, Constants.BOOLEAN_FALSE);
    }

    /**
     * <p>
     * The function validates a list of admin users by checking for duplicate usernames and calling a user service to
     * validate each user.
     * </p>
     *
     * @param users {@link List} A list of UserOrganizationDTO objects, which contain information about users in an organization.
     */
    private void validateAdminUsers(List<UserOrganizationDTO> users) {
        List<String> userNames = new ArrayList<>();
        users.forEach(user->{
            RequestDTO requestDto = new RequestDTO(user.getUsername());
            if (!userNames.isEmpty() && userNames.contains(user.getUsername())) {
                throw new DataConflictException(5008);
            }
            userNames.add(user.getUsername());
            userService.validateUser(requestDto);
        });
    }

    /**
     * <p>
     * The function validates a list of site users by checking for duplicate usernames and retrieving user information from
     * a user service.
     * </p>
     *
     * @param siteRequestDto {@link SiteOrganizationDTO} The `siteRequestDto` is an object of type `SiteOrganizationDTO`. It contains information about
     * a site organization, including a list of users associated with the organization.
     */
    private void validateSiteUsers(SiteOrganizationDTO siteRequestDto) {
        List<String> userNames = new ArrayList<>();
        Map<String, String> loggedUserRole = getLoggedUserDefaultRole();
        siteRequestDto.getUsers().forEach(user -> {
            List<String> roleNames = user.getRoles().stream().map(Role::getName).toList();
            getRoles(roleNames, loggedUserRole.get(Constants.LOGGED_USER_ROLE_NAME), Integer.parseInt(loggedUserRole.get(Constants.ROLE_LEVEL)));
            RequestDTO requestDto = new RequestDTO(user.getUsername(), siteRequestDto.getParentOrganizationId());
            if (!userNames.isEmpty() && userNames.contains(user.getUsername())) {
                throw new DataConflictException(5008);
            }
            userNames.add(user.getUsername());
            UserListDTO userListDTO = userService.validateUser(requestDto);
            if (Objects.nonNull(userListDTO)) {
                user.setId(userListDTO.getId());
                user.setRoles(userListDTO.getRoles().stream().map(role -> new ModelMapper().map(role, Role.class)).collect(Collectors.toSet()));
            }
        });
    }

    /**
     * <p>
     * The function retrieves the default role of the logged-in user and returns it as a map.
     * </p>
     *
     * @return {@link Map} A Map<String, String> is being returned.
     */
    private Map<String, String> getLoggedUserDefaultRole() {
        RoleDTO roleDTO = UserContextHolder.getUserDto().getDefaultRole();
        if (Objects.isNull(roleDTO) || Objects.isNull(roleDTO.getLevel())) {
            throw new DataNotFoundException(2002);
        }
        return Map.of(Constants.ROLE_LEVEL, roleDTO.getLevel(), Constants.LOGGED_USER_ROLE_NAME, roleDTO.getName());
    }

    /**
     * <p>
     * The function takes a list of role names, a logged user's role name, and a role level, and returns a set of roles
     * based on certain conditions.
     * </p>
     *
     * @param roleNames {@link List<String>} A list of role names that need to be retrieved.
     * @param loggedUserRoleName {@link String} The parameter "loggedUserRoleName" represents the name of the role that the user is
     * currently logged in as.
     * @param roleLevel {@link Integer} The roleLevel parameter is an Integer that represents the level of the role.
     * @return {@link Set<Role>} The method is returning a Set of Role objects.
     */
    private Set<Role> getRoles(List<String> roleNames, String loggedUserRoleName, Integer roleLevel) {
        Set<Role> roles = !roleNames.isEmpty() ? roleService.getRolesByName(roleNames) : new HashSet<>();
        if (roles.isEmpty()) {
            throw new BadRequestException(5009);
        }
        if (roles.stream().anyMatch(role -> Objects.nonNull(role.getLevel()) && (Integer.parseInt(role.getLevel()) <= roleLevel))
                && !(loggedUserRoleName.equals(Constants.ROLE_SUPER_ADMIN) && roleNames.contains(loggedUserRoleName))) {
            throw new SpiceValidation(20005);
        }
        return roles;
    }
}
