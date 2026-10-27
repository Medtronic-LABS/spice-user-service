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
     * <p>
     * This class is component-scanned, so these options are the default for <b>every</b> Feign client
     * in this service - including the ones that do not name {@code FeignConfig} in their
     * {@code configuration} attribute. A single client can still opt out of either value through
     * {@code spring.cloud.openfeign.client.config.<clientName>.connect-timeout/read-timeout}: Spring
     * Cloud OpenFeign applies this bean first and the property-based configuration afterwards, and a
     * timeout that the properties leave unset falls back to the value set here (see
     * {@code FeignClientFactoryBean#configureFeign}, {@code defaultToProperties} defaults to true).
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