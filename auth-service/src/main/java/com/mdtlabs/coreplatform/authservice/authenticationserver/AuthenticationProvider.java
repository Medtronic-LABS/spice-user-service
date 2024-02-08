package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;

import com.mdtlabs.coreplatform.authservice.ErrorConstants;
import com.mdtlabs.coreplatform.authservice.repository.RoleRepository;
import com.mdtlabs.coreplatform.authservice.repository.UserRepository;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.CustomDateSerializer;
import com.mdtlabs.coreplatform.commonservice.common.logger.Logger;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.TimezoneDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;
import com.mdtlabs.coreplatform.commonservice.common.util.DateUtil;
import com.mdtlabs.coreplatform.commonservice.common.util.StringUtil;


/**
 * <p>
 * Extend spring {@code AuthenticationProvider} and check authentication
 * precondition like isActiveRole, isEnabled..etc.
 * </p>
 *
 * @since 30 Jun 2022
 * @author Vigneshkumar
 */
public class AuthenticationProvider implements org.springframework.security.authentication.AuthenticationProvider {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Value("${app.login-time-limit-in-minutes}")
    private int loginTimeLimitInMinutes;

    @Value("${app.login-count-limit}")
    private int loginCountLimit;
    
    @Autowired
    CustomDateSerializer customDateSerializer;

    /**
     * <p>
     * Extended spring security authentication to check the following precondition.
     * </p>
     * <p>
     * 1. Check the given username and password is blank.
     * </p>
     * <p>
     * 2. Check the employee exist.
     * </p>
     * <p>
     * 3. Check the employee is enabled.
     * </p>
     * <p>
     * 4. If password matches then check the active role assign to the employee.
     * </p>
     *
     * @return a fully authenticated object including credentials. May return
     *         <code>null</code> if the <code>AuthenticationProvider</code> is
     *         unable to support authentication of the passed
     *         <code>Authentication</code> object. In such a case, the next
     *         <code>AuthenticationProvider</code> that supports the presented
     *         <code>Authentication</code> class will be tried.
     * 
     * @throws AuthenticationException if authentication fails.
     */
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = String.valueOf(authentication.getPrincipal()).toLowerCase();
        String password = String.valueOf(authentication.getCredentials());
        User user = authenticationCheck(username, password);
        Set<Role> roles = user.getRoles();
        Map<String, Role> rolesAsMap = getRoleAsMap(roles);
        boolean isActiveRole = Boolean.FALSE;
        List<Role> rolesList = roleRepository.getActiveRoles();
        for (Role role : rolesList) {
            if (null != rolesAsMap.get(role.getName())) {
                isActiveRole = Boolean.TRUE;
            }
        }
        if (!isActiveRole) {
            throw new BadCredentialsException(ErrorConstants.ERROR_INVALID_USER);
        }

