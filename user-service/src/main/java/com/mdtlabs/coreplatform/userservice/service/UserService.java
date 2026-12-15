package com.mdtlabs.coreplatform.userservice.service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mdtlabs.coreplatform.commonservice.common.model.dto.CommonRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ResponseListDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.RoleResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.SearchRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.ShasthyaKormiLinkStatusDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserResponseDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserSuperAdminDto;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.BranchDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserBranchDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserChiefdomDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserDistrictDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserFhirSummaryDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserVillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.VillageDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.userservice.model.UpazilaDTO;
import com.mdtlabs.coreplatform.userservice.model.DistrictDTO;
import com.mdtlabs.coreplatform.userservice.model.BranchUsersReportRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncFreezeRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncListRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncRequestDetailsDTO;
import com.mdtlabs.coreplatform.userservice.model.ResyncRequestDTO;
import com.mdtlabs.coreplatform.userservice.model.UserRoleSummaryDTO;

/**
 * <p>
 * This an interface class for user module you can implemented this class in any
 * class.
 * </p>
 *
 * @author Karthick Murugesan created on Jan 11, 2024
 */
public interface UserService {

    /**
     * <p>
     * Creates a new user.
     * This method is responsible for persisting a new {@link User} entity to the database. It can also perform
     * validation on the user entity before saving, based on the {@code isValidate} parameter.
     * </p>
     *
     * @param user       The {@link User} entity to be created and saved.
     * @param isValidate A boolean flag indicating whether to perform validation on the user entity before saving.
     *                   If {@code true}, the user data is validated; if {@code false}, the user is saved without validation.
     * @return The saved {@link User} entity, including any updates that occurred during the save process (e.g., generated ID).
     */
    User createUser(User user, boolean isValidate);

    /**
     * <p>
     * Initiates a password reset process for a user.
     * This method generates a token for users who have forgotten their password, allowing them to reset it.
     * The process involves verifying the user's identity and sending a reset link to their registered email.
     * </p>
     *
     * @param username The username of the user requesting a password reset.
     * @param appType  The type of application from which the request is made, to customize the reset process accordingly.
     * @return Boolean indicating whether the password reset token was successfully generated and sent.
     */
    Boolean forgetPassword(String username, String appType, String type, String client);

    /**
     * <p>
     * Changes the password of a site user.
     * This method allows a user to change their password, given they provide the correct old password.
     * It is typically used for routine password updates within a user's profile settings.
     * </p>
     *
     * @param requestDTO A SearchRequestDTO object containing the user's ID, old password, and new password.
     * @return Boolean indicating the success of the password change operation.
     */
    void changeSiteUserPassword(SearchRequestDTO requestDTO);

    /**
     * <p>
     * Updates the password for a user based on a token.
     * This method is part of the password reset flow, where the user, after receiving a reset token by email,
     * can set a new password. The token ensures the request's validity.
     * </p>
     *
     * @param token    The token that was sent to the user's email for password reset verification.
     * @param userInfo A map containing the new password (and potentially other user information).
     * @return Boolean indicating whether the password was successfully updated.
     */
    Boolean updatePassword(String token, Map<String, String> userInfo);

    /**
     * <p>
     * Verifies a JWT token.
     * This method is used to authenticate a user based on a JWT token they provide. It checks the token's validity,
     * ensuring it hasn't expired and matches a user in the database.
     * </p>
     *
     * @param token The JWT token to be verified.
     * @return User The user entity associated with the valid token, or null if verification fails.
     */
    User verifyJwtToken(String token);

    /**
     * <p>
     * Validates a list of users.
     * This method performs validation on a list of UserRequestDTO objects, typically to ensure that all required fields
     * are present and correct before processing user creation or updates.
     * </p>
     *
     * @param users A list of UserRequestDTO objects representing the users to be validated.
     */
    void validateUsers(List<UserRequestDTO> users);

