package com.mdtlabs.coreplatform.userservice;

import feign.Request;
import feign.RequestInterceptor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.InternalAssertionContextHolder;

/**
 * <p>
 * Configuration class for Feign client settings.
 * </p>
 *
 * @author Praveen Created on 13th May 2024
 */
@Configuration
public class FeignConfig {

    @Value("${app.connectionTimeOut:30000}")
    private Integer connectionTimeOut;

    @Value("${app.readTimeOut:30000}")
    private Integer readTimeOut;

    /**
     * <p>
     * Configures the request options for Feign clients.
     * This method sets the connection timeout and read timeout for requests made by Feign clients.
     * The timeout values are configurable through application properties.
     * </p>
     *
     * @return A configured Request.Options object with specified connection and read timeouts.
     */
    @Bean
    public Request.Options requestOptions() {
        return new Request.Options(connectionTimeOut, readTimeOut); // Connect and read timeout in milliseconds
    }

    /**
     * Attaches {@link Constants#HEADER_INTERNAL_ASSERTION} - when {@link InternalAssertionContextHolder}
     * has been set for the current thread - onto this outbound Feign call, so fhir-mapper can
     * authenticate the request via {@code AuthenticationFilter}'s internal-assertion fast path instead
     * of round-tripping to auth-service for a full token validation on every parallel call.
     */
    @Bean
    public RequestInterceptor internalAssertionHeaderInterceptor() {
        return requestTemplate -> {
            String internalAssertion = InternalAssertionContextHolder.get();
            if (StringUtils.isNotBlank(internalAssertion)) {
                requestTemplate.header(Constants.HEADER_INTERNAL_ASSERTION, internalAssertion);
            }
        };
    }
}