        boolean isAuthenticated = Boolean.FALSE;
        if (password.equals(user.getPassword())) {
            isAuthenticated = Boolean.TRUE;
        }
        if (null != user.getTimezone()) {
            ModelMapper modelMapper = new ModelMapper();
            customDateSerializer.setUserZoneId(modelMapper.map(user.getTimezone(), TimezoneDTO.class).getOffset());
        }
        if (isAuthenticated) {
            Set<GrantedAuthority> authorityList = user.getAuthorities();
            user.setRoles(roles);
            return new UsernamePasswordAuthenticationToken(user, password, authorityList);
        }
        Logger.logError(StringUtil.constructString(ErrorConstants.INFO_USER_PASSWORD_NOT_MATCH, username));
        throw new BadCredentialsException(ErrorConstants.ERROR_INVALID_USER);
    }

    /**
     * This method is used to check whether the user account is valid.
     *
     * @param username - user name of the user
     * @param password - password of the user
     * @return User - user entity
     */
    private User authenticationCheck(String username, String password) {
        if ((isBlank(username)) || (isBlank(password))) {
            throw new BadCredentialsException(ErrorConstants.ERROR_USERNAME_PASSWORD_BLANK);
        }
        User user = null;
        if (username.matches(Constants.NUMBER_REGEX)) {
            user = userRepository.getUserByPhonenumber(username);
        } else {
            user = userRepository.getUserByUsername(username);
        }
        if (null == user) {
            Logger.logError(StringUtil.constructString(ErrorConstants.INFO_USER_NOT_EXIST, username));
            throw new BadCredentialsException(ErrorConstants.ERROR_INVALID_USER);
        }
        if (null == user.getPassword()) {
            Logger.logError(StringUtil.constructString(ErrorConstants.PASSWORD_NOT_EXIST, username));
            throw new BadCredentialsException(ErrorConstants.ERROR_INVALID_USER);
        }

        boolean isLoginWithinTimeLimit = isLoginWithinTimeLimit(user);
        if (isLoginWithinTimeLimit) {
            Logger.logError(StringUtil.constructString(ErrorConstants.ERROR_ACCOUNT_DISABLED));
            throw new BadCredentialsException(ErrorConstants.ERROR_ACCOUNT_DISABLED);
        } else {
            if (user.getPassword().equals(password)) {
                setUserValues(user, Constants.ZERO, Boolean.FALSE, null, null);
                userRepository.save(user);
            } else if (Boolean.TRUE.equals(user.getIsBlocked()) && (!user.getPassword().equals(password))) {
                setUserValues(user, Constants.ONE, Boolean.FALSE, null, DateUtil.formatDate(new Date()));
                userRepository.save(user);
            } else if (updateAccBlockStatus(user)) {
                Logger.logError(StringUtil.constructString(ErrorConstants.ERROR_INVALID_ATTEMPTS));
                throw new BadCredentialsException(ErrorConstants.ERROR_INVALID_ATTEMPTS);
            }
        }
        Logger.logInfo(StringUtil.constructString(Constants.INFO_USER_EXIST, String.valueOf(user.isEnabled())));
        return user;
    }

    /**
     * This method checks the user's login time limit.
     *
     * @param user - user entity
     * @return true or false will be returned based on login limit exceed
     */
    public boolean isLoginWithinTimeLimit(User user) {
        boolean isLoginWithinTimeLimit = false;
        if (Boolean.TRUE.equals(user.getIsBlocked())) {
            int invalidLoginAttempts = user.getInvalidLoginAttempts();
            Logger.logInfo("invalidLoginAttempts== isLoginLimitExceed " + invalidLoginAttempts);
            Date invalidLoginTime = DateUtil.formatDate(user.getInvalidLoginTime());
            Date currentDate = DateUtil.formatDate(new Date());
            long differenceInMinutes = DateUtil.getDateDiffInMinutes(invalidLoginTime, currentDate);
            if (differenceInMinutes <= loginTimeLimitInMinutes) {
                isLoginWithinTimeLimit = true;
            }
        }
        return isLoginWithinTimeLimit;
    }

    /*
     * This method returns the block status of the user.
     *
     * @param user - user entity
     * 
     * @return true or false will be returned based on the user account is blocked
     * or not.
     */
    private boolean updateAccBlockStatus(User user) {
        int invalidLoginAttempts = user.getInvalidLoginAttempts();
        boolean isBlocked = Boolean.FALSE;
        if (invalidLoginAttempts >= loginCountLimit) {
            Logger.logError(StringUtil.constructString(ErrorConstants.ERROR_INVALID_ATTEMPTS));
            throw new BadCredentialsException(ErrorConstants.ERROR_INVALID_ATTEMPTS);
        }
        if (invalidLoginAttempts >= Constants.ZERO) {
            invalidLoginAttempts++;
            if (invalidLoginAttempts == loginCountLimit) {
                setUserValues(user, invalidLoginAttempts, Boolean.TRUE, DateUtil.formatDate(new Date()), DateUtil.formatDate(new Date()));
                isBlocked = Boolean.TRUE;
            } else {
                setUserValues(user, invalidLoginAttempts, Boolean.FALSE, null, DateUtil.formatDate(new Date()));
                isBlocked = Boolean.FALSE;
            }
            userRepository.save(user);
        }
        return isBlocked;

    }

    /**
     * <p>
     * Convert the role collection into map. Map key as role name and value as
     * object.
     * </p>
     *
     * @param roles - Role collection to map.
     * @return - Map with role name as key and role object as value.
     */
    private Map<String, Role> getRoleAsMap(Set<Role> roles) {
        Map<String, Role> roleAsMap = new HashMap<>();
        roles.forEach(role -> roleAsMap.put(role.getName(), role));
        return roleAsMap;
    }

    /**
     * <p>
     * Returns <code>true</code> if this <Code>AuthenticationProvider</code>
     * supports the indicated <Code>Authentication</code> object.
     * </p>
     *
     * @param authentication - the class type of authentication is being passed
     *
     * @return <code>true</code> if the implementation can more closely evaluate the
     *         <code>Authentication</code> class presented
     */
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }

    /**
     * <p>
     * check whether the sequence is blank or not.
     * </p>
     *
     * @param charSequence - Check the charactersequence is blank.
     * @return true / false based on string isBlank.
     */
    private boolean isBlank(CharSequence charSequence) {
        int stringLength;
        if ((charSequence == null) || ((stringLength = charSequence.length()) == Constants.ZERO)) {
            return Boolean.TRUE;
        }
        for (int character = Constants.ZERO; character < stringLength; character++) {
            if (!Character.isWhitespace(charSequence.charAt(character))) {
                return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }

    /**
     * This method is used to check whether the login limit is exceeded.
     *
     * @param user - username of the user is passed
     * @return - true or false will be returned based on login limit exceed
     */
    public boolean isLoginLimitExceed(User user) {
        if (null == user) {
            return Boolean.FALSE;
        }
        int invalidLoginAttempts = user.getInvalidLoginAttempts();
        Date invalidLoginTime = DateUtil.formatDate(user.getInvalidLoginTime());
        Date currentDate = DateUtil.formatDate(new Date());
        long differenceInHours = DateUtil.getDiffInHours(currentDate, invalidLoginTime);
        if (differenceInHours >= loginTimeLimitInMinutes) {
            user.setInvalidLoginTime(currentDate);
            setUserValues(user, Constants.ONE, Boolean.FALSE, Boolean.TRUE);
        } else {
            if (invalidLoginAttempts >= loginCountLimit) {
                user.setBlockedDate(currentDate);
                setUserValues(user, Constants.ZERO, Boolean.TRUE, Boolean.FALSE);
                userRepository.save(user);
                return Boolean.TRUE;
            } else if (invalidLoginAttempts >= Constants.ZERO) {
                user.setInvalidLoginAttempts(++invalidLoginAttempts);
            }
        }
        userRepository.save(user);
        return Boolean.FALSE;
    }

    /**
     * This method is used to set user entity values.
     *
     * @param user                 - user entity
     * @param invalidLoginAttempts - invalid login attempts
     * @param isBlocked            - user blocked or not
     * @param isActive             - user active or not
     */
    private void setUserValues(User user, int invalidLoginAttempts, boolean isBlocked, Date blockedDate, Date invalidLoginTime) {
        user.setInvalidLoginAttempts(invalidLoginAttempts);
        user.setIsBlocked(isBlocked);
        user.setBlockedDate(blockedDate);
        user.setInvalidLoginTime(invalidLoginTime);
        Logger.logInfo("blocked date " + user.getBlockedDate());
    }

    /**
     * This method is used to set user entity values.
     *
     * @param user                 - user entity
     * @param invalidLoginAttempts - invalid login attempts
     * @param isBlocked            - user blocked or not
     * @param isActive             - user active or not
     */
    private void setUserValues(User user, int invalidLoginAttempts, boolean isBlocked, boolean isActive) {
        user.setInvalidLoginAttempts(invalidLoginAttempts);
        user.setIsBlocked(isBlocked);
        user.setActive(isActive);
    }    
}
