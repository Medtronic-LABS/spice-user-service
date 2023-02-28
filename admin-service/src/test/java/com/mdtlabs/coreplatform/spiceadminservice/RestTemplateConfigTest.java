package com.mdtlabs.coreplatform.spiceadminservice;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class RestTemplateConfigTest {
    @InjectMocks
    RestTemplateConfig restTemplateConfig;

    @Test
    void getRestTemplate() {
        //given
        RestTemplateResponseErrorHandler restTemplateResponseErrorHandler = new RestTemplateResponseErrorHandler();
        ReflectionTestUtils.setField(restTemplateConfig, "connectionTimeOut", 1L);
        ReflectionTestUtils.setField(restTemplateConfig, "readTimeOut", 1L);

        //then
        RestTemplate restTemplate = restTemplateConfig.getRestTemplate(restTemplateResponseErrorHandler);
        assertNotNull(restTemplate);
    }
}