package com.mdtlabs.coreplatform.authservice.service;

import java.util.List;
import java.util.Map;

import com.mdtlabs.coreplatform.commonservice.common.model.entity.User;

/**
 * This an interface class for UserToken entity
 *
 * @author Jeyaharini T A
 */
public interface UserTokenService {

	/**
	 * To save the UserToken
	 * 
	 * @param authToken
	 */
	public void saveUserToken(String authToken, String username, String client, long userId);

	/**
	 * <p>
	 * This method used to delete all UserTokens by given authToken.
	 * </p>
	 *
	 * @param authToken
	 * @param userId
	 * @param redisKey
	 */
	void deleteUserTokenByToken(String redisKey, String token); 
	
	/**
	 * <p>
	 * Deletes an user token.
	 * </p>
	 * 
	 * @param username - user email ID
	 * @param userId - user ID
	 */
    public void deleteUserTokenByUserName(String username, Long userId);

	/**
	 * <p>
	 * Deletes an user token.
	 * </p>
	 * 
	 * @param username - user email ID
	 * @param userId - user ID
	 */
	public void deleteUsersToken(Map<Long, String> usernameIdMap);

}