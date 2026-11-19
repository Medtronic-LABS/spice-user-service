package com.mdtlabs.coreplatform.userservice.it;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdtlabs.coreplatform.commonservice.apiinterface.AuthServiceApiInterface;
import com.mdtlabs.coreplatform.commonservice.common.Constants;
import com.mdtlabs.coreplatform.commonservice.common.contexts.UserContextHolder;
import com.mdtlabs.coreplatform.commonservice.common.model.dto.UserContextDTO;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Country;
import com.mdtlabs.coreplatform.commonservice.common.model.entity.Role;
import com.mdtlabs.coreplatform.userservice.UserserviceApplication;
import com.mdtlabs.coreplatform.userservice.apiinterface.AdminServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.FhirServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.NotificationInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.OfflineServiceApiInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.ShortUrlInterface;
import com.mdtlabs.coreplatform.userservice.apiinterface.SupersetUserURIInterface;

/**
 * <p>
 * Base for real-persistence integration tests (named *IT so the default {@code mvn test} skips them; they need
 * Docker). It boots the whole application against a throw-away Postgres that Flyway migrates, with
 * {@code spring.jpa.open-in-view=false}. Test methods run <b>without</b> a surrounding transaction and requests go
 * through MockMvc (which installs the open-in-view interceptor when it is enabled), so every repository call gets
 * its own short-lived session and the response is serialised after the service transaction has closed, exactly like
 * a controller thread in production with open-in-view disabled: any lazy association that was not initialised
 * inside a service transaction fails with LazyInitializationException.
 * </p>
 */
@SpringBootTest(classes = UserserviceApplication.class, properties = {
        "spring.jpa.open-in-view=false",
        "spring.main.allow-bean-definition-overriding=true",
        "app.admin-service=http://localhost:1",
        "app.auth-service=http://localhost:1",
        "app.fhir-service=http://localhost:1",
        "app.notification-service=http://localhost:1",
        "app.offline-service=http://localhost:1",
        "app.sms-reset-url=http://localhost",
        "app.domain-name=localhost",
        "app.environment=it",
        "app.superset-login-username=it",
        "app.superset-login-password=it",
        "app.superset-url=http://localhost:1",
        "app.superset-enable=false",
        "app.supportMail=support@example.com",
        "app.app-version=it",
        "app.shorten-app-url=http://localhost:1",
        "app.shorten-app-token=it",
        "app.shorten-app=it",
        "superset-enable=false",
        "auth-service=http://localhost:1"
})
@AutoConfigureMockMvc(addFilters = false)
abstract class AbstractUserServiceIT {

    private static final String POSTGRES_IMAGE = "postgres:16-alpine";

    private static final String REDIS_IMAGE = "redis:7-alpine";

    private static final int REDIS_PORT = 6379;

    // started once for the whole run (Ryuk removes them): the Spring context is cached across the IT classes, so the
    // containers must outlive any single class
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer(POSTGRES_IMAGE);

    static final GenericContainer<?> REDIS = new GenericContainer<>(REDIS_IMAGE).withExposedPorts(REDIS_PORT);

    static {
        POSTGRES.start();
        REDIS.start();
    }

    @DynamicPropertySource
    static void datasourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(REDIS_PORT));
        registry.add("spring.flyway.url", POSTGRES::getJdbcUrl);
        registry.add("spring.flyway.user", POSTGRES::getUsername);
        registry.add("spring.flyway.password", POSTGRES::getPassword);
        // These tests rely on the roles, country and super user that the migrations seed.
        registry.add("app.flyway.baseline-on-empty", () -> "false");
    }

    @MockitoBean
    protected AdminServiceApiInterface adminServiceApiInterface;

    @MockitoBean
    protected FhirServiceApiInterface fhirServiceApiInterface;

    @MockitoBean
    protected NotificationInterface notificationInterface;

    @MockitoBean
    protected AuthServiceApiInterface authServiceApiInterface;

    @MockitoBean
    protected OfflineServiceApiInterface offlineServiceApiInterface;

    @MockitoBean
    protected SupersetUserURIInterface supersetUserURIInterface;

    @MockitoBean
    protected ShortUrlInterface shortUrlInterface;

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    private RedisConnectionFactory redisConnectionFactory;

    protected UserItData data;

    @BeforeEach
    void setUpUserContext() {
        data = new UserItData(jdbc);
        // the cached parent/child tenant map must not hide the organizations the test inserts
        try (RedisConnection connection = redisConnectionFactory.getConnection()) {
            connection.serverCommands().flushAll();
        }
        asSuperUser(Constants.CLIENT_WEB);
    }

    @AfterEach
    void clearUserContext() {
        UserContextHolder.clear();
    }

    /**
     * Makes the seeded super user the caller, the same thing the authentication filter does per request.
     */
    protected void asSuperUser(String client) {
        UserContextDTO context = new UserContextDTO();
        context.setId(UserItData.SUPER_USER_ID);
        context.setTenantId(UserItData.SEED_TENANT_ID);
        context.setClient(client);
        context.setAuthorization("it-token");
        context.setActive(true);
        context.setIsSuperUser(true);
        Role superUser = new Role(UserItData.ROLE_SUPER_USER, Constants.ROLE_SUPER_USER);
        superUser.setSuiteAccessName(Constants.CLIENT_ADMIN);
        context.setRoles(List.of(superUser));
        Country country = new Country();
        country.setId(UserItData.COUNTRY_ID);
        context.setCountry(country);
        UserContextHolder.setUserDto(context);
    }

    /**
     * Calls the endpoint through the MVC stack and parses the serialised body. The response is written by Jackson
     * after the service call (and any service transaction) has finished, which is what exposes lazy associations that
     * were not initialised.
     */
    protected JsonNode post(String path, Object body) throws Exception {
        return postRaw(path, objectMapper.writeValueAsString(body));
    }

    /**
     * Same as {@link #post(String, Object)} for endpoints that take the request body as plain text.
     */
    protected JsonNode postRaw(String path, String rawBody) throws Exception {
        MvcResult result = mockMvc.perform(MockMvcRequestBuilders.post(path)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(rawBody))
                .andReturn();
        if (result.getResolvedException() != null) {
            throw new AssertionError("POST " + path + " failed: " + result.getResolvedException(), result.getResolvedException());
        }
        String content = result.getResponse().getContentAsString();
        if (result.getResponse().getStatus() >= 400) {
            throw new AssertionError("POST " + path + " returned " + result.getResponse().getStatus() + ": " + content);
        }
        return content.isEmpty() ? objectMapper.nullNode() : objectMapper.readTree(content);
    }
}
