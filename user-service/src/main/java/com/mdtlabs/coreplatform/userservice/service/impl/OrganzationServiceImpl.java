package com.mdtlabs.coreplatform.userservice.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import javax.transaction.Transactional;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteUserDTO;
import com.mdtlabs.coreplatform.common.model.entity.Account;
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

/**
 * <p>
 * This service class contain all the business logic for organization module and
 * perform all the organization operation here.
 * </p>
 *
 * @author VigneshKumar created on Jun 30, 2022
 */
@Service
public class OrganzationServiceImpl implements OrganizationService {

    @Autowired
    private AdminApiInterface adminApiInterface;

    @Autowired
    private RoleService roleService;

    @Autowired
    private OrganizationRepository organizationRepository;
    
    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;


    private ModelMapper modelMapper = new ModelMapper();

    /**
     * {@inheritDoc}
     */
    public Organization addOrganization(Organization organization) {
        return organizationRepository.save(organization);
    }

    /**
     * {@inheritDoc}
     */
    public List<Organization> getAllOrganizations() {
        return organizationRepository.getAllOrganizations(Boolean.TRUE);
    }

    /**
     * {@inheritDoc}
     */
    public Organization updateOrganization(Organization organization) {
        Organization existingOrganization = organizationRepository.findByIdAndIsDeletedFalse(organization.getId());
        if (Objects.isNull(existingOrganization)) {
            throw new DataNotFoundException(23008);
        }
        modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        modelMapper.map(organization, existingOrganization);
        return organizationRepository.save(existingOrganization);
    }

