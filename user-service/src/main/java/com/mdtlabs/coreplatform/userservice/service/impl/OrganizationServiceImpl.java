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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.reflect.TypeToken;
import com.mdtlabs.coreplatform.common.Constants;
import com.mdtlabs.coreplatform.common.FieldConstants;
import com.mdtlabs.coreplatform.common.contexts.UserSelectedTenantContextHolder;
import com.mdtlabs.coreplatform.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.AccountWorkflowDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CommonRequestDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.CountryOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.OperatingUnitOrganizationDTO;
import com.mdtlabs.coreplatform.common.model.dto.spice.SiteDTO;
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

    /**
     * <p>
     * To add a new organization.
     * </p>
     *
     * @param organization
     * @return
     */
    private Organization addOrganization(Organization organization) {
        return organizationRepository.save(organization);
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
        List<Organization> childOrgs;
        List<Long> childOrgIds = new ArrayList<>();
        List<Long> childOrgIdsToDelete = new ArrayList<>();
        if (formName.equalsIgnoreCase(FieldConstants.COUNTRY)) {
            childOrgs = organizationRepository.findByParentOrganizationId(tenantId);
            childOrgIds = childOrgs.stream().map(account -> account.getId()).toList();
            childIds.put(Constants.ACCOUNT_IDS, childOrgIds);
            childOrgIdsToDelete.addAll(childOrgIds);
        }
        if (formName.equalsIgnoreCase(FieldConstants.COUNTRY) || formName.equalsIgnoreCase(Constants.ACCOUNT)) {
            if (formName.equalsIgnoreCase(Constants.ACCOUNT)) {
                childOrgs = organizationRepository.findByParentOrganizationId(tenantId);
            } else {
                childOrgs = organizationRepository.findByParentOrganizationIdIn(childOrgIds);
            }
            childOrgIds = childOrgs.stream().map(operatingUnit -> operatingUnit.getId()).toList();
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
            childOrgIds = childOrgs.stream().map(site -> site.getId()).toList();
            childIds.put(Constants.SITE_IDS, childOrgIds);
            childOrgIdsToDelete.addAll(childOrgIds);
        }
        return childIds;
    }

    /**
     * {@inheritDoc}
     */
    public User addAdminUsers(User user) {
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(user.getTenantId());
        if (Objects.isNull(organization)) {
            throw new DataNotFoundException(5001);
        }
        List<String> roleNames = user.getRoles().stream().map(Role::getName).toList();
        Set<Role> roles = !roleNames.isEmpty() ? roleService.getRolesByName(roleNames) : new HashSet<>();
        if (Objects.isNull(user.getId()) || Constants.ZERO == user.getId()) {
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
    @Transactional
    public void createCountry(CountryOrganizationDTO countryDto) {
        Organization organization = new Organization(Constants.COUNTRY, countryDto.getName(), null, null);
        validateOrganization(organization);
        organization = addOrganization(organization);
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        CountryDTO countryDTO = modelMapper.map(countryDto, CountryDTO.class);
        countryDTO.setTenantId(organization.getId());
        Country countryResponse = adminApiInterface
                .createCountry(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(), countryDTO).getBody();
        if (!Objects.isNull(countryResponse)) {
            organization.setFormDataId(countryResponse.getId());
            List<User> users = modelMapper.map(countryDto.getUsers(), new TypeToken<List<User>>() {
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
    @Transactional
    public void createAccount(AccountOrganizationDTO accountDto) {
        Organization organization = new Organization(Constants.ACCOUNT, accountDto.getName(),
                accountDto.getParentOrganizationId(), accountDto.getParentOrganizationId());
        validateOrganization(organization);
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
            addOrganizationUsers(users, List.of(Constants.ROLE_ACCOUNT_ADMIN), organization, Constants.BOOLEAN_FALSE);
            addOrganization(organization);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void createOU(OperatingUnitOrganizationDTO operatingUnitDto) {
        Organization organization = new Organization(Constants.OPERATING_UNIT, operatingUnitDto.getName(),
                operatingUnitDto.getParentOrganizationId(), operatingUnitDto.getParentOrganizationId());
        validateOrganization(organization);
        organization = addOrganization(organization);
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        OperatingUnitDTO operatingunitDTO = modelMapper.map(operatingUnitDto, OperatingUnitDTO.class);
        operatingunitDTO.setTenantId(organization.getId());
        Operatingunit operatingunitResponse = adminApiInterface.createOperatingUnit(CommonUtil.getAuthToken(),
                UserSelectedTenantContextHolder.get(), operatingunitDTO);
        if (!Objects.isNull(operatingunitResponse)) {
            organization.setFormDataId(operatingunitResponse.getId());
            List<User> users = modelMapper.map(operatingUnitDto.getUsers(), new TypeToken<List<User>>() {
            }.getType());
            addOrganizationUsers(users, List.of(Constants.ROLE_OPERATING_UNIT_ADMIN), organization,
                    Constants.BOOLEAN_FALSE);
            addOrganization(organization);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void createSite(SiteOrganizationDTO siteDto) {
        Organization organization = new Organization(Constants.SITE, siteDto.getName(),
                siteDto.getParentOrganizationId(), siteDto.getParentOrganizationId());
        validateOrganization(organization);
        organization = addOrganization(organization);
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);
        SiteDTO siteDTO = modelMapper.map(siteDto, SiteDTO.class);
        siteDTO.setCulture(new Culture(siteDto.getCultureId()));
        siteDTO.setTenantId(organization.getId());
        Site siteResponse = adminApiInterface.createSite(CommonUtil.getAuthToken(), UserSelectedTenantContextHolder.get(),
                siteDTO);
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
            Boolean isSiteUser) {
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
        addUsers(organizationUsers, organization, existingUsers, newUsernames, role, isSiteUser);
        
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
            List<String> newUsernames, Role role, Boolean isSiteUser) {
        List<User> users = new ArrayList<>();
        Set<Role> siteUserRoles;
        for (User user : organizationUsers) {
            if (Objects.isNull(user.getId()) || Constants.ZERO == user.getId()) {
                user.setUsername(user.getUsername().toLowerCase());
                user.setTenantId(organization.getId());
                user.getOrganizations().add(organization);
                if (!isSiteUser) {
                    user.setRoles(Set.of(role));
                } else {
                    siteUserRoles = roleService.getRolesByName(user.getRoles().stream().map(Role::getName).toList());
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
        return userService.updateOrganizationUser(modelMapper.map(userDto, User.class), Constants.BOOLEAN_TRUE,
                userDto.isRedRisk());
    }
    
    /**
     * {@inheritDoc}
     */
    public Organization getOrganizationByFormDataIdAndName(long formDataId, String formName) {
        return organizationRepository.findByFormDataIdAndFormNameAndIsDeleted(formDataId, formName, Constants.BOOLEAN_FALSE);
    }
}
