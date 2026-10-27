package com.mdtlabs.coreplatform.userservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import feign.Request;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * <p>
 * FeignConfigTest class used to test all possible positive
 * and negative cases for all methods and conditions used in FeignConfig class.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FeignConfigTest {

    private static final String CONNECTION_TIME_OUT = "connectionTimeOut";
    private static final String READ_TIME_OUT = "readTimeOut";

    @Test
    void requestOptions() {
        FeignConfig feignConfig = new FeignConfig();
        ReflectionTestUtils.setField(feignConfig, CONNECTION_TIME_OUT, 5000);
        ReflectionTestUtils.setField(feignConfig, READ_TIME_OUT, 60000);

        Request.Options options = feignConfig.requestOptions();

        assertEquals(5000, options.connectTimeoutMillis());
        assertEquals(60000, options.readTimeoutMillis());
    }

    /**
     * An unreachable backend must fail inside a few seconds instead of parking a Tomcat thread for the
     * length of a TCP connect give-up (UHIS-2987). The defaults stay overridable per environment.
     */
    @Test
    void feignTimeoutsDefaultToFastFailAndStayOverridableByEnvironment() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"));

        assertEquals("${FEIGN_CONNECT_TIMEOUT_MS:5000}", yaml.getObject().getProperty("app.connectionTimeOut"));
        assertEquals("${FEIGN_READ_TIMEOUT_MS:60000}", yaml.getObject().getProperty("app.readTimeOut"));
    }

    /**
     * Bulk FHIR writes (activateDeactivateUsers, deleteUsers, activateDeactivateOrganization) can outlast the
     * global read timeout, so the fhir-service client keeps a longer one. Spring Cloud OpenFeign applies this
     * property after {@link FeignConfig#requestOptions()}, and the connect timeout it leaves unset still comes
     * from that bean - so the fast-fail connect behaviour is not lost for this client.
     */
    @Test
    void fhirServiceClientOverridesOnlyTheReadTimeout() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"));

        assertEquals("${FHIR_SERVICE_READ_TIMEOUT_MS:120000}",
                yaml.getObject().getProperty("spring.cloud.openfeign.client.config.fhir-service.read-timeout"));
        assertNull(yaml.getObject().getProperty("spring.cloud.openfeign.client.config.fhir-service.connect-timeout"));
    }
}
