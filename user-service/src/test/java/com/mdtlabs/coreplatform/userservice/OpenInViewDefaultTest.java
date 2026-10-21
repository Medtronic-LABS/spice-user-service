package com.mdtlabs.coreplatform.userservice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

/**
 * Open-in-view must stay off by default: every read path initialises what it returns inside a service transaction
 * (see {@code UserTransactionExecutor}), so it is safe, and keeping it on pins a pooled connection for the whole
 * request, including the Feign fan-out.
 */
class OpenInViewDefaultTest {

    @Test
    void openInViewDefaultsToFalseAndStaysOverridableByEnvironment() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"));

        assertEquals("${JPA_OPEN_IN_VIEW:false}", yaml.getObject().getProperty("spring.jpa.open-in-view"));
    }
}