    /**
     * <p>
     * Creates a list of users with a check against existing IDs.
     * This method creates and persists a list of {@link User} entities to the database, with an additional step to check
     * against a list of existing user IDs. This is useful to avoid duplicating users that are already present in the database.
     * </p>
     *
     * @param users       A list of {@link User} entities to be created and saved.
     * @param existingIds A list of user IDs that are already present in the database, to be checked against.
     * @return A list of {@link User} entities after they have been saved to the database.
     */
    List<User> createUsers(List<User> users, List<Long> existingIds);

    /**
     * <p>
     * Creates a list of users.
     * This method is responsible for creating and persisting a list of {@link User} entities to the database.
     * It can be used when there is a need to create multiple users at once, without any additional checks for existing user IDs.
     * </p>
     *
     * @param users A list of {@link User} entities to be created and saved.
     * @return A list of {@link User} entities after they have been saved to the database.
     */
    List<User> createUsers(List<User> users);

    /**
     * <p>
     * Updates a list of users.
     * This method updates and persists changes to a list of {@link User} entities in the database.
     * It can be used to apply bulk updates of users.
     * </p>
     *
     * @param users A list of {@link User} entities with updated information to be saved.
     * @return A list of {@link User} entities after the updates have been saved to the database.
     */
    List<User> saveAllUsers(List<User> users);

    /**
     * <p>
     * Updates a single user.
     * This method updates and persists changes to a single {@link User} entity in the database.
     * It is typically used for updating user details individually.
     * </p>
     *
     * @param user The {@link User} entity with updated information to be saved.
     * @return The {@link User} entity after the update has been saved to the database.
     */
    User saveUser(User user);

    /**
     * <p>
     * Retrieves users by village IDs.
     * This method fetches a list of {@link User} entities based on a set of village IDs. It is useful for identifying users
     * associated with specific villages, such as for sending localized notifications or updates.
     * </p>
     *
     * @param villageIds A set of village IDs for which to retrieve associated users.
     * @param userId     The ID of a user to exclude from the results, typically the current user making the request.
     * @return A list of {@link User} entities associated with the specified village IDs.
     */
    List<User> getUserByVillageIds(Set<Long> villageIds, Long userId);

    /**
     * Shasthya Kormi users whose profile villages overlap {@code villageIds}, excluding {@code excludeUserId}.
     * Does not use Shasthya Shebika data.
     *
     * @param villageIds     village primary keys (empty returns empty list)
     * @param excludeUserId  caller user id to omit from results
     * @return matching users, never null
     */
    List<User> getShasthyaKormiUsersByVillageIds(List<Long> villageIds, Long excludeUserId);

    /**
     * Active Program Organizer users whose profile villages (unions) overlap {@code villageIds}.
     * Feeds the Program Organizer field on the Shasthya Kormi form.
     *
     * @param villageIds union (village) primary keys (empty returns empty list)
     * @return matching users, never null
     */
    List<User> getProgramOrganizersByVillageIds(List<Long> villageIds);

    /**
     * <p>
     * Every active Shasthya Kormi in the given unions, each with its current {@code sk_po} linking
     * status, for the Program Organizer form's picker.
     * </p>
     *
     * @param villageIds The unions selected in the PO form.
     * @return The candidates with their linking status; empty when no unions are given.
     */
    List<ShasthyaKormiLinkStatusDTO> getShasthyaKormiLinkStatus(List<Long> villageIds);

    /**
     * Resolves active users by FHIR Practitioner id for assessment-history enrichment.
     *
     * @param fhirIds practitioner FHIR ids (empty returns empty list)
     * @return summaries keyed by fhirId, never null
     */
    List<UserFhirSummaryDTO> getUsersByFhirIds(List<String> fhirIds);

    /**
     * <p>
     * Adds an organization to a list of users identified by their supervisor IDs. This method is useful for associating
     * users with a specific organization in bulk, typically for setting up hierarchical relationships.
     * </p>
     *
     * @param linkedSupervisorIds A list of supervisor IDs representing the users to whom the organization will be
     *                            added.
     * @param organization        The organization entity to be added to the users.
     * @param appTypes            The application type
     */
    void addOrganizationForUsers(List<Long> linkedSupervisorIds, Organization organization, List<String> appTypes);

