package com.mdtlabs.coreplatform.authservice.repository;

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

    public static String GET_USER_BY_USERNAME = "FROM User as user where user.username=:username and user.isDeleted=false";

    /**
     * Gets a user by username.
     * 
     * @param username
     * @return User
     */
    @Query(value = GET_USER_BY_USERNAME)
    public User getUserByUsername(@Param("username") String username);

    public static String GET_USER_BY_PHONENUMBER = "FROM User as user where user.phoneNumber=:phoneNumber and user.isDeleted=false";

    /**
     * Gets User by Phonenumber
     * 
     * @param phoneNumber
     * @return
     */
    @Query(value = GET_USER_BY_PHONENUMBER)
    public User getUserByPhonenumber(@Param("phoneNumber") String phoneNumber);
} 