package com.mdtlabs.coreplatform.spiceadminservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
public class RestTemplateConfig {

    @Value("${app.connectionTimeOut:30000}")
    private Long connectionTimeOut;

    @Value("${app.readTimeOut:30000}")
    private Long readTimeOut;

    @Bean
    public RestTemplate getRestTemplate(RestTemplateResponseErrorHandler restTemplateResponseErrorHandler) {
        RestTemplateBuilder restTemplateBuilder= new RestTemplateBuilder()
            .setConnectTimeout(Duration.ofMillis(connectionTimeOut))
            .setReadTimeout(Duration.ofMillis(readTimeOut))
            .errorHandler(restTemplateResponseErrorHandler);
        return  restTemplateBuilder.build();
    }
}