    /**
     * <p>
     * Retrieves a list of users based on their unique identifiers.
     * This method is used to fetch user details in bulk by providing their IDs, optimizing for performance when multiple user details are needed.
     * </p>
     *
     * @param ids A list of user IDs for which details are to be retrieved.
     * @return A list of User entities corresponding to the provided IDs.
     */
    List<User> getUsersByIds(List<Long> ids);

    /**
     * <p>
     * Retrieves a user by their unique identifier.
     * This method is used to fetch a single {@link User} entity from the database based on its ID.
     * It is typically used in scenarios where user details are needed for display or further processing.
     * </p>
     *
     * @param id The unique identifier of the user to be retrieved.
     * @return User The {@link User} entity corresponding to the provided ID.
     */
    User getUserById(Long id);

    /**
     * Loads a non-deleted user by id, including inactive users (for edit/activate flows).
     */
    User getUserByIdNotDeleted(Long id);

    /**
     * <p>
     * Updates an organization user.
     * This method is responsible for updating the details of an existing {@link User} entity associated with an organization.
     * It can handle updates to various user attributes such as name, email, roles, etc., based on the provided {@link UserRequestDTO}.
     * </p>
     *
     * @param request The {@link UserRequestDTO} containing the updated user details.
     * @return UserResponseDTO The response object containing the updated user details.
     */
    User updateOrganizationUser(UserRequestDTO request);

    /**
     * <p>
     * Updates the profile of a user.
     * This method allows for the updating of a user's profile information. It accepts a {@link UserRequestDTO} containing
     * the new profile details and applies these updates to the specified user entity in the database.
     * </p>
     *
     * @param request The {@link UserRequestDTO} containing the new profile details to be updated.
     * @return User The updated {@link User} entity after the profile has been updated.
     */
    User userProfileUpdate(UserRequestDTO request);

    /**
     * <p>
     * Deletes user based on the criteria specified in {@link SearchRequestDTO}.
     * This method is responsible for removing a user associated with an organization from the database.
     * The criteria for selecting the user to be deleted are encapsulated within the {@link SearchRequestDTO}.
     * </p>
     *
     * @param request The {@link SearchRequestDTO} containing the criteria for identifying the user to be deleted.
     * @return UserResponseDTO The response object containing details of the deleted user.
     */
    UserResponseDTO deleteOrganizationUser(SearchRequestDTO request);

    /**
     * <p>
     * Deactivates user based on the criteria specified in {@link SearchRequestDTO}.
     * This method is responsible for deactivating a user associated with an organization from the database.
     * </p>
     *
     * @param request The {@link SearchRequestDTO} containing the criteria for identifying the user to be Deactivated.
     * @return UserResponseDTO The response object containing details of the Deactivated user.
     */
    UserResponseDTO deactivateOrganizationUser(SearchRequestDTO request);

    /**
     * <p>
     * Activates user based on the criteria specified in {@link SearchRequestDTO}.
     * This method is responsible for activating a user associated with an organization from the database.
     * </p>
     *
     * @param requestDTO The {@link SearchRequestDTO} containing the criteria for identifying the user to be activated.
     * @return UserResponseDTO The response object containing details of the activated user.
     */
    UserResponseDTO activateAdmin(UserRequestDTO requestDTO);

    /**
     * <p>
     * Retrieves a mapping of user IDs to {@link User} entities.
     * This method is used to fetch user details in bulk by providing their IDs, optimizing for performance when multiple user details are needed.
     * The returned map has user IDs as keys and the corresponding {@link User} entities as values.
     * </p>
     *
     * @param ids A list of user IDs for which details are to be retrieved.
     * @return Map<Long, User> A map with user IDs as keys and {@link User} entities as values.
     */
    Map<Long, User> getUsersByIdsAsMap(List<Long> ids);

