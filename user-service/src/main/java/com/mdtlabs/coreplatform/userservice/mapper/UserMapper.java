package com.mdtlabs.coreplatform.userservice.mapper;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.common.model.entity.Organization;
import com.mdtlabs.coreplatform.common.model.entity.User;

/**
 * <p>
 * This class is for mapping the user related information based on
 * the required condition check and set to entity.
 * </p>
 *
 * @author Karthick Murugesan created on Jun 30, 2022
 */
@Component
public class UserMapper {
    
    /**
     * This method used for updating existing user object from a new object
     * 
     * @param user
     * @param existingUser
     * @param organization
     */
    public void setExistingUser(User user, User existingUser, Organization organization) {
        setExistingUser(user, existingUser);
        existingUser.getOrganizations().add(organization);
    }

    /**
     * This method used for updating existing user object from a new object
     * 
     * @param user
     * @param existingUser
     * @param organization
     */
    public void setExistingUser(User user, User existingUser) {
        existingUser.setTimezone(user.getTimezone());
        existingUser.setGender(user.getGender());
        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setCountryCode(user.getCountryCode());
        existingUser.setPhoneNumber(user.getPhoneNumber());
    }


}