    /**
     * {@inheritDoc}
     */
    @Modifying
    @Transactional
    public int deleteOrganizationById(long organizationId) {
        return organizationRepository.updateOrganizationStatusById(Boolean.FALSE, organizationId);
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
    public Organization getOrganizationByName(String name) {
        return organizationRepository.getOrganizationByName(name);
    }

    /**
     * {@inheritDoc}
     */
    public List<Long> getUserTenants(long userId) {
        // return organizationRepository.getUserTenants(userId);
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @org.springframework.transaction.annotation.Transactional
    public Organization createOrganization(OrganizationDTO organizationDto) {
        if (Objects.isNull(organizationDto)) {
            throw new BadRequestException(10000);
        }
        Organization existingOrganization = organizationRepository
                .findByNameIgnoreCaseAndIsDeletedFalse(organizationDto.getOrganization().getName());

        if (!Objects.isNull(existingOrganization)) {
            throw new DataConflictException(23007);
        }
        Organization organization = organizationDto.getOrganization();
        organization = organizationRepository.save(organization);
        List<User> validatedUsers = new ArrayList<>();
        List<User> users = new ArrayList<>();
        // validatedUsers = userService.validateUsers(organization.getParentOrganizationId(), organizationDto.getUsers());

        if (!Objects.isNull(validatedUsers) && !validatedUsers.isEmpty()) {
//			List<Long> userTenantsList = validatedUsers.stream().map(user -> user.getTenantId())
//				.collect(Collectors.toList());
//			validateParentOrganization(organization.getParentOrganizationId(), userTenantsList);
            users.addAll(validatedUsers);
        }

        for (User user : organizationDto.getUsers()) {
            if (Objects.isNull(user.getId()) || 0 == user.getId()) {
                users.add(user);
            }
        }

        String roleName = organizationDto.getRoles().get(0);
        Role role = null;
        if (!roleName.isEmpty()) {
            role = roleService.getRoleByName(roleName);
        }
        for (User user : users) {
            Set<Organization> userOrganizations = new HashSet<>();
            if (Objects.isNull(user.getOrganizations()) || user.getOrganizations().isEmpty()) {
                userOrganizations = Set.of(organization);
            } else {
                userOrganizations = user.getOrganizations();
                userOrganizations.add(organization);
            }
            user.setOrganizations(userOrganizations);
            user.setRoles(Set.of(role));
            userService.addUser(user);
        }
        return organization;
    }

    /**
     * {@inheritDoc}
     */
    public void validateParentOrganization(Long parentOrganizationId, User user) {
        List<Long> parentOrganizationIds = user.getOrganizations().stream().map(Organization::getParentOrganizationId).toList();
        if (!parentOrganizationIds.contains(parentOrganizationId)) {
            throw new DataNotAcceptableException(5002);
        }
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, List<Long>> getChildOrganizations(long tenantId, String formName) {
        Map<String, List<Long>> childIds = new HashMap<>();
        List<Organization> childOrgs = new ArrayList<>();
        List<Long> childOrgIds = new ArrayList<>();
        List<Long> childOrgIdsToDelete = new ArrayList<>();

        if (formName.equalsIgnoreCase("country")) {
            childOrgs = organizationRepository.findByParentOrganizationId(tenantId);
            childOrgIds = childOrgs.stream().map(account -> account.getId()).collect(Collectors.toList());
            childIds.put("accountIds", childOrgIds);
            childOrgIdsToDelete.addAll(childOrgIds);
        }
        if (formName.equalsIgnoreCase("country") || formName.equalsIgnoreCase("account")) {
            if (formName.equalsIgnoreCase("account")) {
                childOrgs = organizationRepository.findByParentOrganizationId(tenantId);
            } else {
                childOrgs = organizationRepository.findByParentOrganizationIdIn(childOrgIds);
            }
            childOrgIds = childOrgs.stream().map(operatingUnit -> operatingUnit.getId()).collect(Collectors.toList());
            childIds.put("operatingUnitIds", childOrgIds);
            childOrgIdsToDelete.addAll(childOrgIds);
        }
        if (formName.equalsIgnoreCase("country") || formName.equalsIgnoreCase("account")
                || formName.equalsIgnoreCase("operatingunit")) {

            if (formName.equalsIgnoreCase("operatingunit")) {
                childOrgs = organizationRepository.findByParentOrganizationId(tenantId);
            } else {
                childOrgs = organizationRepository.findByParentOrganizationIdIn(childOrgIds);
            }

            childOrgIds = childOrgs.stream().map(site -> site.getId()).collect(Collectors.toList());
            childIds.put("siteIds", childOrgIds);
            childOrgIdsToDelete.addAll(childOrgIds);
        }
        return childIds;
    }

    /**
     * {@inheritDoc}
     */
    public Set<Organization> getOrganizationsByIds(List<Long> organizationIds) {
        return organizationRepository.findByIsDeletedFalseAndIsActiveTrueAndIdIn(organizationIds);
    }

    /**
     * {@inheritDoc}
     */
    public User addAdminUsers(User user) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(user.getTenantId());
        List<String> roleNames = user.getRoles().stream().map(Role::getName).collect(Collectors.toList());
        Set<Role> roles = new HashSet<>();
        if (!roleNames.isEmpty()) {
            roles = roleService.getRolesByName(roleNames);
        }
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(5001);
        }
        if (Objects.isNull(user.getId()) || 0 == user.getId()) {
            user.getOrganizations().add(organization);
            user.setRoles(roles);
        } else {
            User existingUser = userService.getUserById(user.getId());
            userMapper.setExistingUser(user, existingUser, organization);
            Set<String> existingRoleNames = existingUser.getRoles().stream().map(Role::getName).collect(Collectors.toSet());
            roles.stream().forEach(
                role -> {
                    if (!existingRoleNames.contains(role.getName())) {
                        existingUser.getRoles().add(role);
                    }
                }
            );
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
    public void createCountry(CountryOrganizationDTO countryDTO) {
        Country countryResponse = null;
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        Organization organization = new Organization(Constants.COUNTRY, countryDTO.getName(), null, null);
        validateOrganization(organization);
        organization = addOrganization(organization);
        Country country = modelMapper.map(countryDTO, Country.class);
        country.setTenantId(organization.getId());
        countryResponse = adminApiInterface
                .createCountry(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), country).getBody();
        if (!Objects.isNull(countryResponse)) {
            organization.setFormDataId(countryResponse.getId());
            List<User> users = modelMapper.map(countryDTO.getUsers(), new TypeToken<List<User>>() {
            }.getType());

            for (User user : users) {
                user.setCountry(countryResponse);
            }
            addOrganizationUsers(users, List.of(Constants.ROLE_REGION_ADMIN), organization, Constants.BOOLEAN_FALSE);
            addOrganization(organization);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void createAccount(AccountOrganizationDTO accountDTO) {
        Account accountResponse = null;
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        Organization organization = new Organization(Constants.ACCOUNT, accountDTO.getName(),
                accountDTO.getParentOrganizationId(), null);
        validateOrganization(organization);
        organization = addOrganization(organization);
        AccountWorkflowDTO account = modelMapper.map(accountDTO, AccountWorkflowDTO.class);
        account.setTenantId(organization.getId());
        account.setClinicalWorkflow(accountDTO.getClinicalWorkflow());
        account.setCustomizedWorkflow(accountDTO.getCustomizedWorkflow());
        accountResponse = adminApiInterface.createAccount(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), account);

        if (!Objects.isNull(accountResponse)) {
            organization.setFormDataId(accountResponse.getId());
            List<User> users = modelMapper.map(accountDTO.getUsers(), new TypeToken<List<User>>() {
            }.getType());
            addOrganizationUsers(users, List.of(Constants.ROLE_ACCOUNT_ADMIN), organization, Constants.BOOLEAN_FALSE);
            addOrganization(organization);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void createOU(OperatingUnitOrganizationDTO operatingUnitDTO) {
        Operatingunit operatingunitResponse = null;
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        Organization organization = new Organization(Constants.OPERATING_UNIT, operatingUnitDTO.getName(),
                operatingUnitDTO.getParentOrganizationId(), operatingUnitDTO.getParentOrganizationId());
        validateOrganization(organization);
        organization = addOrganization(organization);
        Operatingunit operatingunit = modelMapper.map(operatingUnitDTO, Operatingunit.class);
        operatingunit.setTenantId(organization.getId());
        operatingunitResponse = adminApiInterface.createOperatingUnit(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), operatingunit);
        if (!Objects.isNull(operatingunitResponse)) {
            organization.setFormDataId(operatingunitResponse.getId());
            List<User> users = modelMapper.map(operatingUnitDTO.getUsers(), new TypeToken<List<User>>() {
            }.getType());
            addOrganizationUsers(users, List.of(Constants.ROLE_OPERATING_UNIT_ADMIN), organization,
                    Constants.BOOLEAN_FALSE);
            addOrganization(organization);
        }
    }

    /**
     * {@inheritDoc}
     */
    public void createSite(SiteOrganizationDTO siteDto) {
        Site siteResponse = null;
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        Organization organization = new Organization(Constants.SITE, siteDto.getName(),
                siteDto.getParentOrganizationId(), siteDto.getParentOrganizationId());
        validateOrganization(organization);
        organization = addOrganization(organization);
        Site site = modelMapper.map(siteDto, Site.class);
        site.setCulture(new Culture(siteDto.getCultureId()));
        site.setTenantId(organization.getId());
        siteResponse = adminApiInterface.createSite(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                site);
        if (!Objects.isNull(siteResponse)) {
            organization.setFormDataId(siteResponse.getId());
            addOrganizationUsers(siteDto.getUsers(), List.of(Constants.ROLE_OPERATING_UNIT_ADMIN), organization,
                    Constants.BOOLEAN_TRUE);
            addOrganization(organization);
        }
    }

    /**
     * {@inheritDoc}
     */
    private void validateOrganization(Organization organization) {
        if (Objects.isNull(organization)) {
            throw new BadRequestException(10000);
        }
        Organization existingOrganization = organizationRepository
                .findByNameIgnoreCaseAndIsDeletedFalse(organization.getName().strip());

        if (!Objects.isNull(existingOrganization)) {
            throw new DataConflictException(4014);
        }
    }

    /**
     * {@inheritDoc}
     */
    @org.springframework.transaction.annotation.Transactional
    public void addOrganizationUsers(List<User> organizationUsers, List<String> roles, Organization organization,
            Boolean isSiteUser) {
        if (Objects.isNull(organizationUsers) || organizationUsers.isEmpty()) {
            throw new DataNotAcceptableException(5000);
        }
        List<String> newUsernames = new ArrayList<>();
        Set<Long> existingUserIds = new HashSet<>();
        Set<Role> siteUserRoles = new HashSet<>();
        organizationUsers.stream().forEach(
            user -> {            
                if (Objects.isNull(user.getId()) || 0 == user.getId()) {
                    newUsernames.add(user.getUsername().toLowerCase());
                } else {
                    existingUserIds.add(user.getId());
                }
            }
        );
        userService.validateUsers(newUsernames);
        Map<Long, User> existingUsers = new HashMap<>();
        if (!existingUserIds.isEmpty()) {
            existingUsers = userService.getUserByIds(existingUserIds);
        }
        Role role = null;
        if (!isSiteUser) {
            String roleName = roles.get(0);
            if (!roleName.isEmpty()) {
                role = roleService.getRoleByName(roleName);
            }
        }
        List<User> users = new ArrayList<>();
        for (User user : organizationUsers) {
            if (Objects.isNull(user.getId()) || 0 == user.getId()) {
                user.setUsername(user.getUsername().toLowerCase());
                user.setTenantId(organization.getId());
                user.getOrganizations().add(organization);
                if (!isSiteUser) {
                    user.setRoles(Set.of(role));
                } else {
                    siteUserRoles = roleService
                            .getRolesByName(user.getRoles().stream().map(Role::getName).collect(Collectors.toList()));
                    user.setRoles(siteUserRoles);
                }
                users.add(user);
            } else {
                User existingUser = existingUsers.get(user.getId());
                userMapper.setExistingUser(user, existingUser, organization);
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
        User user = new User();
        if (!Objects.isNull(userDto)) {
            user = modelMapper.map(userDto, User.class);
        }
        user = userService.updateOrganizationUser(user, Constants.BOOLEAN_TRUE, userDto.isRedRisk());
        return user;
    }
}
