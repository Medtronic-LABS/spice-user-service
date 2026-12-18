package com.mdtlabs.coreplatform.userservice.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mdtlabs.coreplatform.commonservice.common.CommonUtil;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.exception.BadRequestException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataConflictException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotAcceptableException;
import com.mdtlabs.coreplatform.commonservice.common.exception.PartiallyCompletedException;
import com.mdtlabs.coreplatform.commonservice.common.exception.DataNotFoundException;
import com.mdtlabs.coreplatform.commonservice.common.exception.ForbiddenException;
import com.mdtlabs.coreplatform.commonservice.common.exception.SpiceValidation;
import com.mdtlabs.coreplatform.commonservice.common.geoscope.GeoScopeResolver;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ChiefdomRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.CountryRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.DistrictRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.HealthFacilityRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.OrganizationDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SupersetDeleteRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SupersetLoginRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SupersetUserRequestDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.BaseEntity;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Branch;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Chiefdom;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.District;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.HealthFacility;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.UserSupervisor;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.SkProgramOrganizer;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Village;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UpdateDisplayValuesRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.util.StringUtil;
import com.mdtlabs.coreplatform.commonservice.common.SuccessMessage;
import com.mdtlabs.coreplatform.userservice.apiinterface.AdminServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.FhirServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.SupersetUserURIInterface;
import com.mdtlabs.coreplatform.userservice.mapper.UserMapper;
import com.mdtlabs.coreplatform.userservice.model.HealthFacilityAndUserRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.KormiWithShebikasRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UserWithSSRequestDTO;
import com.mdtlabs.coreplatform.userservice.repository.BranchRepository;
import com.mdtlabs.coreplatform.userservice.repository.HealthFacilityRepository;
import com.mdtlabs.coreplatform.userservice.repository.OrganizationRepository;
import com.mdtlabs.coreplatform.userservice.repository.UserRepository;
import com.mdtlabs.coreplatform.userservice.util.UserNormalizationUtil;
import com.mdtlabs.coreplatform.userservice.util.UserTransactionExecutor;
import com.mdtlabs.coreplatform.userservice.util.UserTransactionExecutor.Association;
import com.mdtlabs.coreplatform.userservice.repository.UserSupervisorRepository;
import com.mdtlabs.coreplatform.userservice.repository.SkProgramOrganizerRepository;
import com.mdtlabs.coreplatform.userservice.repository.VillageRepository;
import com.mdtlabs.coreplatform.userservice.service.OrganizationService;
import com.mdtlabs.coreplatform.userservice.service.RoleService;
import com.mdtlabs.coreplatform.userservice.service.UserService;
import com.mdtlabs.coreplatform.userservice.service.geoscope.GeoScopeService;
import com.mdtlabs.coreplatform.userservice.service.geoscope.MultiDistrictAdminUserPolicy;
import com.mdtlabs.coreplatform.userservice.util.GeoEnrichmentUtil;
import com.mdtlabs.coreplatform.userservice.util.LogSanitizer;

/**
 * <p>
 * This service class contain all the business logic for organization module and
 * perform all the organization operation here.
 * </p>
 *
 * @author Karthick Murugesan created on Jan 11, 2024
 */
