package com.vacationoptimizer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vacationoptimizer.config.TestSecurityConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    classes = VacationPreferencesApplication.class
)
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Import(TestSecurityConfiguration.class)
@Transactional
public abstract class BaseIntegrationTest {

    @LocalServerPort
    protected int port;

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    protected String baseUrl;

    @BeforeEach
    protected void setUp() {
        baseUrl = "http://localhost:" + port;
    }

    protected String getTestUserId() {
        return "test-user-123";
    }

    protected String getTestUserEmail() {
        return "test@example.com";
    }

    protected String asJson(Object object) throws Exception {
        return objectMapper.writeValueAsString(object);
    }

    protected <T> T fromJson(String json, Class<T> clazz) throws Exception {
        return objectMapper.readValue(json, clazz);
    }
}