    /**
     * <p>
     * Retrieves a list of users based on tenant criteria specified in {@link SearchRequestDTO}.
     * This method fetches user details for users associated with specific tenants, as defined in the {@link SearchRequestDTO}.
     * It is useful for operations that require filtering users by tenant, such as generating tenant-specific reports or notifications.
     * </p>
     *
     * @param request The {@link SearchRequestDTO} containing the criteria for filtering users by tenants.
     * @return ResponseListDTO<UserResponseDTO> A list of {@link UserResponseDTO} objects representing the users associated with the specified tenants.
     */
    ResponseListDTO<UserResponseDTO> getUsersByTenants(SearchRequestDTO request);

    /**
     * <p>
     * Removes a super administrator by their unique identifier.
     * This method is used to delete a super administrator's account from the database, typically as part of administrative user management.
     * The operation is irreversible and should be used with caution.
     * </p>
     *
     * @param id The unique identifier of the super administrator to be removed.
     */
    void removeSuperAdmin(Long id);

    /**
     * <p>
     * Updates the details of a super administrator.
     * This method is responsible for updating the information of a super administrator in the system based on the provided {@link UserSuperAdminDto}.
     * </p>
     *
     * @param userDto The {@link UserSuperAdminDto} containing the updated super admin details.
     */
    void updateSuperAdmin(UserSuperAdminDto userDto);

    /**
     * <p>
     * Validates a user's information.
     * This method performs validation on the user's data provided in {@link SearchRequestDTO}. It can be used to verify if the user's information meets
     * certain criteria before proceeding with further operations.
     * </p>
     *
     * @param requestData The {@link SearchRequestDTO} containing the user's information to be validated.
     * @return UserResponseDTO The response object containing the validation results and user's details.
     */
    UserResponseDTO validateUser(SearchRequestDTO requestData);

    /**
     * <p>
     * Retrieves a list of super administrators.
     * This method fetches a list of super administrators based on criteria specified in {@link SearchRequestDTO}.
     * </p>
     *
     * @param searchRequest The {@link SearchRequestDTO} containing the criteria for filtering super administrators.
     * @return ResponseListDTO<UserSuperAdminDto> A list of {@link UserSuperAdminDto} objects representing the super administrators.
     */
    ResponseListDTO<UserSuperAdminDto> getSuperAdminUsers(SearchRequestDTO searchRequest);

    /**
     * <p>
     * Unlocks a user account.
     * This method is used to unlock a user account that may have been locked due to reasons such as multiple failed login attempts.
     * The unlocking process is based on criteria specified in {@link SearchRequestDTO}.
     * </p>
     *
     * @param request The {@link SearchRequestDTO} containing the criteria to identify the user account to be unlocked.
     * @return Boolean indicating whether the user account was successfully unlocked.
     */
    Boolean unlockUser(SearchRequestDTO request);

    /**
     * <p>
     * Creates a super administrator.
     * This method is responsible for creating a new super administrator in the system. It accepts a list of {@link UserRequestDTO} containing
     * the information of the super administrators to be created.
     * </p>
     *
     * @param usersList A list of {@link UserRequestDTO} representing the super administrators to be created.
     */
    void createSuperAdmin(List<UserRequestDTO> usersList);

    /**
     * <p>
     * Retrieves role Meta based on the criteria specified in {@link SearchRequestDTO}.
     * This method is used to fetch role Meta, which are collections of {@link RoleResponseDTO} objects,
     * based on the search criteria provided.
     * </p>
     *
     * @param request The {@link SearchRequestDTO} containing the criteria for filtering role groups.
     * @return A map where each key is a string representing the role group name, and the value is a list of {@link RoleResponseDTO} objects belonging to that group.
     */
    Map<String, List<RoleResponseDTO>> getRoleGroupes(SearchRequestDTO request);

    /**
     * <p>
     * Retrieves detailed information about a user by their unique identifier.
     * This method fetches a single {@link UserResponseDTO} object from the database based on the user's ID.
     * It is typically used in scenarios where detailed user information is needed for display or further processing.
     * </p>
     *
     * @param userId The unique identifier of the user whose details are to be retrieved.
     * @return A {@link UserResponseDTO} object containing detailed information about the user.
     */
    UserResponseDTO getUserDetails(Long userId);

