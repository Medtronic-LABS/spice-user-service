package com.mdtlabs.coreplatform.userservice.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/**
 * <p>
 * This is the repository class for communicate link between server side and
 * database. This class used to perform all the role module action in database.
 * In query annotation (nativeQuery = true) the below query perform like SQL.
 * Otherwise its perform like HQL default value for nativeQuery FALSE
 * </p>
 *
 * @since Aug 26, 2022
 * @author VigneshKumar
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    String GET_USER_BY_USERNAME = "FROM User as user where user.username=:username and user.isDeleted=false and user.isActive=false";

    String GET_USERS = "select distinct user from User user "
    + "join user.organizations as org WHERE (org.id in (:tenantIds) OR (:countryId is null OR user.country.id = :countryId)) "
    + "AND user.isDeleted=false AND "
    // + ":accessName MEMBER OF user.suiteAccess AND "
    + "user.isActive=true AND ((:searchTerm is null or lower(user.firstName) LIKE"
    + " CONCAT('%',lower(:searchTerm),'%')) OR (:searchTerm is null or lower(user.lastName) LIKE "
    + "CONCAT('%',lower(:searchTerm),'%')) OR (:searchTerm is null or lower(user.username) LIKE "
    + "CONCAT('%',lower(:searchTerm),'%'))) ";

    String GET_USERNAME_AND_PHONE_NUMBER = "FROM User as user where (user.username=:username OR user.phoneNumber = :phoneNumber) and user.isDeleted=false and user.isActive=true";

    String GET_USERNAME_AND_PHONE_NUMBER_IN = "FROM User as user where (user.username in (:usernames) OR user.phoneNumber in (:phoneNumbers)) and user.isDeleted=false and user.isActive=true";

    String SUPER_ADMIN_USERS = "select user from User as user join user.roles as role"
		+ " WHERE role.name=:roleName AND user.isActive=true AND user.isDeleted=false "
		+ " AND ((:searchTerm is null) or (lower(user.firstName) LIKE CONCAT('%',lower(:searchTerm),'%') "
		+ " OR (lower(user.lastName) LIKE CONCAT('%',lower(:searchTerm),'%')) "
		+ " OR (lower(user.username) LIKE CONCAT('%',lower(:searchTerm),'%')))) ";


    @Query(value = GET_USER_BY_USERNAME)
    User getUserByUsername(@Param("username") String username);

    User findByIdAndIsDeletedFalseAndIsActiveTrue(Long id);

    User findByForgetPasswordToken(String token);

    List<User> findByUsernameInAndIsDeletedAndIsActive(List<String> list, boolean b, boolean c);

    List<User> findByIdIn(List<Long> linkedSupervisorIds);

    List<User> findByIdInAndIsDeletedAndIsActive(List<Long> ids, boolean b, boolean c);

    @Query(value = GET_USERS)
    Page<User> getUsers(
        // @Param("accessName") String accessName, 
    @Param("tenantIds") List<Long> tenantIds, 
                        @Param("countryId")Long countryId, @Param("searchTerm") String searchTerm, Pageable pageable);
    
    @Query(value = GET_USERNAME_AND_PHONE_NUMBER)
    User getUserByUsernameOrPhoneNumber(@Param("username") String username, @Param("phoneNumber") String phoneNumber);

    @Query(value = GET_USERNAME_AND_PHONE_NUMBER_IN)
    List<User> getUsersByUsernameOrPhoneNumber(@Param("usernames") List<String> username, @Param("phoneNumbers") List<String> phoneNumber);

    @Query(value = SUPER_ADMIN_USERS)
    Page<User> getSuperAdminUsers(@Param("roleName") String roleSuperAdmin, @Param("searchTerm") String searchTerm, Pageable pageable);

    
}
