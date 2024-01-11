package com.mdtlabs.coreplatform.userservice.mapper;

import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.EmailDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserRequestDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserSuperAdminDto;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.EmailTemplate;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Organization;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Timezone;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.util.StringUtil;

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
     * <p>
     * This method used for updating existing user object from a new object
     * </p>
     *
     * @param user
     * @param existingUser
     * @param organization
     */
    public void setExistingUser(UserRequestDTO user, User existingUser, Organization organization) {
        setExistingUser(user, existingUser);
        existingUser.getOrganizations().add(organization);
    }

    /**
     * <p>
     * This method used for updating existing user object from a new object
     * </p>
     *
     * @param user
     * @param existingUser
     * @param organization
     */
    public void setExistingUser(UserRequestDTO user, User existingUser) {
        // existingUser.setTimezone(user.getTimezone());
        existingUser.setGender(user.getGender());
        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setCountryCode(user.getCountryCode());
        existingUser.setPhoneNumber(user.getPhoneNumber());
        if (!Objects.isNull(user.getVillages())) {
            existingUser.setVillages(user.getVillages());
        }
    }
    
    /**
     * <p>
     * This method used to create email template for user creation.
     * </p>
     *
     * @param user
     * @param emailTemplate
     * @param emailDto
     * @param data
     * @return EmailDTO entity.
     */
    public EmailDTO setUserCreationEmailTemplate(User user, EmailTemplate emailTemplate, EmailDTO emailDto,
            Map<String, String> data) {
        emailDto.setBody(StringUtil.parseEmailTemplate(emailTemplate.getBody(), data));
        emailDto.setEmailTemplate(emailTemplate);
        emailDto.setSubject(emailTemplate.getSubject());
        emailDto.setTo(user.getUsername());
        emailDto.setFormDataId(user.getId());
        emailDto.setFormName(Constants.EMAIL_FORM_USER);
        return emailDto;
    }
    
    /**
     * <p>
     * This method used to create email template for forgot password.
     * </p>
     *
     * @param emailTemplate
     * @param mailUser
     * @param user
     * @param emailDto
     * @param data
     * @return EmailDTO entity
     */
    public EmailDTO setForgotPasswordEmailTemplate(EmailTemplate emailTemplate, String mailUser, User user,
            EmailDTO emailDto, Map<String, String> data) {
        emailDto.setBody(StringUtil.parseEmailTemplate(emailTemplate.getBody(), data));
        emailDto.setFromName(mailUser);
        emailDto.setSubject(emailTemplate.getSubject());
        emailDto.setTo(user.getUsername());
        emailDto.setFrom(mailUser);
        emailDto.setFormDataId(user.getId());
        emailDto.setFormName(Constants.EMAIL_FORM_USER);
        return emailDto;
    }
    
    /**
     * <p>
     * This method used to set super admin DTO to update user.
     * </p>
     *
     * @param userDto
     * @param user
     * @return User entity
     */
    public User setSuperAdminUser(UserSuperAdminDto userDto, User user) {
        if (!Objects.isNull(userDto.getGender())) {
            user.setGender(userDto.getGender());
        }
        if (!Objects.isNull(userDto.getFirstName())) {
            user.setFirstName(userDto.getFirstName());
        }
        if (!Objects.isNull(userDto.getLastName())) {
            user.setLastName(userDto.getLastName());
        }
        if (!Objects.isNull(userDto.getPhoneNumber())) {
            user.setPhoneNumber(userDto.getPhoneNumber());
        }
        if (!Objects.isNull(userDto.getCountryCode())) {
            user.setCountryCode(userDto.getCountryCode());
        }
        if (!Objects.isNull(userDto.getTimezone())) {
            user.setTimezone(new Timezone(userDto.getTimezone().getId()));
        }
        return user;
    }

}
