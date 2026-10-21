package com.mdtlabs.coreplatform.authservice.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySourcesPropertyResolver;
import org.springframework.core.io.ClassPathResource;

/**
 * <p>
 * Guards the explicit {@code spring.jpa.open-in-view} setting of application.yml: it must default to {@code false}
 * and stay overridable through the {@code JPA_OPEN_IN_VIEW} environment variable, while
 * {@code hibernate.enable_lazy_load_no_trans} (needed by the login success handler) must stay enabled.
 * </p>
 */
class JpaOpenInViewConfigTest {

    private static final String APPLICATION_YML = "application.yml";
    private static final String OPEN_IN_VIEW = "spring.jpa.open-in-view";
    private static final String OPEN_IN_VIEW_ENV = "JPA_OPEN_IN_VIEW";
    private static final String LAZY_LOAD_NO_TRANS = "spring.jpa.properties.hibernate.enable_lazy_load_no_trans";

    @Test
    void openInViewDefaultsToFalse() {
        assertEquals("false", resolve(Map.of()));
    }

    @Test
    void openInViewCanBeOverriddenByEnvironmentVariable() {
        assertEquals("true", resolve(Map.of(OPEN_IN_VIEW_ENV, "true")));
    }

    @Test
    void lazyLoadNoTransStaysEnabledForTheSecurityFilterChainLogin() {
        assertEquals("true", resolve(Map.of(), LAZY_LOAD_NO_TRANS));
    }

    private String resolve(Map<String, Object> environment) {
        return resolve(environment, OPEN_IN_VIEW);
    }

    private String resolve(Map<String, Object> environment, String key) {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource(APPLICATION_YML));
        MutablePropertySources sources = new MutablePropertySources();
        sources.addFirst(new MapPropertySource("environment", environment));
        sources.addLast(new PropertiesPropertySource("application", yaml.getObject()));
        return new PropertySourcesPropertyResolver(sources).getProperty(key);
    }
}