    /**
     * <p>
     * Retrieves detailed information about a user by their unique identifier, optionally skipping the
     * Shasthya Shebika enrichment. Internal callers that already own the Shebika data (admin-service's
     * SK create/update flow) pass {@code false} to avoid a callback into admin-service.
     * </p>
     *
     * @param userId                  The unique identifier of the user whose details are to be retrieved.
     * @param includeShasthyaShebikas Whether to populate Shasthya Shebikas for SK users.
     * @return A {@link UserResponseDTO} object containing detailed information about the user.
     */
    UserResponseDTO getUserDetails(Long userId, boolean includeShasthyaShebikas);

    /**
     * <p>
     * Resets a user's password using a reset password link.
     * This method allows users to reset their password by providing a token received via a reset password link
     * and their new password information.
     * </p>
     *
     * @param token    The reset password token provided to the user.
     * @param userInfo A map containing the new password and potentially other user information.
     * @return A map containing the status of the password update operation, with keys indicating status information.
     */
    public Map<String, Object> resetUserPassword(String token, Map<String, String> userInfo);

    /**
     * <p>
     * Changes a user's old password to a new password.
     * This method is used for updating a user's password, provided the correct old password is given.
     * It is a security measure that ensures only the rightful owner of the account can change the password.
     * </p>
     *
     * @param requestDTO A {@link SearchRequestDTO} object containing the user's ID, old password, and new password.
     */
    void changeOldToNewPassword(SearchRequestDTO requestDTO);

    /**
     * <p>
     * Retrieves village details associated with a user.
     * This method fetches a list of {@link VillageDTO} objects representing the villages associated with a user,
     * based on the user's unique identifier.
     * </p>
     *
     * @param userId The unique identifier of the user whose village details are to be retrieved.
     * @return A list of {@link VillageDTO} objects representing the villages associated with the user.
     */
    List<VillageDTO> getUserVillages(Long userId);

    /**
     * Retrieves the ids of the villages assigned to an active user without loading the villages themselves.
     *
     * @param userId The unique identifier of the user whose village ids are to be retrieved.
     * @return The distinct, non-null village ids assigned to the user; empty when none are assigned.
     */
    List<Long> getUserVillageIds(Long userId);

    /**
     * Maps an active user, with the roles, organizations and villages the response carries, to a
     * {@link UserResponseDTO}. The associations are initialised inside a transaction so the response can be
     * serialised after it has closed.
     *
     * @param userId The unique identifier of the user.
     * @return The mapped user.
     */
    UserResponseDTO getUserResponseById(Long userId);

    /**
     * Maps the active users with the given ids, together with their roles, organizations and villages, to
     * {@link UserResponseDTO}s. The associations are initialised inside a transaction so the response can be
     * serialised after it has closed.
     *
     * @param ids The unique identifiers of the users.
     * @return The mapped users; users that are inactive or deleted are left out.
     */
    List<UserResponseDTO> getUserResponsesByIds(List<Long> ids);

    /**
     * Sets branches for a user (replace existing). Used for SK, PO, FO, AM, DM.
     *
     * @param userId    The user ID.
     * @param branchIds List of branch IDs to assign (can be empty to clear).
     */
    void setBranchesForUser(Long userId, List<Long> branchIds);

    /**
     * Gets branches assigned to a user.
     *
     * @param userId The user ID.
     * @return List of UserBranchDTO with branch name/code.
     */
    List<UserBranchDTO> getBranchesByUserId(Long userId);

    /**
     * Gets branches assigned to multiple users.
     *
     * @param userIds Set of user IDs.
     * @return Map of user ID to list of UserBranchDTO.
     */
    Map<Long, List<UserBranchDTO>> getBranchesByUserIds(Set<Long> userIds);

    /**
     * Sets districts for a user (replace existing). Used for Divisional Manager.
     *
     * @param userId     The user ID.
     * @param districtIds List of district IDs to assign (can be empty to clear).
     */
    void setDistrictsForUser(Long userId, List<Long> districtIds);

