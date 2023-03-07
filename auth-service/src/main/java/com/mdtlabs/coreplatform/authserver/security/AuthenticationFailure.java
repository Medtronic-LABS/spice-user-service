package com.mdtlabs.coreplatform.authserver.security;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.common.Constants;

/**
 * <p>
 * <tt>AuthenticationFailure</tt> Extended SimpleUrlAuthenticationFailureHandler
 * to Send failure response.
 * </p>
 *
 * @since 30 Jun 2022
 * @author Vigneshkumar
 */
public class AuthenticationFailure extends SimpleUrlAuthenticationFailureHandler {

	/**
	 * This method sends response incase of authentication failure.
	 * 
	 */
	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
		AuthenticationException exception) throws IOException, ServletException {
		Map<String, String> responseBody = new HashMap<>();
		responseBody.put(Constants.MESSAGE, exception.getMessage());
		response.setContentType(Constants.CONTENT_TYPE);
		response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
		response.getWriter().write(new ObjectMapper().writeValueAsString(responseBody));
	}
}