@Service
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final UserService userService;
    private final AdminServiceApiInterface adminServiceApiInterface;
    private final RoleService roleService;
    private final UserMapper userMapper;
    private final VillageRepository villageRepository;
    private final UserSupervisorRepository userSupervisorRepository;
    private final SkProgramOrganizerRepository skProgramOrganizerRepository;
    private final UserRepository userRepository;
    private final RedisTemplate<String, Map<Long, List<Long>>> redisTemplate;
    private final FhirServiceApiInterface fhirServiceApiInterface;
    private final SupersetUserURIInterface supersetUserURIInterface;
    private final GeoEnrichmentUtil geoEnrichmentUtil;
    private final GeoScopeService geoScopeService;
    private final ModelMapper modelMapper = new ModelMapper();
    private final HealthFacilityRepository healthFacilityRepository;
    private final UserTransactionExecutor userTransactionExecutor;
    private final BranchRepository branchRepository;
    private final MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy;

    /**
     * Roles permitted to delete a user. See {@link #assertCallerCanDeleteUsers()}.
     */
    private static final List<String> USER_DELETE_ROLES =
            List.of(Constants.ROLE_SUPER_ADMIN, Constants.ROLE_SUPER_USER);

    private static final Map<String, Set<String>> ROLE_FACILITY_TYPE_MAPPING = Map.of(
        Constants.ROLE_NURSE,
        Set.of(
                Constants.UPAZILA_HEALTH_COMPLEX,
                Constants.GENERAL_HOSPITAL
        ),
        Constants.ROLE_CHCP,
        Set.of(Constants.COMMUNITY_CLINIC)
    );

    public OrganizationServiceImpl(OrganizationRepository organizationRepository, UserService userService,
            AdminServiceApiInterface adminServiceApiInterface, RoleService roleService,
            UserMapper userMapper, VillageRepository villageRepository,
            UserSupervisorRepository userSupervisorRepository, UserRepository userRepository,
            RedisTemplate<String, Map<Long, List<Long>>> redisTemplate, FhirServiceApiInterface fhirServiceApiInterface,
            SupersetUserURIInterface supersetUserURIInterface, GeoEnrichmentUtil geoEnrichmentUtil,
            GeoScopeService geoScopeService, HealthFacilityRepository healthFacilityRepository,
            SkProgramOrganizerRepository skProgramOrganizerRepository,
            UserTransactionExecutor userTransactionExecutor, BranchRepository branchRepository,
            MultiDistrictAdminUserPolicy multiDistrictAdminUserPolicy) {
        this.organizationRepository = organizationRepository;
        this.userService = userService;
        this.adminServiceApiInterface = adminServiceApiInterface;
        this.roleService = roleService;
        this.userMapper = userMapper;
        this.villageRepository = villageRepository;
        this.userSupervisorRepository = userSupervisorRepository;
        this.userRepository = userRepository;
        this.redisTemplate = redisTemplate;
        this.fhirServiceApiInterface = fhirServiceApiInterface;
        this.supersetUserURIInterface = supersetUserURIInterface;
        this.geoEnrichmentUtil = geoEnrichmentUtil;
        this.geoScopeService = geoScopeService;
        this.healthFacilityRepository = healthFacilityRepository;
        this.skProgramOrganizerRepository = skProgramOrganizerRepository;
        this.userTransactionExecutor = userTransactionExecutor;
        this.branchRepository = branchRepository;
        this.multiDistrictAdminUserPolicy = multiDistrictAdminUserPolicy;
    }

    @Value("${app.superset-login-username:}")
    private String supersetUsername;

    @Value("${app.superset-login-password:}")
    private String supersetPassword;

    @Value("${superset-enable}")
    private Boolean supersetEnable;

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
        this.modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        this.modelMapper.map(organiation, updatingOrg);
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
        Organization org = organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(name, formName,
                false, true);
        if (!Objects.isNull(org)) {
            throw new DataConflictException(1002, name);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isFacilityNameUnique(String name, Long excludeTenantId) {
        String trimmedName = name != null ? name.trim() : null;
        if (trimmedName == null || trimmedName.isEmpty()) {
            throw new DataNotAcceptableException(1003);
        }
        Organization org = organizationRepository.findByNameIgnoreCaseAndFormNameAndIsDeletedAndIsActive(trimmedName,
                Constants.FORM_NAME_HEALTH_FACILITY, false, true);
        if (org == null) {
            return true;
        }
        return excludeTenantId != null && org.getId().equals(excludeTenantId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isPostalCodeUnique(String postalCode, Long excludeTenantId) {
        String trimmedPostalCode = postalCode != null ? postalCode.trim() : null;
        if (trimmedPostalCode == null || trimmedPostalCode.isEmpty()) {
            throw new DataNotAcceptableException(1003);
        }
        if (UserContextHolder.getUserDto() == null) {
            throw new DataNotAcceptableException(1003);
        }
        return Boolean.TRUE.equals(adminServiceApiInterface.checkPostalCodeUnique(CommonUtil.getAuthToken(),
                CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(),
                trimmedPostalCode,
                excludeTenantId));
    }

    /**
     * {@inheritDoc}
     */
    public HealthFacility createHealthFacility(HealthFacilityAndUserRequestDTO request) {
        assertCallerCanModifyHealthFacility();
        Logger.logInfo(String.format("[createHealthFacility] Starting: name=%s, parentTenantId=%s",
                request.getName(), request.getParentTenantId()));
        List<UserWithSSRequestDTO> flatUsers = validateAndFlattenUsers(request);
        CreateHFResult hfResult = createOrganizationAndHealthFacility(request);
        UserBuildResult userResult = buildUsersAndMaps(flatUsers, hfResult.organization);
        applyFhirIdsToUsers(userResult.users, hfResult.fhirResponse);
        List<User> createdUsers = persistUsersAndSupervisors(userResult, hfResult.organization);
        createShasthyaShebikasForKormis(flatUsers, createdUsers, hfResult.organization);
        addLinkedPeerSupervisorsIfAny(request, hfResult.organization);
        Logger.logInfo(String.format("[createHealthFacility] Completed successfully: healthFacilityId=%s", hfResult.healthFacility.getId()));
        return hfResult.healthFacility;
    }

    private List<UserWithSSRequestDTO> validateAndFlattenUsers(HealthFacilityAndUserRequestDTO request) {
        if (request.getName() != null && !request.getName().isBlank()) {
            validateOrganization(request.getName(), Constants.FORM_NAME_HEALTH_FACILITY);
        }
        Long districtId = request.getDistrict() != null ? request.getDistrict().getId() : null;
        Long chiefdomId = request.getChiefdom() != null ? request.getChiefdom().getId() : null;
        geoScopeService.assertDistrictAndChiefdomAccessible(districtId, chiefdomId);
        Logger.logInfo("[createHealthFacility] Validating health facility via admin API");
        adminServiceApiInterface.verifyHealthFacility(CommonUtil.getAuthToken(),
                CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(),
                request.getHealthFacility());
        List<UserWithSSRequestDTO> flatUsers = flattenUserWithSSList(request.getUsers());
        if (Objects.nonNull(flatUsers) && !flatUsers.isEmpty()) {
            request.setUsers(flatUsers);
            userService.validateUsers(flatUsers.stream().map(UserWithSSRequestDTO::getUser).filter(Objects::nonNull).toList());
        }
        return flatUsers;
    }

    private CreateHFResult createOrganizationAndHealthFacility(HealthFacilityAndUserRequestDTO request) {
        Logger.logInfo("[createHealthFacility] Creating organization record");
        Organization organization = new Organization(Constants.FORM_NAME_HEALTH_FACILITY, request.getName(),
                request.getParentTenantId());
        organization = createOrganization(organization);
        request.setTenantId(organization.getId());
        Logger.logInfo(String.format("[createHealthFacility] Organization created: id=%s", organization.getId()));
        Logger.logInfo("[createHealthFacility] Creating organization in FHIR");
        HealthFacilityRequestDTO fhirResponse = fhirServiceApiInterface.createOrganization(CommonUtil.getAuthToken(),
                CommonUtil.getAuthCookie(),
                CommonUtil.getClient(), request.getHealthFacility());
        request.setFhirId(fhirResponse.getFhirId());
        Logger.logInfo("[createHealthFacility] Creating health facility via admin API");
        HealthFacility healthFacility = adminServiceApiInterface.createHealthFacility(CommonUtil.getAuthToken(),
                CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(),
                request.getHealthFacility()).getBody();
        request.setId(healthFacility.getId());
        organization.setFormDataId(healthFacility.getId());
        organization = createOrganization(organization);
        Logger.logInfo(String.format("[createHealthFacility] Health facility created: id=%s", healthFacility.getId()));
        return new CreateHFResult(organization, healthFacility, fhirResponse);
    }

    private UserBuildResult buildUsersAndMaps(List<UserWithSSRequestDTO> flatUsers, Organization organization) {
        List<User> users = new ArrayList<>();
        List<UserRequestDTO> existingUser = new ArrayList<>();
        List<Long> existingUserIds = new ArrayList<>();
        Map<String, Long> usernameSupervisorMap = new HashMap<>();
        List<UserSupervisor> userSupervisors = new ArrayList<>();
        if (Objects.isNull(flatUsers) || flatUsers.isEmpty()) {
            return new UserBuildResult(users, existingUserIds, usernameSupervisorMap);
        }
        List<Long> roleIds = new ArrayList<>();
        flatUsers.forEach(userWithSS -> {
            if (userWithSS.getUser() != null && userWithSS.getUser().getRoleIds() != null) {
                roleIds.addAll(userWithSS.getUser().getRoleIds());
            }
        });
        Map<Long, Role> rolesMap = roleService.getRoleMap(roleIds);
        for (UserWithSSRequestDTO userWithSS : flatUsers) {
            UserRequestDTO userRequestDTO = userWithSS.getUser();
            if (userRequestDTO == null) {
                continue;
            }
            if (Objects.isNull(userRequestDTO.getId())) {
                List<Long> rids = userRequestDTO.getRoleIds() != null ? userRequestDTO.getRoleIds() : List.of();
                User user = mapUser(userRequestDTO,
                        organization,
                        rids.stream().map(rolesMap::get).filter(Objects::nonNull).collect(Collectors.toSet()));
                populateOrganizationsFromRequestIds(userRequestDTO, user::setInsightUserOrganization,
                        user::setReportUserOrganization);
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
        return new UserBuildResult(users, existingUserIds, usernameSupervisorMap);
    }

    private void applyFhirIdsToUsers(List<User> users, HealthFacilityRequestDTO fhirResponse) {
        Map<String, String> userFhirIdMap = new HashMap<>();
        List<UserRequestDTO> fhirUsers = (fhirResponse.getUsers() != null) ? fhirResponse.getUsers() : List.of();
        for (UserRequestDTO userRequestDTO : fhirUsers) {
            if (userRequestDTO.getUsername() != null) {
                userFhirIdMap.put(userRequestDTO.getUsername(), userRequestDTO.getFhirId());
            }
        }
        for (User user : users) {
            user.setFhirId(userFhirIdMap.get(user.getUsername()));
        }
    }

    private List<User> persistUsersAndSupervisors(UserBuildResult userResult, Organization organization) {
        List<User> users = userResult.users;
        List<Long> existingUserIds = userResult.existingUserIds;
        Map<String, Long> usernameSupervisorMap = userResult.usernameSupervisorMap;
        Logger.logInfo(String.format("[createHealthFacility] Creating users: count=%d (existingIds=%d)",
                users.size(), existingUserIds.size()));
        users = userService.createUsers(users, existingUserIds);
        Logger.logInfo(String.format("[createHealthFacility] Users created: count=%d", users.size()));
        List<UserSupervisor> userSupervisors = new ArrayList<>();
        for (User user : users) {
            if (!existingUserIds.contains(user.getId())
                    && !Objects.isNull(usernameSupervisorMap.get(user.getUsername()))) {
                userSupervisors.add(new UserSupervisor(user.getId(), usernameSupervisorMap.get(user.getUsername())));
            }
            applySupersetInsightsIfEnabled(user, user.getRoles(), true);
        }
        if (!userSupervisors.isEmpty()) {
            userSupervisorRepository.saveAll(userSupervisors);
        }
        return users;
    }

    private void createShasthyaShebikasForKormis(List<UserWithSSRequestDTO> flatUsers, List<User> users,
            Organization organization) {
        if (Objects.isNull(flatUsers) || flatUsers.isEmpty()) {
            return;
        }
        long ssRequestCount = flatUsers.stream()
                .filter(u -> u.getShasthyaShebikas() != null && !u.getShasthyaShebikas().isEmpty())
                .count();
        Logger.logInfo(String.format("[createHealthFacility] Shasthya Shebika phase: %d Kormi(s) with shebikas to create", ssRequestCount));
        Map<String, User> usernameToUser = users.stream()
                .collect(Collectors.toMap(u -> UserNormalizationUtil.normalizeToLowerCase(u.getUsername()), u -> u, (a, b) -> a));
        for (UserWithSSRequestDTO userWithSS : flatUsers) {
            createShasthyaShebikasForOneKormi(userWithSS, usernameToUser, organization);
        }
    }

    private void createShasthyaShebikasForOneKormi(UserWithSSRequestDTO userWithSS, Map<String, User> usernameToUser,
            Organization organization) {
        if (userWithSS.getShasthyaShebikas() == null || userWithSS.getShasthyaShebikas().isEmpty()) {
            return;
        }
        UserRequestDTO kormiRequestDto = userWithSS.getUser();
        if (kormiRequestDto == null) {
            return;
        }
        String kormiUsername = kormiRequestDto.getUsername();
        User createdUser = usernameToUser.get(UserNormalizationUtil.normalizeToLowerCase(kormiUsername));
        if (createdUser == null) {
            // counts only: the Kormi username and the map keys (every username in the batch) are never logged
            Logger.logError(String.format("[createHealthFacility] Shasthya Shebika skipped: Kormi not found in created users (createdUsers=%d, shebikaCount=%d)",
                    usernameToUser.size(), userWithSS.getShasthyaShebikas().size()));
            return;
        }
        try {
            UserRequestDTO kormiForAdmin = this.modelMapper.map(kormiRequestDto, UserRequestDTO.class);
            kormiForAdmin.setId(createdUser.getId());
            kormiForAdmin.setTenantId(organization.getId());
            KormiWithShebikasRequestDTO kormiRequest = new KormiWithShebikasRequestDTO();
            kormiRequest.setShasthyaKormi(kormiForAdmin);
            kormiRequest.setShasthyaShebikas(userWithSS.getShasthyaShebikas());
            Logger.logInfo(String.format("[createHealthFacility] Creating Shasthya Shebikas for Kormi userId=%s, shebikaCount=%d",
                    createdUser.getId(), userWithSS.getShasthyaShebikas().size()));
            adminServiceApiInterface.createOrUpdateKormiWithShebikas(
                    CommonUtil.getAuthToken(),
                    CommonUtil.getAuthCookie(),
                    UserContextHolder.getUserDto().getClient(),
                    kormiRequest);
            Logger.logInfo(String.format("[createHealthFacility] Shasthya Shebika creation succeeded for Kormi userId=%s, shebikaCount=%d",
                    createdUser.getId(), userWithSS.getShasthyaShebikas().size()));
        } catch (RuntimeException e) {
            // sanitised cause: never the Kormi username/email/phone or the admin-service response body
            Logger.logError(String.format("[createHealthFacility] Shasthya Shebika creation failed for Kormi userId=%s, error=%s",
                    createdUser.getId(), LogSanitizer.safeCause(e, kormiUsername, kormiRequestDto.getEmail(),
                            kormiRequestDto.getPhoneNumber())));
            // returned verbatim as the HTTP 400 body (error code 21011 = "{0}"), so it stays generic
            throw new PartiallyCompletedException(21011,
                    "Partially completed: Health facility and users were created, but Shasthya Shebika creation failed.");
        }
    }

    private void addLinkedPeerSupervisorsIfAny(HealthFacilityAndUserRequestDTO request, Organization organization) {
        if (Objects.isNull(request.getLinkedSupervisorIds()) || request.getLinkedSupervisorIds().isEmpty()) {
            return;
        }
        Logger.logInfo("[createHealthFacility] Adding linked peer supervisors");
        userService.addPeerSupervisors(request.getLinkedSupervisorIds(), organization);
    }

    private static final class CreateHFResult {
        final Organization organization;
        final HealthFacility healthFacility;
        final HealthFacilityRequestDTO fhirResponse;

        CreateHFResult(Organization organization, HealthFacility healthFacility, HealthFacilityRequestDTO fhirResponse) {
            this.organization = organization;
            this.healthFacility = healthFacility;
            this.fhirResponse = fhirResponse;
        }
    }

    private static final class UserBuildResult {
        final List<User> users;
        final List<Long> existingUserIds;
        final Map<String, Long> usernameSupervisorMap;

        UserBuildResult(List<User> users, List<Long> existingUserIds, Map<String, Long> usernameSupervisorMap) {
            this.users = users;
            this.existingUserIds = existingUserIds;
            this.usernameSupervisorMap = usernameSupervisorMap;
        }
    }

    /**
     * Flattens a list of UserWithSSRequestDTO so that any element with a non-empty nested
     * {@code users} array is replaced by those inner users. Supports the payload shape where
     * clients send one wrapper per group with a nested "users" array containing the actual user(s).
     *
     * @param users the list from the request (may be null)
     * @return flattened list, or empty list if input is null
     */
    private List<UserWithSSRequestDTO> flattenUserWithSSList(List<UserWithSSRequestDTO> users) {
        if (users == null || users.isEmpty()) {
            return List.of();
        }
        List<UserWithSSRequestDTO> result = new ArrayList<>();
        for (UserWithSSRequestDTO item : users) {
            if (item.getUsers() != null && !item.getUsers().isEmpty()) {
                result.addAll(flattenUserWithSSList(item.getUsers()));
            } else {
                result.add(item);
            }
        }
        return result;
    }

    /**
     * {@inheritDoc}
     */
    public Country updateCountryDisplayValues(UpdateDisplayValuesRequestDTO request) {
        ResponseEntity<SuccessMessage<Country>> response = adminServiceApiInterface.updateCountryDisplayValues(
                CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(), request);

        if (Objects.nonNull(response) && Objects.nonNull(response.getBody()) 
            && Objects.nonNull(response.getBody().getEntity())) {
            Object entity =     response.getBody().getEntity();
            return this.modelMapper.map(entity, Country.class);
        }
        throw new DataNotFoundException(1001);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public Country createRegion(CountryRequestDTO request) {
        validateOrganization(request.getName(), Constants.FORM_NAME_COUNTRY);
        List<Long> roleIds = new ArrayList<>();
        request.getUsers().forEach(user -> {
            if (Objects.nonNull(user.getRoleIds()) && !user.getRoleIds().isEmpty()) {
                roleIds.addAll(user.getRoleIds());
            }
        });
        Map<Long, Role> rolesMap = roleService.getRoleMap(roleIds);
        userService.validateUsers(request.getUsers());
        Organization organization = new Organization(Constants.FORM_NAME_COUNTRY, request.getName(),
                request.getTenantId());
        organization.setSequence(Constants.LONG_ZERO);
        organization = createOrganization(organization);
        request.setTenantId(organization.getId());
        Country country = adminServiceApiInterface.createCountry(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(), request).getBody();
        organization.setFormDataId(country.getId());
        organization = createOrganization(organization);
        request.getUsers().forEach(user -> user.setCountry(country));
        List<User> users = mapUsers(request.getUsers(), organization, rolesMap);
        userService.createUsers(users);
        return country;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public UserResponseDTO addAdmin(UserRequestDTO request) {
        return addAdminUser(request, true);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public UserResponseDTO addAdmin(UserRequestDTO request, boolean includeShasthyaShebikas) {
        return addAdminUser(request, includeShasthyaShebikas);
    }

    private UserResponseDTO addAdminUser(UserRequestDTO request, boolean includeShasthyaShebikas) {
        geoScopeService.assertUserRequestInScope(request);
        Set<Role> roles = roleService.getRolesByIds(request.getRoleIds());
        multiDistrictAdminUserPolicy.assertRolesAssignable(roles, request.getId());
        if (!isRoleAllowedForFacilityType(roles, request.getTenantId())) {
            throw new BadRequestException(21011, "Selected role is not permitted for the associated health facility type");
        }
        validateDistrictScopedGeoAssignments(request, roles);
        if (hasOnlyGlobalAdminRoles(roles)) {
            populateOrganizationsFromRequestIds(request, request::setInsightUserOrganization,
                request::setReportUserOrganization);
            return addSuperAdmin(request, roles);
        }
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId());
        populateVillagesFromRequest(request);
        validateProgramOrganizerGeoAssignments(request, roles);
        User user = null;

        if (!Objects.isNull(request.getId())) {
            user = mapExistingUser(request, organization, roles, false);
        } else {
            user = mapUser(request, organization, roles);
            assignFhirIdFromCreateUser(user, request);
        }
        if (Objects.nonNull(request.getCommunityUnitId())) {
            user.setCommunityUnitId(request.getCommunityUnitId());
        }

        populateOrganizationsFromRequestIds(request, user::setInsightUserOrganization, user::setReportUserOrganization);
        user = userService.createUser(user, Objects.isNull(request.getId()));
        ensureProgramOrganizerOrganizations(user, request, roles);
        List<String> roleNames = roles.stream().map(Role::getName).toList();

        if (Objects.isNull(request.getSupervisorId()) && roleNames.contains(Constants.ROLE_CHP)
                && roleNames.contains(Constants.ROLE_COMMUNITY_HEALTH_ASSISTANT)) {
            request.setSupervisorId(user.getId());
        }

        if (!Objects.isNull(request.getSupervisorId())) {
            User supervisor = userService.getUserById(request.getSupervisorId());
            supervisor.getOrganizations().add(organization);
            userService.saveUser(supervisor);
            if (Objects.isNull(request.getId())) {
                UserSupervisor userSupervisor = new UserSupervisor(user.getId(), request.getSupervisorId());
                userSupervisorRepository.save(userSupervisor);
            } else {
                updateSupervisorForUser(user.getId(), request.getSupervisorId());
            }
        }
        syncShasthyaKormisForProgramOrganizer(request, user, roles, false);
        syncProgramOrganizerForShasthyaKormi(request, user, roles);
        applySupersetInsightsIfEnabled(user, roles, true);
        syncUserGeoMappings(request, user.getId());
        return getEnrichedUserDetailsOrEmpty(user.getId(), includeShasthyaShebikas);
    }

    /**
     * <p>
     * Adds a super admin user to the system.
     * This method maps the provided UserRequestDTO to a User entity, assigns the
     * specified roles,
     * and sets the user's suite access based on these roles. It then persists the
     * new super admin user to the database.
     * A UserResponseDTO is returned, but it is not populated with the created
     * user's details in this implementation.
     * </p>
     *
     * @param request The UserRequestDTO object containing the data for the new
     *                user.
     * @param roles   The set of roles to be assigned to the new super admin user.
     * @return UserResponseDTO An empty UserResponseDTO object.
     */
    private UserResponseDTO addSuperAdmin(UserRequestDTO request, Set<Role> roles) {
        User user = mapUser(request, null, roles);
        assignFhirIdFromCreateUser(user, request);
        setUserRoleAndSuiteAccess(user, null, roles);
        userService.createUser(user, Boolean.TRUE);
        applySupersetInsightsIfEnabled(user, roles, true);
        return new UserResponseDTO();
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public UserResponseDTO updateAdmin(UserRequestDTO request) {
        return updateAdminUser(request, true);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public UserResponseDTO updateAdmin(UserRequestDTO request, boolean includeShasthyaShebikas) {
        return updateAdminUser(request, includeShasthyaShebikas);
    }

    private UserResponseDTO updateAdminUser(UserRequestDTO request, boolean includeShasthyaShebikas) {
//        if (Objects.nonNull(request.getUserUnitId()) && ! userService.validateUserUnitId(request) ) {
//            throw new BadRequestException(3002);
//        }
        geoScopeService.assertUserRequestInScope(request);
        Set<Role> roles = roleService.getRolesByIds(request.getRoleIds());
        multiDistrictAdminUserPolicy.assertRolesAssignable(roles, request.getId());
        if(!isRoleAllowedForFacilityType(roles, request.getTenantId())) {
            throw new BadRequestException(21011, "Selected role is not permitted for the associated health facility type");
        }
        validateDistrictScopedGeoAssignments(request, roles);
        if (hasOnlyGlobalAdminRoles(roles)) {
            populateOrganizationsFromRequestIds(request, request::setInsightUserOrganization,
                    request::setReportUserOrganization);
            return updateSuperAdmin(request, roles);
        }
        Organization organization = organizationRepository.findByIdAndIsDeletedFalse(request.getTenantId());
        populateVillagesFromRequest(request);
        validateProgramOrganizerGeoAssignments(request, roles);
        User existingUser = userService.getUserByIdNotDeleted(request.getId());
        User user = mapExistingUser(request, organization, roles, !existingUser.getOrganizations().isEmpty());
        // Handle username change with normalization and uniqueness guarantee
        if (Objects.nonNull(request.getUsername())) {
            String normalizedNewUsername = UserNormalizationUtil.normalizeToLowerCase(request.getUsername());
            String currentUsername = existingUser.getUsername();
            String normalizedCurrentUsername = UserNormalizationUtil.normalizeToLowerCase(currentUsername);
            if (!Objects.equals(normalizedNewUsername, normalizedCurrentUsername)) {
                User userWithSameUsername = userRepository.findByUsernameIgnoreCaseAndIsDeletedFalse(normalizedNewUsername);
                if (userWithSameUsername != null && !Objects.equals(userWithSameUsername.getId(), existingUser.getId())) {
                    // 2002 is already used for duplicate username/email/phone validation in user creation
                    throw new SpiceValidation(2002);
                }
                existingUser.setUsername(normalizedNewUsername);
                request.setUsername(normalizedNewUsername);
            }
        }
        populateOrganizationsFromRequestIds(request, user::setInsightUserOrganization, user::setReportUserOrganization);
        applySupersetInsightsIfEnabled(user, roles, false);
        if (!Objects.isNull(request.getSupervisorId())) {
            User supervisor = userService.getUserById(request.getSupervisorId());
            supervisor.getOrganizations().add(organization);
            userService.saveUser(supervisor);
            updateSupervisorForUser(user.getId(), request.getSupervisorId());
        }
        syncFhirUserWithRequest(user, request);
        user = userService.createUser(user, false);
        ensureProgramOrganizerOrganizations(user, request, roles);
        syncShasthyaKormisForProgramOrganizer(request, user, roles, true);
        syncProgramOrganizerForShasthyaKormi(request, user, roles);
        syncUserGeoMappings(request, user.getId());
        return getEnrichedUserDetailsOrEmpty(user.getId(), includeShasthyaShebikas);
    }

    /**
     * Validates whether the provided roles are permitted for the tenant's health facility type.
     *
     * <p>Role-specific health facility type restrictions are defined through the
     * role-to-facility type mapping configuration. Roles present in this mapping
     * are validated against the associated health facility type, while roles not
     * present in the mapping are considered valid for all facility types.
     *
     * <p>If at least one role requires facility type validation, the tenant's
     * active, non-deleted health facility is retrieved and its type is checked
     * against the allowed facility types configured for the role. Validation fails
     * if the health facility cannot be found or if the facility type is not
     * permitted for any restricted role.
     *
     * @param roles the set of roles to validate
     * @param tenantId the tenant identifier used to retrieve the associated health facility
     * @return {@code true} if all applicable role-to-facility type validations pass;
     *         {@code false} otherwise
     */
    private boolean isRoleAllowedForFacilityType(Set<Role> roles, Long tenantId) {

        boolean hasRestrictedRole = roles.stream()
                .map(Role::getName)
                .anyMatch(ROLE_FACILITY_TYPE_MAPPING::containsKey);

        if (!hasRestrictedRole) {
            return true;
        }

        HealthFacility healthFacility =
                healthFacilityRepository.findByTenantIdAndIsDeletedFalseAndIsActiveTrue(tenantId);

        if (healthFacility == null) {
            return false;
        }

        String facilityType = healthFacility.getType();

        for (Role role : roles) {
            Set<String> allowedFacilityTypes =
                    ROLE_FACILITY_TYPE_MAPPING.get(role.getName());

            if (allowedFacilityTypes != null
                    && allowedFacilityTypes.stream()
                            .noneMatch(type -> type.equalsIgnoreCase(facilityType))) {
                return false;
            }
        }

        return true;
    }

    /**
     * Validates the geography of a user holding a {@code DISTRICT}-scoped role (UHIS-3794): today
     * {@code MULTI_DISTRICT_ADMIN} (DSO), {@code HO} and {@code DIVISIONAL_MANAGER}. Keyed on
     * {@code role.geo_scope_level}, not on role names, so a role moved to DISTRICT later is covered.
     * <ul>
     *   <li>at least one district is required: the assigned districts are the user's whole access, so a
     *       user with none could reach nothing;</li>
     *   <li>no upazila, union or health facility tagging: these grant nothing to a DISTRICT-scoped role and
     *       would only leave misleading mapping rows;</li>
     *   <li>branches are allowed, but each one must sit inside one of the selected districts
     *       ({@code Branch.districtId}). The web form requires branches for a Divisional Manager and the
     *       DM report filters read them; the DSO and HO forms send none. No role-name check (UHIS-3955).</li>
     * </ul>
     * Divisions are not required or checked: on the web form Division only narrows the District list and
     * grants no access (Product, 2026-12-10), and HO and Divisional Manager pick districts directly.
     * Runs on create and update before any row is written, so a rejected request changes nothing.
     *
     * @param request user request payload
     * @param roles   resolved roles for the user
     */
    private void validateDistrictScopedGeoAssignments(UserRequestDTO request, Set<Role> roles) {
        boolean isDistrictScoped = roles.stream()
                .anyMatch(role -> GeoScopeResolver.LEVEL_DISTRICT.equals(role.getGeoScopeLevel()));
        if (!isDistrictScoped) {
            return;
        }
        if (!hasAnyId(request.getDistrictIds())) {
            throw new BadRequestException(21011, "At least one district is required for the selected role");
        }
        if (hasAnyId(request.getChiefdomIds()) || hasAnyId(request.getVillageIds())
                || Objects.nonNull(request.getHealthFacilityId())) {
            throw new BadRequestException(21011,
                    "The selected role can only be tagged to divisions, districts and branches");
        }
        validateBranchesInsideDistricts(request.getBranchIds(), request.getDistrictIds());
    }

    /**
     * Rejects the request unless every branch id names an existing branch whose district is one of
     * {@code districtIds}. An unknown or deleted branch is rejected too, so no mapping row can point at it.
     */
    private void validateBranchesInsideDistricts(List<Long> branchIds, List<Long> districtIds) {
        if (!hasAnyId(branchIds)) {
            return;
        }
        Set<Long> requestedBranchIds = branchIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> allowedDistrictIds = districtIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        List<Branch> branches = branchRepository.findByIdInAndIsDeletedFalseOrderByNameAsc(requestedBranchIds);
        boolean allFound = branches.stream().map(Branch::getId).collect(Collectors.toSet())
                .containsAll(requestedBranchIds);
        boolean allInside = branches.stream().allMatch(branch -> allowedDistrictIds.contains(branch.getDistrictId()));
        if (!allFound || !allInside) {
            throw new BadRequestException(21011, "Each branch must belong to one of the selected districts");
        }
    }

    private static boolean hasAnyId(List<Long> ids) {
        return Objects.nonNull(ids) && ids.stream().anyMatch(Objects::nonNull);
    }

    /**
     * Validates Program Organizer (PO) geography assignment constraints.
     * <p>
     * PO must be mapped to at least one union (village), and all selected unions must belong
     * to exactly one upazila (chiefdom).
     * </p>
     *
     * @param request user request payload
     * @param roles resolved roles for the user
     */
    private void validateProgramOrganizerGeoAssignments(UserRequestDTO request, Set<Role> roles) {
        boolean isProgramOrganizer = roles.stream()
                .anyMatch(role -> Objects.equals(Constants.ROLE_PROGRAM_ORGANIZER, role.getName()));
        boolean isFieldOrganizer = roles.stream()
                .anyMatch(role -> Objects.equals(Constants.ROLE_FIELD_ORGANIZER, role.getName()));
        if (!isProgramOrganizer && !isFieldOrganizer) {
            return;
        }

        if (Objects.isNull(request.getVillageIds()) || request.getVillageIds().isEmpty()) {
            throw new BadRequestException(21011, String.format("At least one union is required for %s",
                    isFieldOrganizer ? "Field Organizer" : "Program Organizer"));
        }

        List<Village> villages = request.getVillages();
        if (Objects.isNull(villages) || villages.size() != request.getVillageIds().size()) {
            throw new BadRequestException(21011, "Invalid union selection for Program Organizer");
        }

        if (isProgramOrganizer) {
            long uniqueChiefdomCount = villages.stream()
                    .map(Village::getChiefdomId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .count();
            if (uniqueChiefdomCount != 1L) {
                throw new BadRequestException(21011,
                        "Program Organizer must be assigned unions from exactly one upazila");
            }
        }
    }

    /**
     * Ensures Program Organizer has district/chiefdom organization mapping so response contains organizations.
     * Uses selected villages to resolve the single chiefdom and its parent district.
     */
    private void ensureProgramOrganizerOrganizations(User user, UserRequestDTO request, Set<Role> roles) {
        boolean isProgramOrganizer = roles.stream()
                .anyMatch(role -> Objects.equals(Constants.ROLE_PROGRAM_ORGANIZER, role.getName()));
        boolean isFieldOrganizer = roles.stream()
                .anyMatch(role -> Objects.equals(Constants.ROLE_FIELD_ORGANIZER, role.getName()));
        if ((!isProgramOrganizer && !isFieldOrganizer) || user == null || request == null) {
            return;
        }
        if (Objects.isNull(request.getVillages()) || request.getVillages().isEmpty()) {
            return;
        }

        Set<Long> chiefdomIds = request.getVillages().stream()
                .map(Village::getChiefdomId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> districtIds = request.getVillages().stream()
                .map(Village::getDistrictId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Organization> organizations = Objects.isNull(user.getOrganizations())
                ? new HashSet<>() : new HashSet<>(user.getOrganizations());
        List<Organization> chiefdomOrganizations = collectOrganizationsByForm(chiefdomIds, Constants.FORM_NAME_CHIEFDOM,
                organizations);
        List<Organization> districtOrganizations = collectOrganizationsByForm(districtIds, Constants.FORM_NAME_DISTRICT,
                organizations);
        if (chiefdomOrganizations.isEmpty() && districtOrganizations.isEmpty()) {
            return;
        }

        user.setOrganizations(organizations);
        setTenantFromOrganizations(user, chiefdomOrganizations, districtOrganizations);
        userService.saveUser(user);
    }

    private List<Organization> collectOrganizationsByForm(Set<Long> formDataIds, String formName,
            Set<Organization> organizations) {
        List<Organization> matchedOrganizations = new ArrayList<>();
        for (Long formDataId : formDataIds) {
            Organization organization = organizationRepository
                    .findByFormNameAndFormDataIdAndIsDeletedFalseAndIsActiveTrue(formName, formDataId);
            if (organization != null) {
                organizations.add(organization);
                matchedOrganizations.add(organization);
            }
        }
        return matchedOrganizations;
    }

    private void setTenantFromOrganizations(User user, List<Organization> chiefdomOrganizations,
            List<Organization> districtOrganizations) {
        if (!chiefdomOrganizations.isEmpty()) {
            user.setTenantId(chiefdomOrganizations.get(0).getId());
            return;
        }
        if (!districtOrganizations.isEmpty()) {
            user.setTenantId(districtOrganizations.get(0).getId());
        }
    }

    /**
     * Enriches a {@link UserResponseDTO} with chiefdom, district and division summary lists from assigned
     * villages, explicit user_district / user_chiefdom / user_division rows, and branch district/chiefdom IDs
     * (same combination as list-user flows).
     *
     * @param response the response DTO to enrich (mutated in place)
     */
    private void enrichGeoResponse(UserResponseDTO response) {
        geoEnrichmentUtil.enrichFromVillages(response);
        geoEnrichmentUtil.enrichFromUserAssignments(List.of(response));
    }

    private void populateVillagesFromRequest(UserRequestDTO request) {
        if (Objects.nonNull(request.getVillageIds())) {
            request.setVillages(villageRepository.findByIdInAndIsDeletedAndIsActive(request.getVillageIds(), false, true));
        }
    }

    private void syncUserGeoMappings(UserRequestDTO request, Long userId) {
        if (request.getBranchIds() != null) {
            userService.setBranchesForUser(userId, request.getBranchIds());
        }
        if (request.getDistrictIds() != null) {
            userService.setDistrictsForUser(userId, request.getDistrictIds());
        }
        if (request.getChiefdomIds() != null) {
            userService.setUpazilasForUser(userId, request.getChiefdomIds());
        }
        if (request.getDivisionIds() != null) {
            userService.setDivisionsForUser(userId, request.getDivisionIds());
        }
    }

    private UserResponseDTO getEnrichedUserDetailsOrEmpty(Long userId, boolean includeShasthyaShebikas) {
        UserResponseDTO userDetails = userService.getUserDetails(userId, includeShasthyaShebikas);
        if (userDetails == null) {
            return new UserResponseDTO();
        }
        enrichGeoResponse(userDetails);
        return userDetails;
    }

    /**
     * <p>
     * Updates a super admin user's details.
     * This method is responsible for updating the details of an existing super
     * admin user based on the provided UserRequestDTO.
     * It performs the update by mapping the request DTO to a new User entity,
     * setting the appropriate roles and suite access,
     * and then applying these changes to the existing user entity found by ID. It
     * also validates the phone number of the user
     * to ensure it meets the system's requirements before saving the updated user
     * entity.
     * </p>
     *
     * @param request The UserRequestDTO object containing the updated data for the
     *                super admin user.
     * @param roles   The set of roles to be assigned to the super admin user.
     * @return UserResponseDTO An empty UserResponseDTO object. This implementation
     *         does not populate the response DTO with the updated user's details.
     */
    private UserResponseDTO updateSuperAdmin(UserRequestDTO request, Set<Role> roles) {
        SearchRequestDTO searchRequest = new SearchRequestDTO();
        User newUser = this.modelMapper.map(request, User.class);
        setUserRoleAndSuiteAccess(newUser, null, roles);
        User existingUser = userService.getUserByIdNotDeleted(request.getId());
        validateRoles(existingUser.getRoles().stream().map(Role::getName).collect(Collectors.toSet()),
                roles.stream().map(Role::getName).collect(Collectors.toSet()), existingUser);
        this.modelMapper.getConfiguration().setPropertyCondition(Conditions.isNotNull());
        this.modelMapper.map(newUser, existingUser);
        if (!Objects.isNull(request.getInsightUserOrganization())
                && !request.getInsightUserOrganization().isEmpty()) {
            existingUser.setInsightUserOrganization(request.getInsightUserOrganization());
        }
        populateOrganizationsFromRequestIds(request, null, existingUser::setReportUserOrganization);
        syncFhirUserWithRequest(existingUser, request);
        searchRequest.setPhoneNumber(request.getPhoneNumber());
        searchRequest.setId(request.getId());
        userService.phoneNumberValidation(searchRequest);
        applySupersetInsightsIfEnabled(existingUser, roles, false);
        userService.saveUser(existingUser);
        return new UserResponseDTO();
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO removeAdmin(SearchRequestDTO request) {
        assertCallerCanDeleteUsers();
        if (Objects.isNull(request.getTenantIds()) || request.getTenantIds().isEmpty()) {
            return removeSuperAdmin(request);
        }
        List<Organization> organizations = organizationRepository
                .findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getTenantIds());
        if (Objects.isNull(organizations) || request.getTenantIds().size() != organizations.size()) {
            throw new DataNotFoundException(1001);
        }
        return userService.deleteOrganizationUser(request);
    }

    /**
     * <p>
     * Asserts that the caller is allowed to delete users (UHIS-2850). Creating users is open to
     * AM/DM/HO and the region/district/chiefdom/facility admins, but deleting one is restricted to
     * {@link Constants#ROLE_SUPER_ADMIN} and {@link Constants#ROLE_SUPER_USER}, because a delete
     * cascades: removing a Shasthya Kormi also removes its Shasthya Shebikas and releases their
     * villages.
     * </p>
     * <p>
     * This is the server-side half of the restriction; spice_web only hides the delete action. It
     * has to live here rather than in {@code api_role_permission}, because
     * {@link Constants#WEB_BYPASS_ROLES} skip that check entirely. Guarding {@code removeAdmin}
     * covers both admin-service entry points ({@code /healthfacility/user-remove} and
     * {@code /country/user-remove}), which forward the caller's own token.
     * </p>
     *
     * @throws ForbiddenException if the caller is anonymous or holds neither super role.
     */
    private void assertCallerCanDeleteUsers() {
        UserContextDTO caller = UserContextHolder.getUserDto();
        if (Objects.isNull(caller) || Objects.isNull(caller.getId())) {
            throw new ForbiddenException(20005);
        }
        if (Boolean.TRUE.equals(caller.getIsSuperUser())) {
            return;
        }
        List<RoleDTO> roles = caller.getRoles();
        boolean hasSuperRoleInToken = !Objects.isNull(roles)
                && roles.stream().anyMatch(role -> USER_DELETE_ROLES.contains(role.getName()));
        // The token's roles can be absent or stale (e.g. a role granted after the session started),
        // so confirm against the database before denying - same fallback GeoScopeServiceImpl uses.
        if (!hasSuperRoleInToken && !userRepository.existsByIdAndRoles_NameInAndIsDeletedFalseAndIsActiveTrue(
                caller.getId(), USER_DELETE_ROLES)) {
            Logger.logError("User deletion denied for caller id: " + caller.getId());
            throw new ForbiddenException(20005);
        }
    }

    /**
     * <p>
     * Asserts that the caller is allowed to create, update, or delete a health facility (UHIS-3577).
     * Area Managers may only view health facilities in their assigned area; spice_web hides the
     * Add/Edit/Delete actions for the role, but {@link Constants#WEB_BYPASS_ROLES} skip the
     * {@code api_role_permission} check entirely, so a direct API call would otherwise succeed for
     * a facility in the caller's own area (geo-scoping still blocks facilities outside it). This is
     * the server-side half of that restriction; admin-service's {@code HealthFacilityServiceImpl}
     * carries the matching guard for update/activate/deactivate/delete.
     * </p>
     *
     * @throws ForbiddenException if the caller is anonymous or holds the Area Manager role.
     */
    private void assertCallerCanModifyHealthFacility() {
        UserContextDTO caller = UserContextHolder.getUserDto();
        if (Objects.isNull(caller) || Objects.isNull(caller.getId())) {
            throw new ForbiddenException(20005);
        }
        List<RoleDTO> roles = caller.getRoles();
        boolean hasAreaManagerInToken = !Objects.isNull(roles)
                && roles.stream().anyMatch(role -> Constants.ROLE_AREA_MANAGER.equalsIgnoreCase(role.getName()));
        // The token's roles can be stale, so confirm against the database before allowing - same
        // fallback assertCallerCanDeleteUsers uses.
        if (hasAreaManagerInToken || userRepository.existsByIdAndRoles_NameAndIsDeletedFalseAndIsActiveTrue(
                caller.getId(), Constants.ROLE_AREA_MANAGER)) {
            Logger.logError("Health facility write denied for caller id: " + caller.getId());
            throw new ForbiddenException(20005);
        }
    }

    /**
     * {@inheritDoc}
     */
    public UserResponseDTO deactivateAdmin(SearchRequestDTO request) {
        if (Objects.isNull(request.getTenantIds()) || request.getTenantIds().isEmpty()) {
            // This branch has no location check of its own. A DSO must not reach users outside its
            // districts or roles through it (UHIS-3796); other roles keep today's behaviour.
            if (multiDistrictAdminUserPolicy.appliesToCurrentUser()) {
                geoScopeService.assertUserAccessible(request.getId());
            }
            return deactivateSuperAdmin(request);
        }
        return userService.deactivateOrganizationUser(request);
    }

    /**
     * <p>
     * Removes a super admin user.
     * This method deactivates and marks a super admin user as deleted based on the
     * provided SearchRequestDTO.
     * It first retrieves the user by ID, checks if the user exists and if they have
     * the super admin role.
     * If the user does not exist or does not have the super admin role, it throws
     * an exception.
     * Otherwise, it sets the user's active status to false, marks them as deleted,
     * saves the changes,
     * and returns a UserResponseDTO containing the user's details.
     * </p>
     *
     * @param request The SearchRequestDTO object containing the identification
     *                details of the super admin to be removed.
     * @return UserResponseDTO The response object containing the details of the
     *         removed super admin.
     * @throws DataNotFoundException if the user does not exist.
     * @throws SpiceValidation       if the user does not have the super admin role.
     */
    private UserResponseDTO removeSuperAdmin(SearchRequestDTO request) {
        User user = userTransactionExecutor.loadUser(() -> userService.getUserByIdNotDeleted(request.getId()),
                Association.ROLES, Association.INSIGHT_ORGANIZATIONS, Association.REPORT_ORGANIZATIONS);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }
        if (!Objects.isNull(user.getInsightUserOrganization()) && !user.getInsightUserOrganization().isEmpty()) {
            user.getInsightUserOrganization().clear();
        }
        if (!Objects.isNull(user.getReportUserOrganization()) && !user.getReportUserOrganization().isEmpty()) {
            user.getReportUserOrganization().clear();
        }
        user.setDeleted(true);
        if (Boolean.TRUE.equals(supersetEnable) && user.getInsightId() != null) {
            supersetDelete(user);
        }
        if (!Objects.isNull(user.getFhirId())) {
            fhirServiceApiInterface.deleteUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(), CommonUtil.getClient(),
                    user.getFhirId());
        }
        return saveAndMapUser(user);
    }

    /**
     * <p>
     * Deactivate a super admin user.
     * This method deactivates based on the provided SearchRequestDTO.
     * </p>
     *
     * @param request The SearchRequestDTO object containing the identification
     *                details of the super admin to be deactivated.
     * @return UserResponseDTO The response object containing the details of the
     * deactivates super admin.
     * @throws DataNotFoundException if the user does not exist.
     * @throws SpiceValidation       if the user does not have the super admin role.
     */
    private UserResponseDTO deactivateSuperAdmin(SearchRequestDTO request) {
        User user = userTransactionExecutor.loadUser(() -> userService.getUserById(request.getId()),
                Association.ROLES, Association.INSIGHT_ORGANIZATIONS);
        if (Objects.isNull(user)) {
            throw new DataNotFoundException(2003);
        }
        userService.deleteUserTokenByUserName(user.getUsername(), user.getId());
        user.setActive(false);
        if (Boolean.TRUE.equals(supersetEnable) && user.getInsightId() != null) {
            supersetCreateOrEdit(user);
        }
        return saveAndMapUser(user);
    }

    /**
     * Saves the (detached) user and maps the saved user inside one transaction, after the remote calls are done. The
     * saved copy loads the associations that were not initialised, and the response re-maps the roles when it is
     * serialised, so they are initialised before the transaction closes.
     *
     * @param user the user to save
     * @return the saved user as a response
     */
    private UserResponseDTO saveAndMapUser(User user) {
        return userTransactionExecutor.write(() -> {
            User savedUser = userService.saveUser(user);
            UserResponseDTO response = this.modelMapper.map(savedUser, UserResponseDTO.class);
            UserTransactionExecutor.initialize(savedUser, Association.values());
            return response;
        });
    }

    /**
     * <p>
     * Maps a list of UserRequestDTOs to User entities.
     * This method iterates over each UserRequestDTO, converts it to a User entity
     * by mapping the provided roles
     * and organization details, and then collects these User entities into a list.
     * </p>
     *
     * @param userRequests A list of UserRequestDTO objects to be mapped to User
     *                     entities.
     * @param organization The Organization entity to which the users belong.
     * @param rolesMap     A map of role IDs to Role entities, used to assign roles
     *                     to the users.
     * @return A list of User entities mapped from the provided UserRequestDTOs.
     */
    private List<User> mapUsers(List<UserRequestDTO> userRequests, Organization organization,
            Map<Long, Role> rolesMap) {
        List<User> users = new ArrayList<>();

        for (UserRequestDTO userRequestDTO : userRequests) {
            User user = mapUser(userRequestDTO, organization,
                    userRequestDTO.getRoleIds().stream().map(id -> rolesMap.get(id)).collect(Collectors.toSet()));
            users.add(user);
            UserRequestDTO userFhirDTO = fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(),
                    CommonUtil.getAuthCookie(),
                    CommonUtil.getClient(),
                    userRequestDTO);
            if (Objects.isNull(userFhirDTO) || Objects.isNull(userFhirDTO.getFhirId())) {
                throw new SpiceValidation(2020, user.getUsername());
            }
            user.setFhirId(userFhirDTO.getFhirId());
        }
        return users;
    }

    /**
     * <p>
     * Maps a {@link UserRequestDTO} to a {@link User} entity.
     * This method utilizes {@link ModelMapper} to map properties from
     * {@link UserRequestDTO} to {@link User},
     * then sets the user's roles, suite access, and organization based on the
     * provided parameters.
     * If the user is assigned the role of SUPER_ADMIN, their organization list is
     * set to null,
     * otherwise, the user is added to the provided organization.
     * </p>
     *
     * @param userRequestDTO The DTO containing user data to be mapped.
     * @param organization   The organization to which the user will be added.
     * @param roles          The set of roles to be assigned to the user.
     * @return The mapped {@link User} entity with roles and organization set.
     */
    private User mapUser(UserRequestDTO userRequestDTO, Organization organization, Set<Role> roles) {
        User user = this.modelMapper.map(userRequestDTO, User.class);
        user.setVillageEffectiveFrom(userRequestDTO.getEffectiveFrom());
        String normalizedUsername = UserNormalizationUtil.normalizeToLowerCase(user.getUsername());
        if (normalizedUsername != null) {
            user.setUsername(normalizedUsername);
        }
        String normalizedEmail = UserNormalizationUtil.normalizeToLowerCase(user.getEmail());
        if (normalizedEmail != null) {
            user.setEmail(normalizedEmail);
        }
        user.setActive(!Boolean.FALSE.equals(userRequestDTO.getIsActive()));
        user.setDeleted(false);
        setUserRoleAndSuiteAccess(user, organization, roles);
        user.setTenantId(!Objects.isNull(organization) ? organization.getId() : null);
        return user;
    }

    /**
     * <p>
     * Sets the roles and suite access for a {@link User} entity.
     * This method assigns the provided set of roles to the user and determines the
     * suite access based on these roles.
     * If the user has the SUPER_ADMIN role, their organization list is cleared (set
     * to null).
     * Otherwise, the user is added to the specified organization.
     * </p>
     *
     * @param user         The user entity whose roles and suite access are to be
     *                     set.
     * @param organization The organization to which the user will be added, unless
     *                     they are a SUPER_ADMIN.
     * @param roles        The set of roles to be assigned to the user.
     */
    private void setUserRoleAndSuiteAccess(User user, Organization organization, Set<Role> roles) {
        user.setRoles(roles);
        user.setSuiteAccess(roles.stream().map(Role::getSuiteAccessName).collect(Collectors.toSet()));
        if (hasOnlyGlobalAdminRoles(user.getRoles())) {
            user.setOrganizations(null);
        } else if (!Objects.isNull(organization)) {
            user.getOrganizations().add(organization);
        }
    }

    /**
     * <p>
     * Maps existing users from a list of UserRequestDTOs to User entities and
     * updates their supervisor relationships.
     * This method processes each UserRequestDTO, retrieves the corresponding User
     * entity from a pre-fetched map,
     * updates its properties, roles, and supervisor as per the provided data, and
     * collects these users into a list.
     * It also handles the creation or update of UserSupervisor entities to reflect
     * any changes in supervisor assignments.
     * </p>
     *
     * @param userRequests    A list of UserRequestDTO objects representing the
     *                        users to be updated.
     * @param organization    The organization to which the users belong.
     * @param rolesMap        A map of role IDs to Role entities, used for assigning
     *                        roles to the users.
     * @param userSupervisors A list of UserSupervisor entities to be updated or
     *                        created based on supervisor changes.
     * @return A list of updated User entities.
     */
    private List<User> mapExistingUsers(List<UserRequestDTO> userRequests, Organization organization,
            Map<Long, Role> rolesMap, List<UserSupervisor> userSupervisors) {
        List<Long> existingIds = userRequests.stream().map(UserRequestDTO::getId).toList();
        List<User> users = new ArrayList<>();
        Map<Long, User> usersMap = userService.getUsersByIdsAsMap(existingIds);
        Map<Long, UserSupervisor> userSuperVisorMap = getUserSupervisorAsMap(existingIds);
        for (UserRequestDTO userRequest : userRequests) {
            User user = usersMap.get(userRequest.getId());
            userMapper.setExistingUser(userRequest, user);
            setUserRoleAndSuiteAccess(user, organization,
                    userRequest.getRoleIds().stream().map(id -> rolesMap.get(id)).collect(Collectors.toSet()));
            populateOrganizationsFromRequestIds(userRequest, user::setInsightUserOrganization,
                    user::setReportUserOrganization);
            users.add(user);
            if (!Objects.isNull(userRequest.getSupervisorId())) {
                UserSupervisor userSupervisor = userSuperVisorMap.get(userRequest.getId());
                if (!Objects.isNull(userSupervisor)) {
                    if (!Objects.equals(userSupervisor.getSupervisorId(), userRequest.getSupervisorId())) {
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
     * <p>
     * Maps a single UserRequestDTO to an existing User entity.
     * This method retrieves an existing User by ID and updates its properties,
     * roles, and organization based on the provided DTO.
     * It also performs a check to ensure that the user is not being re-added to an
     * organization they are already part of, if it's not an update operation.
     * </p>
     *
     * @param userRequest  The UserRequestDTO containing the updated information for
     *                     the user.
     * @param organization The organization to which the user will be added or
     *                     updated.
     * @param roles        The set of roles to be assigned to the user.
     * @param isUpdate     A boolean flag indicating whether this is an update
     *                     operation.
     * @return The updated User entity.
     * @throws SpiceValidation if the user is being re-added to an organization they
     *                         are already part of and it's not an update operation.
     */
    private User mapExistingUser(UserRequestDTO userRequest, Organization organization, Set<Role> roles,
            boolean isUpdate) {
        User user = userService.getUserByIdNotDeleted(userRequest.getId());
        if (!isUpdate && user.getOrganizations().stream()
                .anyMatch(org -> Objects.equals(organization.getId(), org.getId()))) {
            throw new SpiceValidation(2021);
        }
        userMapper.setExistingUser(userRequest, user);
        if (Objects.nonNull(userRequest.getTenantId())) {
            boolean tenantChanged = !Objects.equals(user.getTenantId(), userRequest.getTenantId());
            user.setTenantId(userRequest.getTenantId());
            if (tenantChanged) {
                Set<Organization> organizations = user.getOrganizations();
                if (Objects.isNull(organizations)) {
                    user.setOrganizations(new HashSet<>());
                } else {
                    organizations.clear();
                }
            }
        } else if (Objects.isNull(user.getTenantId())) {
            user.setTenantId(userRequest.getTenantId());
        }
        validateRoles(user.getRoles().stream().map(Role::getName).collect(Collectors.toSet()),
                roles.stream().map(Role::getName).collect(Collectors.toSet()), user);
        setUserRoleAndSuiteAccess(user, organization, roles);
        return user;
    }

    /**
     * <p>
     * Retrieves a mapping of UserSupervisor entities for a given list of user IDs.
     * This method fetches all active and non-deleted UserSupervisor entities for
     * the specified user IDs and returns a map
     * where the key is the user ID and the value is the corresponding
     * UserSupervisor entity.
     * </p>
     *
     * @param ids A list of user IDs for which to retrieve UserSupervisor entities.
     * @return A map of user IDs to their corresponding UserSupervisor entities.
     */
    private Map<Long, UserSupervisor> getUserSupervisorAsMap(List<Long> ids) {
        List<UserSupervisor> userSupervisors = userSupervisorRepository
                .findByUserIdInAndIsDeletedFalseAndIsActiveTrue(ids);
        Map<Long, UserSupervisor> userSupervisorsMap = new HashMap<>();
        if (!Objects.isNull(userSupervisors) && !userSupervisors.isEmpty()) {
            userSupervisors.forEach(userSupervisor -> {
                userSupervisorsMap.put(userSupervisor.getUserId(), userSupervisor);
            });
        }
        return userSupervisorsMap;
    }

    /**
     * <p>
     * Updates or creates a supervisor relationship for a user.
     * This method checks if an existing UserSupervisor entity is present for the
     * user. If so, it updates the supervisor ID if it has changed,
     * marking the old relationship as inactive and deleted. If no existing
     * relationship is found, a new UserSupervisor entity is created.
     * </p>
     *
     * @param userId       The ID of the user for whom the supervisor relationship
     *                     is to be updated or created.
     * @param supervisorId The ID of the supervisor to be assigned to the user.
     */
    private void updateSupervisorForUser(Long userId, Long supervisorId) {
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
     * <p>
     * Applies the PO form's Shasthya Kormi (SK) selection to {@code sk_po}. This is the PO-side
     * write path; the SK form writes the same rows through
     * {@link #syncProgramOrganizerForShasthyaKormi}.
     * </p>
     *
     * <p>
     * The order below is load-bearing. Validation runs before any write, so a rejected request
     * leaves {@code sk_po} untouched. The union-driven pass runs <em>last</em>, over whatever is
     * still open after the explicit reconciliation, so an SK the admin dropped by name is already
     * closed and is not considered a second time.
     * </p>
     *
     * <p>
     * Scope is the {@code PO} role alone. Field Organizers get no marker row and no mapping rows,
     * and a user holding both roles is treated as a PO.
     * </p>
     *
     * @param request          The incoming create/update request. {@code getSkIds()} is the new
     *                         team and {@code getVillageIds()} the new union selection.
     * @param programOrganizer The persisted PO user; only its id is used.
     * @param roles            Resolved roles for the user being written.
     * @param isUpdate         {@code true} on the update path, where an absent {@code skIds} is an
     *                         error rather than "nothing to do".
     */
    private void syncShasthyaKormisForProgramOrganizer(UserRequestDTO request, User programOrganizer,
            Set<Role> roles, boolean isUpdate) {
        boolean isProgramOrganizer = roles.stream()
                .anyMatch(role -> Objects.equals(Constants.ROLE_PROGRAM_ORGANIZER, role.getName()));
        if (!isProgramOrganizer || Objects.isNull(programOrganizer) || Objects.isNull(programOrganizer.getId())) {
            return;
        }
        Long programOrganizerId = programOrganizer.getId();
        ensureOpenMarkerRow(programOrganizerId);

        List<Long> submittedSkIds = request.getSkIds();
        if (Objects.isNull(submittedSkIds)) {
            if (isUpdate) {
                // Deliberately not coerced to an empty list: that would let a client clear a PO's
                // whole team by omitting a field it never knew about. An explicit rejection makes
                // the contract violation visible instead.
                throw new BadRequestException(21011,
                        "skIds is required when updating a Program Organizer. Send an empty list to "
                                + "remove every Shastiya Kormi from this Program Organizer.");
            }
            // On the create path there is nothing to clear, so absent and empty are
            // indistinguishable in effect and the field is not demanded. This also keeps the
            // existing-user branch of addAdminUser (and reassignUser, which routes through it)
            // working without having to learn about skIds: for a PO who already has a team, the
            // safe reading of "no skIds" is "leave the team alone", not "wipe it".
            return;
        }

        Set<Long> targetSkIds = new LinkedHashSet<>(submittedSkIds);
        Set<Long> programOrganizerVillageIds = Objects.isNull(request.getVillageIds())
                ? Collections.emptySet()
                : new HashSet<>(request.getVillageIds());

        List<SkProgramOrganizer> openMappings = skProgramOrganizerRepository
                .findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(programOrganizerId);
        Set<Long> alreadyMappedSkIds = openMappings.stream()
                .map(SkProgramOrganizer::getSkId)
                .collect(Collectors.toSet());

        validateSubmittedShasthyaKormis(targetSkIds, alreadyMappedSkIds, programOrganizerVillageIds,
                programOrganizerId);
        reconcileShasthyaKormiMappings(programOrganizerId, targetSkIds, openMappings, alreadyMappedSkIds);
        closeMappingsWithNoCommonUnion(programOrganizerId, programOrganizerVillageIds);
    }

    /**
     * <p>
     * Opens the PO's marker row - the {@code sk_id IS NULL} row that records "this Program
     * Organizer exists and currently has no Shastiya Kormis". Without it a PO with an empty team is
     * simply absent from {@code sk_po} and indistinguishable from a user who was never a PO.
     * </p>
     *
     * <p>
     * Idempotent by lookup rather than create-only. {@code addAdminUser} also runs for an
     * <em>existing</em> user being attached to another health facility, and that user may already
     * hold an open marker row; a blind insert there would violate
     * {@code uk_sk_po_unique_open_marker}. Checking first also makes the update path self-healing
     * for POs that predate the backfill.
     * </p>
     *
     * <p>
     * The check-then-insert above is still a race between two concurrent saves for the same PO:
     * both can pass the exists-check before either commits. {@code saveAndFlush} surfaces that as a
     * {@link DataIntegrityViolationException} here rather than at some later, unrelated flush, and
     * it is swallowed - whichever call loses the race finds the row it was about to create already
     * exists, which is the same idempotent outcome as the lookup above finding it first.
     * </p>
     *
     * @param programOrganizerId The Program Organizer user ID.
     */
    private void ensureOpenMarkerRow(Long programOrganizerId) {
        boolean markerRowExists = !skProgramOrganizerRepository
                .findByPoIdAndSkIdIsNullAndEffectiveToIsNull(programOrganizerId).isEmpty();
        if (markerRowExists) {
            return;
        }
        try {
            skProgramOrganizerRepository.saveAndFlush(new SkProgramOrganizer(null, programOrganizerId));
        } catch (DataIntegrityViolationException exception) {
            Logger.logInfo(String.format(
                    "ensureOpenMarkerRow: marker row for Program Organizer %d already created concurrently",
                    programOrganizerId));
        }
    }

    /**
     * <p>
     * Validates every submitted SK id before anything is written. The picker already scopes the
     * list the admin sees, but the payload is client-supplied, so each id is re-checked here: it
     * must resolve to an active, undeleted user holding the {@code SHASTIYA_KORMI} role and must
     * not already be mapped to a different PO.
     * </p>
     *
     * <p>
     * The union-scope check is deliberately applied to <em>newly added</em> SKs only. Applying it
     * to the whole payload would re-introduce the blocking behaviour this change removes: a client
     * that re-sends the PO's current team while narrowing the unions would be rejected, where the
     * specified outcome is that the orphaned mappings quietly fall away
     * (see {@link #closeMappingsWithNoCommonUnion}). Adding an SK outside the PO's unions is still
     * an error; keeping one that the PO's own geography just moved away from is not.
     * </p>
     *
     * <p>
     * The whole request is rejected on the first category of violation rather than silently
     * dropping the offending ids - a partially applied team is worse than a failed save, because
     * the admin has no way to tell which SKs were ignored.
     * </p>
     *
     * @param targetSkIds                 The submitted SK user IDs, de-duplicated.
     * @param alreadyMappedSkIds          SK IDs already holding an open mapping to this PO.
     * @param programOrganizerVillageIds  The PO's new union selection from this same request.
     * @param programOrganizerId          The Program Organizer user ID.
     */
    private void validateSubmittedShasthyaKormis(Set<Long> targetSkIds, Set<Long> alreadyMappedSkIds,
            Set<Long> programOrganizerVillageIds, Long programOrganizerId) {
        if (targetSkIds.isEmpty()) {
            return;
        }
        List<Long> skIds = new ArrayList<>(targetSkIds);
        List<User> shasthyaKormis = userRepository.findByIdInAndIsDeletedAndIsActive(skIds, false, true);
        Map<Long, User> shasthyaKormiById = shasthyaKormis.stream()
                .collect(Collectors.toMap(User::getId, shasthyaKormi -> shasthyaKormi));

        List<Long> unresolved = skIds.stream().filter(skId -> !shasthyaKormiById.containsKey(skId)).toList();
        if (!unresolved.isEmpty()) {
            throw new BadRequestException(21011, String.format(
                    "One or more selected Shastiya Kormis no longer exist or are inactive: %s",
                    formatIds(unresolved)));
        }

        List<Long> withoutRole = shasthyaKormis.stream()
                .filter(shasthyaKormi -> Objects.isNull(shasthyaKormi.getRoles())
                        || shasthyaKormi.getRoles().stream()
                                .noneMatch(role -> Objects.equals(Constants.ROLE_SHASTIYA_KORMI, role.getName())))
                .map(User::getId)
                .toList();
        if (!withoutRole.isEmpty()) {
            throw new BadRequestException(21011, String.format(
                    "One or more selected users do not have the Shastiya Kormi role: %s",
                    formatIds(withoutRole)));
        }

        // The server-side counterpart to the picker's union filter. Skipped only when the request
        // carries no union selection at all, which validateProgramOrganizerGeoAssignments has
        // already rejected for a PO by this point.
        if (!programOrganizerVillageIds.isEmpty()) {
            List<Long> outOfScope = shasthyaKormis.stream()
                    .filter(shasthyaKormi -> !alreadyMappedSkIds.contains(shasthyaKormi.getId()))
                    .filter(shasthyaKormi -> Collections.disjoint(villageIdsOf(shasthyaKormi),
                            programOrganizerVillageIds))
                    .map(User::getId)
                    .toList();
            if (!outOfScope.isEmpty()) {
                throw new BadRequestException(21011, String.format(
                        "One or more newly selected Shastiya Kormis are not assigned to any of this "
                                + "Program Organizer's unions: %s", formatIds(outOfScope)));
            }
        }

        // Belt and braces over uk_sk_po_unique_open_sk: surface the clash as a readable 400 rather
        // than letting the insert fail on the constraint.
        List<Long> mappedElsewhere = skProgramOrganizerRepository.findBySkIdInAndEffectiveToIsNull(skIds).stream()
                .filter(mapping -> !Objects.equals(programOrganizerId, mapping.getPoId()))
                .map(SkProgramOrganizer::getSkId)
                .toList();
        if (!mappedElsewhere.isEmpty()) {
            throw new BadRequestException(21011, String.format(
                    "One or more selected Shastiya Kormis are already mapped to another Program "
                            + "Organizer: %s", formatIds(mappedElsewhere)));
        }
    }

    /**
     * <p>
     * Reconciles the submitted team against the PO's currently-open mapping rows: close what is no
     * longer selected, insert what is newly selected, leave the rest untouched.
     * </p>
     *
     * <p>
     * Rows that are already open are deliberately left alone rather than closed and re-inserted, so
     * an SK that stayed on the team keeps its original {@code effective_from}. Closed rows are never
     * reopened - a re-tag opens a new row, because reopening one is what produced the production
     * unique-index failure on the sibling {@code ss_sub_village} table.
     * </p>
     *
     * @param programOrganizerId The Program Organizer user ID.
     * @param targetSkIds        The submitted team; empty clears every open mapping.
     * @param openMappings       The PO's currently-open mapping rows.
     * @param openSkIds          The SK IDs those rows carry.
     */
    private void reconcileShasthyaKormiMappings(Long programOrganizerId, Set<Long> targetSkIds,
            List<SkProgramOrganizer> openMappings, Set<Long> openSkIds) {
        // Flushed before the inserts below: within a single flush Hibernate orders inserts ahead
        // of updates, so a row being closed to free a uniqueness slot has to reach the database
        // first or the insert that depends on it fails.
        closeMappings(openMappings.stream()
                .filter(mapping -> !targetSkIds.contains(mapping.getSkId()))
                .toList());
        skProgramOrganizerRepository.flush();

        List<Long> newSkIds = targetSkIds.stream()
                .filter(skId -> !openSkIds.contains(skId))
                .toList();
        newSkIds.forEach(skId -> openMapping(skId, programOrganizerId));
    }

    /**
     * <p>
     * Opens one mapping row, translating a {@code uk_sk_po_unique_open_sk} violation into a
     * readable rejection naming the Shasthya Kormi.
     * </p>
     *
     * <p>
     * The picker filters client-side, so two admins editing different Program Organizers can both
     * see the same unlinked SK and both submit. {@code validateSubmittedShasthyaKormis} is the real
     * gate; the index is the last line of defence, and it has to surface as a 400 rather than the
     * 500 the equivalent constraint on {@code ss_sub_village} produced in production.
     * </p>
     *
     * <p>
     * Rows are flushed one at a time so the violation can be attributed to a specific SK. A batch
     * flush would only report the constraint, and the transaction is aborted by the violation, so
     * nothing can be looked up afterwards to find out which row lost the race. Teams are small
     * enough for this to cost nothing in practice.
     * </p>
     *
     * @param skId               The Shasthya Kormi to tag.
     * @param programOrganizerId The Program Organizer to tag them to.
     */
    private void openMapping(Long skId, Long programOrganizerId) {
        try {
            skProgramOrganizerRepository.saveAndFlush(new SkProgramOrganizer(skId, programOrganizerId));
        } catch (DataIntegrityViolationException exception) {
            throw new BadRequestException(21011, String.format(
                    "Shastiya Kormi %d was assigned to another Program Organizer while this form was "
                            + "open. Refresh the page and try again.", skId));
        }
    }

    /**
     * <p>
     * Narrows the team after a union change: closes any still-open mapping whose SK shares no union
     * with the PO's new selection, and leaves every mapping that still has one in common.
     * </p>
     *
     * <p>
     * This is what replaces the old blocking behaviour. Removing a union from a PO holding
     * {@code {A, B, C}} down to {@code {A, C}} keeps an SK in {@code {A, B}} (still shares
     * {@code A}) and an SK in {@code {B, C}} (still shares {@code C}), and unmaps only an SK in
     * {@code {B}}.
     * </p>
     *
     * <p>
     * It runs on every PO update, including one that changes unions and submits no new team, since
     * otherwise a union-only edit would leave orphaned mappings behind. It also runs against the
     * post-reconciliation state, so the ids it sees are the ones that survived the explicit
     * selection.
     * </p>
     *
     * @param programOrganizerId         The Program Organizer user ID.
     * @param programOrganizerVillageIds The PO's new union selection.
     */
    private void closeMappingsWithNoCommonUnion(Long programOrganizerId, Set<Long> programOrganizerVillageIds) {
        if (programOrganizerVillageIds.isEmpty()) {
            return;
        }
        List<SkProgramOrganizer> openMappings = skProgramOrganizerRepository
                .findByPoIdAndSkIdIsNotNullAndEffectiveToIsNull(programOrganizerId);
        // Rows the explicit reconciliation just closed are skipped rather than closed twice. In
        // production the re-query excludes them anyway; filtering here keeps the method correct on
        // its own terms rather than relying on when the persistence context flushes.
        openMappings = openMappings.stream()
                .filter(mapping -> Objects.isNull(mapping.getEffectiveTo()))
                .toList();
        if (openMappings.isEmpty()) {
            return;
        }
        List<Long> skIds = openMappings.stream().map(SkProgramOrganizer::getSkId).toList();
        Map<Long, Set<Long>> villageIdsBySkId = userRepository.findAllById(skIds).stream()
                .collect(Collectors.toMap(User::getId, this::villageIdsOf));

        closeMappings(openMappings.stream()
                .filter(mapping -> Collections.disjoint(
                        villageIdsBySkId.getOrDefault(mapping.getSkId(), Collections.emptySet()),
                        programOrganizerVillageIds))
                .toList());
    }

    /**
     * <p>
     * Closes mapping rows with untag semantics: {@code is_active=false}, {@code is_deleted=true},
     * {@code deleted_at = effective_to = now}. The row survives as history; {@code effective_to}
     * releases the {@code uk_sk_po_unique_open_sk} slot so the SK can be tagged elsewhere at once.
     * </p>
     *
     * <p>
     * {@code is_deleted} is set here, unlike the deactivation path in {@code UserServiceImpl},
     * because an untag is an administrative removal of the mapping rather than a side effect of the
     * user going inactive. Keeping the two distinguishable is the point of the flag.
     * </p>
     *
     * @param mappings The open rows to close; an empty list is a no-op.
     */
    private void closeMappings(List<SkProgramOrganizer> mappings) {
        if (mappings.isEmpty()) {
            return;
        }
        Date closedAt = new Date();
        mappings.forEach(mapping -> {
            mapping.setActive(false);
            mapping.setDeleted(true);
            mapping.setDeletedAt(closedAt);
            mapping.setEffectiveTo(closedAt);
        });
        skProgramOrganizerRepository.saveAll(mappings);
    }

    /**
     * <p>
     * Applies the SK form's Program Organizer field to {@code sk_po}. The SK-side counterpart to
     * {@link #syncShasthyaKormisForProgramOrganizer}: both write the same rows with the same
     * semantics, so a tag made on either form shows on the other.
     * </p>
     *
     * <p>
     * The SK's unions are the request's new selection, or the saved ones when the request does not
     * edit them. A request without {@code programOrganizerId} at all (see
     * {@link UserRequestDTO#isProgramOrganizerIdProvided()}) is read as "keep the current PO": it
     * takes the open row's PO, so only the union check of step 2 can close it, and an older caller
     * that does not know the field cannot untag the SK. Then, in order:
     * </p>
     * <ol>
     *   <li>{@code programOrganizerId} is an explicit {@code null}: close the SK's open row, if
     *   any. With no open row nothing is written.</li>
     *   <li>The same PO as the open row: keep the row while the PO still shares a union with the
     *   SK; otherwise close it. The save is <em>not</em> rejected - an SK whose own union change
     *   left its PO ineligible simply loses the tag.</li>
     *   <li>A different PO, or no open row: validate the PO, close the current row, then open the
     *   new one. This is also how an SK is reassigned from one PO to another.</li>
     * </ol>
     *
     * <p>
     * Step 2 does not validate but step 3 does, mirroring the PO side: an existing mapping that
     * the SK's geography moved away from falls away quietly, while choosing a PO who was never
     * eligible is an error. The SK form's picker never offers such a PO.
     * </p>
     *
     * <p>
     * A close is the untag write from {@link #closeMappings} - {@code is_active=false},
     * {@code is_deleted=true}, {@code deleted_at = effective_to = now} - and a closed row is never
     * reopened. The close is flushed before the insert so the {@code uk_sk_po_unique_open_sk} slot
     * is free by the time the new row reaches the database.
     * </p>
     *
     * @param request       The incoming create/update request.
     * @param shasthyaKormi The persisted SK user.
     * @param roles         Resolved roles for the user being written; anything other than an SK is
     *                      a no-op.
     */
    private void syncProgramOrganizerForShasthyaKormi(UserRequestDTO request, User shasthyaKormi,
            Set<Role> roles) {
        boolean isShasthyaKormi = roles.stream()
                .anyMatch(role -> Objects.equals(Constants.ROLE_SHASTIYA_KORMI, role.getName()));
        if (!isShasthyaKormi || Objects.isNull(shasthyaKormi) || Objects.isNull(shasthyaKormi.getId())) {
            return;
        }
        Long shasthyaKormiId = shasthyaKormi.getId();
        List<SkProgramOrganizer> openMappings = skProgramOrganizerRepository
                .findBySkIdAndEffectiveToIsNull(shasthyaKormiId);
        Long programOrganizerId = request.isProgramOrganizerIdProvided()
                ? request.getProgramOrganizerId()
                : openMappings.stream().map(SkProgramOrganizer::getPoId).findFirst().orElse(null);

        if (Objects.isNull(programOrganizerId)) {
            closeMappings(openMappings);
            return;
        }

        Set<Long> shasthyaKormiVillageIds = Objects.isNull(request.getVillageIds())
                ? villageIdsOf(shasthyaKormi)
                : new HashSet<>(request.getVillageIds());

        boolean alreadyMapped = openMappings.stream()
                .anyMatch(mapping -> Objects.equals(programOrganizerId, mapping.getPoId()));
        if (alreadyMapped) {
            User programOrganizer = userRepository.findById(programOrganizerId).orElse(null);
            boolean stillSharesUnion = Objects.nonNull(programOrganizer)
                    && !Collections.disjoint(villageIdsOf(programOrganizer), shasthyaKormiVillageIds);
            if (!stillSharesUnion) {
                closeMappings(openMappings);
            }
            return;
        }

        validateProgramOrganizerAssignment(programOrganizerId, shasthyaKormiVillageIds);
        closeMappings(openMappings);
        skProgramOrganizerRepository.flush();
        openMapping(shasthyaKormiId, programOrganizerId);
    }

    /**
     * <p>
     * Validates a Program Organizer newly chosen on the SK form: it must resolve to an active,
     * undeleted user holding the {@code PO} role who shares at least one union with the SK.
     * </p>
     *
     * <p>
     * The active check matters: without it, an SK form left open while the PO was deactivated
     * would open a fresh row against a PO whose rows the deactivation cascade had just closed.
     * </p>
     *
     * @param programOrganizerId      The chosen PO.
     * @param shasthyaKormiVillageIds The SK's union selection after this request.
     */
    private void validateProgramOrganizerAssignment(Long programOrganizerId, Set<Long> shasthyaKormiVillageIds) {
        List<User> programOrganizers = userRepository.findByIdInAndIsDeletedAndIsActive(
                List.of(programOrganizerId), false, true);
        if (programOrganizers.isEmpty()) {
            throw new BadRequestException(21011,
                    "The selected Program Organizer no longer exists or is inactive");
        }
        User programOrganizer = programOrganizers.get(0);
        boolean hasProgramOrganizerRole = Objects.nonNull(programOrganizer.getRoles())
                && programOrganizer.getRoles().stream()
                        .anyMatch(role -> Objects.equals(Constants.ROLE_PROGRAM_ORGANIZER, role.getName()));
        if (!hasProgramOrganizerRole) {
            throw new BadRequestException(21011, "Selected user does not have the Program Organizer role");
        }
        if (Collections.disjoint(villageIdsOf(programOrganizer), shasthyaKormiVillageIds)) {
            throw new BadRequestException(21011, "Selected Program Organizer is not assigned to the SK's union");
        }
    }

    /**
     * The user's assigned union IDs, empty when it has none.
     */
    private Set<Long> villageIdsOf(User user) {
        if (Objects.isNull(user.getVillages())) {
            return Collections.emptySet();
        }
        return user.getVillages().stream().map(Village::getId).collect(Collectors.toSet());
    }

    /**
     * Renders IDs for a validation message.
     */
    private String formatIds(List<Long> ids) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(", "));
    }

    /**
     * {@inheritDoc}
     */
    public void deleteHealthFacility(SearchRequestDTO request) {
        assertCallerCanModifyHealthFacility();
        if (Objects.isNull(request.getId()) || Objects.isNull(request.getTenantId())) {
            throw new BadRequestException(20004);
        }
        Organization organization = getOrganization(request.getTenantId());
        organization.setActive(false);
        organization.setDeleted(true);
        createOrganization(organization);
        ResponseEntity<String> responseEntity = adminServiceApiInterface.deleteHealthFacility(CommonUtil.getAuthToken(),
                CommonUtil.getAuthCookie(),
                UserContextHolder.getUserDto().getClient(), request);
        fhirServiceApiInterface.deleteOrganization(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                CommonUtil.getClient(),
                responseEntity.getBody());
        userService.deleteOrganizationUsers(request);
    }

    /**
     * {@inheritDoc}
     */
    public void updateHealthFacility(HealthFacilityRequestDTO request) {
        assertCallerCanModifyHealthFacility();
        if (Objects.isNull(request.getTenantId())) {
            throw new BadRequestException(20004);
        }
        // UHIS-3796: a direct call must not rename or move a facility outside the caller's area (admin-service checks
        // too, before it makes this call). Checked before anything is written; no-op for unscoped roles.
        geoScopeService.assertTenantInScope(request.getTenantId());
        Organization organization = organizationRepository.findById(request.getTenantId())
                .orElseThrow(() -> new DataNotFoundException(1001));
        if (!Objects.isNull(request.getParentTenantId())
                && !request.getParentTenantId().equals(organization.getParentOrganizationId())) {
            geoScopeService.assertTenantInScope(request.getParentTenantId());
        }
        boolean nameEffectivelyChanged = request.getName() != null && !request.getName().isBlank()
                && (organization.getName() == null || !organization.getName().equalsIgnoreCase(request.getName()));
        if (nameEffectivelyChanged) {
            validateOrganization(request.getName(), Constants.FORM_NAME_HEALTH_FACILITY);
            organization.setName(request.getName());
        }
        if (!Objects.isNull(request.getParentTenantId())
                && !request.getParentTenantId().equals(organization.getParentOrganizationId())) {
            organization.setParentOrganizationId(request.getParentTenantId());
        }
        organizationRepository.save(organization);
        if (!Objects.isNull(request.getLinkedSupervisorIds())) {
            userService.addOrganizationForUsers(request.getLinkedSupervisorIds(), organization, request.getAppTypes());
        }
    }

    /**
     * <p>
     * This method is used to validate the roles of a user. It checks the existing
     * roles of the user and the new roles that are to be assigned.
     * If there are any inconsistencies, it modifies the user's properties or throws
     * an exception.
     * </p>
     *
     * @param existingRoles The set of roles the user currently has.
     * @param newRoles      The set of roles to be assigned to the user.
     * @param user          The user entity whose roles are being validated and
     *                      updated.
     * @throws SpiceValidation if the validation fails due to role-specific
     *                         constraints.
     */
    private void validateRoles(Set<String> existingRoles, Set<String> newRoles, User user) {
        // First, before the CHP branch below mutates its argument: a request that is about to be
        // rejected must not have already had user.setVillages(null) applied to it.
        //
        // The PO and SK roles are fixed at creation. Every sk_po rule assumes it - the marker row
        // is opened once when the PO is created, the union validations resolve a user's role to
        // decide which side of the mapping they are on, and nothing anywhere closes the rows of a
        // user who stops being a PO or an SK.
        validateImmutableRole(existingRoles, newRoles, Constants.ROLE_PROGRAM_ORGANIZER, "Program Organizer");
        validateImmutableRole(existingRoles, newRoles, Constants.ROLE_SHASTIYA_KORMI, "Shastiya Kormi");

        if (existingRoles.contains(Constants.ROLE_COMMUNITY_HEALTH_ASSISTANT)
                && !newRoles.contains(Constants.ROLE_COMMUNITY_HEALTH_ASSISTANT)) {
            throw new SpiceValidation(2023);
        }

        if (existingRoles.contains(Constants.ROLE_CHP) && !newRoles.contains(Constants.ROLE_CHP)) {
            Set<Long> villageIds = user.getVillages().stream().map(Village::getId).collect(Collectors.toSet());
            List<User> userList = userService.getUserByVillageIds(villageIds, user.getId());
            Set<Long> userVillageIds = new HashSet<>();
            userList.forEach(userObject -> userVillageIds
                    .addAll(userObject.getVillages().stream().map(BaseEntity::getId).toList()));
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

    /**
     * <p>
     * Rejects adding <em>or</em> removing a role that an existing user's mapping data depends on.
     * The inequality catches both directions: gaining the role is as much a problem as losing it,
     * since a user converted into a Program Organizer would have no marker row and one converted
     * away would leave open rows behind.
     * </p>
     *
     * <p>
     * Reached from {@code mapExistingUser}, so it covers the ordinary edit path and also the create
     * path when the request carries an id - adding an <em>existing</em> user to another health
     * facility. That second flow is worth knowing about: {@code setUserRoleAndSuiteAccess} replaces
     * the role set wholesale, so submitting a narrower role selection there silently drops the
     * user's other roles today. This guard turns that into a 400 for PO and SK, which is the safer
     * behaviour and consistent with the roles being fixed at creation, but it is a behaviour change
     * on a flow this ticket does not otherwise touch.
     * </p>
     *
     * @param existingRoles The user's current role names.
     * @param newRoles      The role names the request would leave them with.
     * @param roleName      The role being protected.
     * @param label         How to name that role to the admin.
     */
    private void validateImmutableRole(Set<String> existingRoles, Set<String> newRoles,
            String roleName, String label) {
        if (existingRoles.contains(roleName) != newRoles.contains(roleName)) {
            throw new BadRequestException(21011, String.format(
                    "The %s role cannot be added to or removed from an existing user.", label));
        }
    }

    private boolean hasOnlyGlobalAdminRoles(Set<Role> roles) {
        return roles.stream().allMatch(role -> Objects.equals(Constants.ROLE_SUPER_ADMIN, role.getName())
                || Objects.equals(Constants.ROLE_REPORT_ADMIN, role.getName())
                || Objects.equals(Constants.ROLE_FACILITY_REPORT_ADMIN, role.getName()));
    }

    /**
     * Loads insight/report organizations from ID lists on the request and applies them via the given setters.
     * Pass {@code null} for a setter to skip that side (e.g. super-admin update already sets insight from the DTO).
     */
    private void populateOrganizationsFromRequestIds(UserRequestDTO request,
            Consumer<List<Organization>> insightSetter,
            Consumer<List<Organization>> reportSetter) {
        if (insightSetter != null
                && Objects.nonNull(request.getInsightUserOrganizationIds())
                && !request.getInsightUserOrganizationIds().isEmpty()) {
            insightSetter.accept(organizationRepository
                    .findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getInsightUserOrganizationIds()));
        }
        if (reportSetter != null
                && Objects.nonNull(request.getReportUserOrganizationIds())
                && !request.getReportUserOrganizationIds().isEmpty()) {
            reportSetter.accept(organizationRepository
                    .findByIdInAndIsDeletedFalseAndIsActiveTrue(request.getReportUserOrganizationIds()));
        }
    }

    private void assignFhirIdFromCreateUser(User user, UserRequestDTO request) {
        UserRequestDTO userFhirDTO = fhirServiceApiInterface.createUser(CommonUtil.getAuthToken(),
                CommonUtil.getAuthCookie(),
                CommonUtil.getClient(),
                request);
        if (Objects.isNull(userFhirDTO) || Objects.isNull(userFhirDTO.getFhirId())) {
            throw new SpiceValidation(2020, user.getUsername());
        }
        user.setFhirId(userFhirDTO.getFhirId());
    }

    private void syncFhirUserWithRequest(User user, UserRequestDTO request) {
        if (Objects.nonNull(user.getFhirId())) {
            request.setFhirId(user.getFhirId());
            fhirServiceApiInterface.updateUser(CommonUtil.getAuthToken(), CommonUtil.getAuthCookie(),
                    CommonUtil.getClient(), request);
        } else {
            assignFhirIdFromCreateUser(user, request);
        }
    }

    private boolean hasInsightsRoleAccess(Set<Role> roles) {
        return roles.stream().anyMatch(role -> Constants.CLIENT_INSIGHTS.equals(role.getSuiteAccessName()));
    }

    private void applySupersetInsightsIfEnabled(User user, Set<Role> roles, boolean persistUser) {
        if (Boolean.TRUE.equals(supersetEnable) && hasInsightsRoleAccess(roles)) {
            user.setInsightId(supersetCreateOrEdit(user));
            if (persistUser) {
                userService.saveUser(user);
            }
        }
    }

    /**
     * <p>
     * This method is used to get token on login API of insights
     * </p>
     *
     * @return String token
     */
    private String supersetLogin() {
        SupersetLoginRequestDTO supersetLoginRequestDTO = new SupersetLoginRequestDTO();
        supersetLoginRequestDTO.setUsername(supersetUsername);
        supersetLoginRequestDTO.setPassword(supersetPassword);
        supersetLoginRequestDTO.setRefresh(Boolean.TRUE);
        supersetLoginRequestDTO.setProvider(Constants.SUPERSET_LOGIN_PROVIDER_NAME);
        ResponseEntity<Map<String, Object>> response = supersetUserURIInterface.supersetLogin(supersetLoginRequestDTO);
        if (Objects.isNull(response.getBody())) {
            throw new SpiceValidation(2030);
        }
        return response.getBody().get(Constants.SUPERSET_ACCESS_TOKEN_KEY).toString();
    }


    /**
     * <p>
     * This method is used to call create or edit API for super set id creation
     * </p>
     *
     * @param user  User entity
     * @return Integer supersetid
     */
    private Integer supersetCreateOrEdit(User user) {
        String token = supersetLogin();
        SupersetUserRequestDto requestDto = new SupersetUserRequestDto();
        requestDto.setActive(user.isActive());
        requestDto.setUsername(user.getUsername());
        requestDto.setId(user.getId());
        requestDto.setFirstName(user.getFirstName());
        requestDto.setLastName(user.getLastName());
        List<Long> healthFacilities = Objects.nonNull(user.getInsightUserOrganization())
                ? user.getInsightUserOrganization().stream().map(Organization::getFormDataId).toList()
                : List.of();
        requestDto.setHealthFacilities(healthFacilities);
        String roleName = user.getRoles()
                .stream()
                .filter(role -> role.getGroupName().equals(Constants.INSIGHTS))
                .map(Role::getName)
                .findFirst().orElse(Constants.EMPTY);
        requestDto.setRole(roleName);
        requestDto.setSupersetId(!Objects.isNull(user.getInsightId()) ? user.getInsightId() : null);
        ResponseEntity<Map<String, Object>> response = supersetUserURIInterface.supersetCreateOrEdit(Constants.BEARER.concat(token), requestDto);
        if (Objects.isNull(response.getBody())) {
            throw new SpiceValidation(2031);
        }
        return (Integer) response.getBody().get(Constants.SUPERSET_ID_KEY);
    }

    /**
     * <p>
     * This method is used to call delete for super set insights
     * </p>
     *
     * @param user  User entity
     */
    private void supersetDelete(User user) {
        String token = supersetLogin();
        Integer supersetId = !Objects.isNull(user.getInsightId()) ? user.getInsightId() : null;
        SupersetDeleteRequestDTO requestDTO = new SupersetDeleteRequestDTO();
        requestDTO.setSupersetId(supersetId);
        ResponseEntity<Map<String, Object>> response = supersetUserURIInterface.supersetDelete(Constants.BEARER.concat(token), requestDTO);
        if (Objects.isNull(response.getBody())) {
            throw new SpiceValidation(2032);
        }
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
    @Override
    public Organization getOrganizationByIdForCaller(long organizationId) {
        geoScopeService.assertOrganizationReadable(organizationId);
        return getOrganizationById(organizationId);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    public void createDistrict(DistrictRequestDTO districtRequestDTO) {
        Organization org = organizationRepository.findByNameIgnoreCaseAndFormName(districtRequestDTO.getName(), Constants.FORM_NAME_DISTRICT);
        if (!Objects.isNull(org)) {
            throw new DataConflictException(1002, districtRequestDTO.getName());
        }
        userService.validateUsers(districtRequestDTO.getUsers());
        Organization organization = createOrganizationWithForm(Constants.FORM_NAME_DISTRICT, districtRequestDTO.getName(),
                districtRequestDTO.getTenantId());
        districtRequestDTO.setTenantId(organization.getId());
        District district = adminServiceApiInterface.createDistrict(CommonUtil.getAuthToken(),
                    UserContextHolder.getUserDto().getClient()
                    ,districtRequestDTO).getBody();
        organization.setFormDataId(district.getId());
        organization = createOrganization(organization);
        createUsersForOrganization(districtRequestDTO.getUsers(), organization);
    }

    /**
     * {@inheritDoc}
     */
    public Boolean activateOrDeactivateOrganization(List<Long> formdataIdList, boolean doActivate, List<String> fhirIds) {
        if (Objects.isNull(formdataIdList)) {
            return Boolean.FALSE;
        }
        Set<Organization> organizations = organizationRepository.findByIsDeletedFalseAndIsActiveAndIdIn(!doActivate, formdataIdList);
        if (Objects.isNull(organizations) || organizations.isEmpty()) {
            return Boolean.FALSE;
        }
        applyActiveStateToOrganizations(organizations, doActivate);
        fhirServiceApiInterface.activateDeactivateOrganization(CommonUtil.getAuthToken(), CommonUtil.getClient(), fhirIds, doActivate);
        return Boolean.TRUE;
    }

    private void applyActiveStateToOrganizations(Set<Organization> organizations, boolean doActivate) {
        organizations.forEach(org -> org.setActive(doActivate));
        organizationRepository.saveAll(organizations);
    }

    /**
     * {@inheritDoc}
     */
    public Map<String, List<Long>> getChildOrganizations(long tenantId, String formName) {
        Map<String, List<Long>> childIds = new HashMap<>();
        List<Long> childOrgIds = new ArrayList<>();
        if (formName.equalsIgnoreCase(Constants.COUNTRY)) {
            childOrgIds = listChildOrgIdsForTenant(tenantId);
            childIds.put(Constants.DISTRICT_IDS, childOrgIds);
        }
        if (formName.equalsIgnoreCase(Constants.COUNTRY) || formName.equalsIgnoreCase(Constants.DISTRICT)) {
            childOrgIds = formName.equalsIgnoreCase(Constants.DISTRICT)
                    ? listChildOrgIdsForTenant(tenantId)
                    : listChildOrgIdsForParentIds(childOrgIds);
            childIds.put(Constants.CHIEFDOM_IDS, childOrgIds);
        }
        if (formName.equalsIgnoreCase(Constants.COUNTRY) || formName.equalsIgnoreCase(Constants.DISTRICT)
                || formName.equalsIgnoreCase(Constants.CHIEFDOM)) {
            childOrgIds = formName.equalsIgnoreCase(Constants.CHIEFDOM)
                    ? listChildOrgIdsForTenant(tenantId)
                    : listChildOrgIdsForParentIds(childOrgIds);
            childIds.put(Constants.HEALTH_FACILITY_IDS, childOrgIds);
        }
        return childIds;
    }

    private List<Long> listChildOrgIdsForTenant(long tenantId) {
        List<Organization> childOrgs = organizationRepository.findByParentOrganizationIdAndIsDeletedFalse(tenantId);
        return childOrgs.stream().map(BaseEntity::getId).toList();
    }

    private List<Long> listChildOrgIdsForParentIds(List<Long> parentIds) {
        if (parentIds == null || parentIds.isEmpty()) {
            return List.of();
        }
        List<Organization> childOrgs = organizationRepository.findByParentOrganizationIdIn(parentIds);
        return childOrgs.stream().map(BaseEntity::getId).toList();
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
        if (roles.stream().anyMatch(role -> Objects.nonNull(role.getLevel()) && (role.getLevel() <= roleLevel))
                && !(loggedUserRoleName.equals(Constants.ROLE_SUPER_ADMIN) && roleNames.contains(loggedUserRoleName))) {
            throw new SpiceValidation(20005);
        }
        return roles;
    }

   /*
    * {@inheritDoc}
    */
   @Transactional
   public void createChiefdom(ChiefdomRequestDTO chiefdomRequestDTO) {
       validateOrganization(chiefdomRequestDTO.getName(), Constants.FORM_NAME_CHIEFDOM);
       userService.validateUsers(chiefdomRequestDTO.getUsers());
       Organization organization = createOrganizationWithForm(Constants.FORM_NAME_CHIEFDOM, chiefdomRequestDTO.getName(),
               chiefdomRequestDTO.getTenantId());
       chiefdomRequestDTO.setTenantId(organization.getId());
       Chiefdom chiefdom = adminServiceApiInterface.createChiefdom(CommonUtil.getAuthToken(),
               UserContextHolder.getUserDto().getClient()
               ,chiefdomRequestDTO).getBody();
       organization.setFormDataId(chiefdom.getId());
       organization = createOrganization(organization);
       createUsersForOrganization(chiefdomRequestDTO.getUsers(), organization);
   }

    private Organization createOrganizationWithForm(String formName, String name, Long parentTenantId) {
        Organization organization = new Organization(formName, name, parentTenantId);
        return createOrganization(organization);
    }

    private void createUsersForOrganization(List<UserRequestDTO> userRequests, Organization organization) {
        List<Long> roleIds = new ArrayList<>();
        userRequests.forEach(user -> roleIds.addAll(user.getRoleIds()));
        Map<Long, Role> rolesMap = roleService.getRoleMap(roleIds);
        List<User> users = mapUsers(userRequests, organization, rolesMap);
        userService.createUsers(users);
    }

    /**
     * {@inheritDoc}
     */
    public List<Organization> getOrganizations(String formName) {
        return organizationRepository.getOrganizationsByFormName(formName);
    }

    /**
     * {@inheritDoc}
     */
    public void validateParentOrganization(Long parentOrganizationId, User user) {
        List<Long> parentOrganizationIds = user.getOrganizations().stream().map(Organization::getParentOrganizationId)
                .toList();
        if (!parentOrganizationIds.contains(parentOrganizationId)) {
            throw new DataNotAcceptableException(50002);
        }
    }

}