    /**
     * Sets divisions for a user (replace existing).
     *
     * @param userId      The user ID.
     * @param divisionIds List of division IDs to assign (can be empty to clear).
     */
    void setDivisionsForUser(Long userId, List<Long> divisionIds);

    /**
     * Gets districts assigned to a user.
     *
     * @param userId The user ID.
     * @return List of UserDistrictDTO with district name.
     */
    List<UserDistrictDTO> getDistrictsByUserId(Long userId);

    /**
     * Returns districts for report filters based on user role and division(s).
     * Area Manager and Divisional Manager receive only assigned districts; other roles receive all active districts.
     * When no division is provided, returns all districts tagged to the logged-in user (scoped roles) or all active
     * districts in the user's country (other roles).
     *
     * @param divisionIds Division filter(s); optional (repeat {@code divisionId} for multiple).
     * @return List of DistrictDTO ordered by name.
     */
    List<DistrictDTO> getReportDistrictsForUser(List<Long> divisionIds);

    /**
     * Returns upazilas (chiefdoms) for report filters based on user role and district(s).
     * Area Manager and Divisional Manager receive only assigned chiefdoms; other roles receive all active chiefdoms in the district(s).
     *
     * @param districtIds District filter(s) (required, at least one).
     * @return List of UpazilaDTO ordered by name.
     */
    List<UpazilaDTO> getReportUpazilasForUser(List<Long> districtIds);

    /**
     * Returns branches for report filters based on user role and chiefdom.
     * Area Manager and Divisional Manager receive only assigned branches; other roles receive all active branches in the chiefdom.
     *
     * @param chiefdomId Chiefdom (upazila) filter (required).
     * @return List of BranchDTO ordered by name.
     */
    List<BranchDTO> getReportBranchesForUser(Long chiefdomId);

    /**
     * Returns active users with any of the given roles assigned to any of the given branches.
     *
     * @param request branch ids and role names to filter by.
     * @return list containing user id, name and role.
     */
    List<UserRoleSummaryDTO> getUsersByBranchesAndRoles(BranchUsersReportRequestDTO request);

    /**
     * Sets upazilas (chiefdoms) for a user (replace existing). Used for Area Manager.
     *
     * @param userId     The user ID.
     * @param chiefdomIds List of chiefdom IDs to assign (can be empty to clear).
     */
    void setUpazilasForUser(Long userId, List<Long> chiefdomIds);

    /**
     * Gets upazilas (chiefdoms) assigned to a user.
     *
     * @param userId The user ID.
     * @return List of UserChiefdomDTO with chiefdom name.
     */
    List<UserChiefdomDTO> getUpazilasByUserId(Long userId);

    /**
     * <p>
     * Validates the phone number already present for a user.
     * This method checks if the provided phone number in the {@link SearchRequestDTO} meets the system's validation criteria.
     * </p>
     *
     * @param request The {@link SearchRequestDTO} containing the user's phone number to be validated.
     */
    void phoneNumberValidation(SearchRequestDTO request);

    /**
     * <p>
     * Retrieves a list of peer supervisors based on a single tenant ID.
     * This method is used to fetch peer supervisors associated with a specific tenant.
     * </p>
     *
     * @param request The ID of the tenant for which peer supervisors are to be retrieved.
     * @return List<UserResponseDTO> A list of {@link UserResponseDTO} objects representing the peer supervisors.
     */
    List<UserResponseDTO> getPeerSupervisor(SearchRequestDTO request);

    /**
     * <p>
     * Retrieves a list of peer supervisors for multiple tenants.
     * This method fetches peer supervisors associated with a list of tenant IDs, allowing for bulk retrieval across
     * multiple tenants.
     * </p>
     *
     * @param request A list of tenant IDs for which peer supervisors are to be retrieved.
     * @return List<UserResponseDTO> A list of {@link UserResponseDTO} objects representing the peer supervisors for the specified tenants.
     */
    List<UserResponseDTO> getPeerSupervisorByTenants(SearchRequestDTO request);

