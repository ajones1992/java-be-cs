package com.example.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Basic application context test.
 * Verifies that the Spring Boot application context loads successfully.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class ApplicationTests {

    @Test
    void contextLoads() {
        // This test verifies that the application context loads successfully
        // with all beans properly configured including:
        // - ProductController
        // - ProductDetailsController (mock internal API)
        // - ProductService
        // - ProductDetailsClient
        // - PricingRepository
        // - MongoDB (via Testcontainers)
    }
}
