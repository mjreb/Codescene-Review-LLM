package com.agentapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Spring Boot integration test to verify the application context loads successfully.
 */
@SpringBootTest
@ActiveProfiles("test")
class SpringBootIntegrationTest {

    @Test
    void contextLoads() {
        // This test verifies that the Spring context loads successfully
        // with all our configuration and beans
    }
}