    /**
     * <p>
     * Fetches all mobile users from the database.
     * This method is designed to retrieve all users classified as mobile users from the database.
     * It maps the User entity to UserResponseDTO and returns a list of UserResponseDTO.
     * </p>
     *
     * @return List<UserResponseDTO> A list of UserResponseDTO representing all mobile users.
     */
    List<UserResponseDTO> getAllMobileUsers();

    /**
     * <p>
     * Fetches all users from the database that belong to the specified tenant.
     * This method retrieves all users associated with a specific tenant ID, provided in the requestDTO.
     * It maps the User entity to UserResponseDTO, facilitating the return of a list of UserResponseDTO that belong to the specified tenant.
     * </p>
     *
     * @param requestDTO The DTO that contains the ID of the tenant to filter users by.
     * @return List<UserResponseDTO> A list of UserResponseDTO representing all users that belong to the specified tenant.
     */
    List<UserResponseDTO> getAllUsersByTenantId(SearchRequestDTO requestDTO);

    /**
     * <p>
     * Deletes organization users based on the criteria specified in the SearchRequestDTO.
     * This method is responsible for removing users associated with an organization from the database.
     * The criteria for selecting the users to be deleted are encapsulated within the SearchRequestDTO.
     * </p>
     *
     * @param request The SearchRequestDTO containing the criteria for identifying the users to be deleted.
     */
    void deleteOrganizationUsers(SearchRequestDTO request);

    /**
     * <p>
     * Retrieves the profile of the currently authenticated user.
     * This method fetches the profile details of the user making the request, typically used for displaying user profile information.
     * </p>
     *
     * @return UserResponseDTO The response object containing the details of the user's profile.
     */
    UserResponseDTO getUserProfile();

    /**
     * <p>
     * Adds an organization to a list of users identified by their supervisor IDs.
     * </p>
     *
     * @param linkedSupervisorIds A list of supervisor IDs representing the users to whom the organization will be added.
     * @param organization        The organization entity to be added to the users.
     */
    void addPeerSupervisors(List<Long> linkedSupervisorIds, Organization organization);

    /**
     * <p>
     * Validates peer supervisors based on tenant ID.
     * This method checks if the peer supervisors associated with a given tenant meet certain criteria.
     * It is typically used to ensure that the supervisors have the necessary attributes and permissions before being assigned specific roles or tasks.
     * </p>
     *
     * @param request The {@link SearchRequestDTO} containing the tenant ID and other criteria for validation.
     */
    void validatePeerSupervisors(SearchRequestDTO request);

    /**
     * Get the original password reset url from redisserver
     *
     * @param url - Contains short url.
     * @return - Returns orignal url from redisserver
     */
    String getPasswordResetUrl(String url);

    /**
     * Get users and village of the Peer Supervisor
     *
     * @return List of user villages
     */
    List<UserVillageDTO> getUserVillagesOfPeerSupervisorWithPagination(SearchRequestDTO request);

    /**
     * Get supervisor based on user id
     *
     * @return UserResponseDTO supervisor details
     */
    UserResponseDTO getPeerSupervisorsByUserId(Long userId);

    /**
     * <p>
     * This method is used to activate or deactivate the users from fhir
     * </p>
     *
     * @param tenantIds  {@link List<Long>} The data required to activate or deactivate the user
     * @param isActive {@link Boolean} It contains the district active and inactive status
     */
    Boolean activateDeactivateUser(List<Long> tenantIds, boolean isActive);

    /**
     * <p>
     * This method is used to retrieve a list of locked users with respect
     * to the provided details.
     * </p>
     *
     * @param requestObject {@link SearchRequestDTO} The conditions to get the locked users is given
     * @return {@link Map} A map of total count and list of locked users is retrieved and returned
     */
    Map<String, Object> getLockedUsers(SearchRequestDTO requestObject);

    /**
     * <p>
     * Gets a list of users by role name
     * </p>
     *
     * @param roleName -- Role name
     * @return list of user
     */
    public List<User> getUserByRoleName(String roleName);

    /**
     * <p>
     * This method is used to update terms and condition details with respect to id.
     * </p>
     *
     */
    void updateUserTermsAndConditionDetailsById();

