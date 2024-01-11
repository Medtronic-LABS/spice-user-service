package com.mdtlabs.coreplatform.authservice.authenticationserver;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.commonservice.common.Constants;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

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