    /**
     * Retrieves users for the given role names with optional chiefdom filtering.
     *
     * @param requestDTO request data containing role names and optional chiefdom id.
     * @return list containing user id, name and role.
     */
    List<UserRoleSummaryDTO> getUserListByRoleNames(CommonRequestDTO requestDTO);

    /**
     * <p>
     * This method used to update culture for user.
     * </p>
     *
     * @param requestDTO
     */
    void updateCulture(UserDTO requestDTO);

    /* 
     * Reassign given chw users to given peer supervisor in deactivate module
     * </p>
     *
     * @param requestDTO the request data transfer object containing the role criteria.
     */
    void reassignUser(UserRequestDTO requestDTO);

    /**
     * <p>
     *     this method used to retrieve linked chw users based on the peer supervisor id.
     * </p>
     *
     * @param requestDTO the request containing the peer supervisor id.
     * @return the linked chw users retrieved with the pageable.
     */
    List<UserDTO> getChwsByPeerSupervisors(SearchRequestDTO requestDTO);

    /**
     * <p>
     * Deactivate health facility users who is belong that given facility
     * </p>
     *
     * @param requestDTO the request data transfer object containing request data.
     */
    void deactivateHealthFacilityUser(SearchRequestDTO requestDTO);

    /**
     * <p>
     * Delete User Token by user name to get session expired.
     * </p>
     *
     * @param username
     * @param userId
     */
    void deleteUserTokenByUserName(String username, Long userId);

    /**
     * <p>
     * Fetch offline sync log details of user
     * </p>
     *
     * @param searchRequestDTO
     */
    Map<String, Date> fetchUserOfflineSyncDetails(SearchRequestDTO searchRequestDTO);

    /**
     * <p>
     *     This method to validate the user unit id is already exists or not
     * </p>
     *
     * @param requestDTO user request with unit id.
     * @return true if the userUnit exists
     */
//    boolean validateUserUnitId(UserRequestDTO requestDTO);
    
    /**
     * Used to send support email.
     * @param requestDTO
     * @return
     */
    boolean supportUsers(SearchRequestDTO requestDTO);

    /**
     * <p>
     * Activates the health facility user
     * </p>
     *
     * @param requestDTO the request data transfer object containing the request data.
     */
    void activateHealthFacilityUser(SearchRequestDTO requestDTO);

    /** This method used to get a user by id.
     * 
     * @param id
     * @return User
     */
    UserResponseDTO getUser(Long id);

    /**
     * <p>
     * Starts a remote resync for the given users (UHIS-3301): drops their pre-generated first-sync
     * slices (unless frozen or disabled), replaces each user's active resync request with a new one
     * holding a fresh token and the scope, and logs the users out when asked to or when freezing.
     * </p>
     *
     * @param request {@link ResyncRequestDTO} users, scope and options
     * @return the token minted for each user id
     */
    Map<Long, String> requestResync(ResyncRequestDTO request);

    /**
     * <p>
     * Freezes or releases the given users' active resync requests in place, keeping their token
     * (UHIS-3301). When a scope is given it replaces the requests' scope; otherwise the scope is kept.
     * A freeze logs the users out. A release acts only on users whose active request is frozen: it
     * drops their pre-generated slices first and logs them out. Any other user is left untouched and
     * reported as {@code NOT_FROZEN}, so a release is safe to repeat (UHIS-3355).
     * </p>
     *
     * @param request {@link ResyncFreezeRequestDTO} users, the new frozen state and an optional scope
     * @return each user's {@link com.mdtlabs.coreplatform.userservice.model.ResyncFreezeOutcome} name, by user id
     */
    Map<Long, String> updateResyncFreeze(ResyncFreezeRequestDTO request);

    /**
     * <p>
     * Lists remote resync requests (UHIS-3301), newest first, with each user's name.
     * </p>
     *
     * @param request {@link ResyncListRequestDTO} filters and paging
     * @return the page of requests and the total count
     */
    ResponseListDTO<ResyncRequestDetailsDTO> getResyncRequests(ResyncListRequestDTO request);
}
