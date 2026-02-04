package com.example.api.controller;

import com.example.api.TestcontainersConfiguration;
import com.example.api.client.ProductDetailsClient;
import com.example.api.dto.ProductResponse;
import com.example.api.model.PricingInfo;
import com.example.api.repository.PricingRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ProductController.
 * Tests the full request/response cycle with MongoDB (via Testcontainers).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PricingRepository pricingRepository;

    @LocalServerPort
    private int port;

    @Autowired
    private ProductDetailsClient productDetailsClient;

    @BeforeEach
    void setUp() {
        // Update the WebClient base URL to use the random port
        productDetailsClient.setBaseUrl("http://localhost:" + port);
        
        // Clear and reinitialize pricing data for each test
        pricingRepository.deleteAll();
        
        // Add test pricing data
        pricingRepository.save(new PricingInfo("PROD-001", new BigDecimal("79.99"), "USD"));
        pricingRepository.save(new PricingInfo("PROD-002", new BigDecimal("149.99"), "USD"));
        pricingRepository.save(new PricingInfo("PROD-003", new BigDecimal("49.99"), "USD"));
    }

    @Nested
    @DisplayName("GET /api/products/{productId}")
    class GetProduct {

        @Test
        @DisplayName("should return aggregated product response for valid product ID")
        void shouldReturnProductForValidId() throws Exception {
            mockMvc.perform(get("/api/products/PROD-001"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.productId", is("PROD-001")))
                    .andExpect(jsonPath("$.name", is("Wireless Headphones")))
                    .andExpect(jsonPath("$.price", is(79.99)))
                    .andExpect(jsonPath("$.currency", is("USD")));
        }

        @Test
        @DisplayName("should return 404 when product ID not found in internal API")
        void shouldReturn404WhenProductNotFound() throws Exception {
            mockMvc.perform(get("/api/products/INVALID-001"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Product Not Found")))
                    .andExpect(jsonPath("$.message", containsString("Product not found")));
        }

        @Test
        @DisplayName("should return 404 when pricing not found for valid product")
        void shouldReturn404WhenPricingNotFound() throws Exception {
            // PROD-004 exists in mock catalog but we didn't add pricing for it
            mockMvc.perform(get("/api/products/PROD-004"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Product Not Found")))
                    .andExpect(jsonPath("$.message", containsString("Pricing not found")));
        }

        @Test
        @DisplayName("should return correct data for multiple products")
        void shouldReturnCorrectDataForMultipleProducts() throws Exception {
            // Test PROD-001
            mockMvc.perform(get("/api/products/PROD-001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is("Wireless Headphones")))
                    .andExpect(jsonPath("$.price", is(79.99)));

            // Test PROD-002
            mockMvc.perform(get("/api/products/PROD-002"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is("Mechanical Keyboard")))
                    .andExpect(jsonPath("$.price", is(149.99)));

            // Test PROD-003
            mockMvc.perform(get("/api/products/PROD-003"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name", is("USB-C Hub")))
                    .andExpect(jsonPath("$.price", is(49.99)));
        }
    }

    @Nested
    @DisplayName("PUT /api/products/{productId}")
    class UpdateProductPricing {

        @Test
        @DisplayName("should update pricing and return updated product response")
        void shouldUpdatePricing() throws Exception {
            String requestBody = """
                    {
                        "price": 89.99,
                        "currency": "USD"
                    }
                    """;

            mockMvc.perform(put("/api/products/PROD-001")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.productId", is("PROD-001")))
                    .andExpect(jsonPath("$.name", is("Wireless Headphones")))
                    .andExpect(jsonPath("$.price", is(89.99)))
                    .andExpect(jsonPath("$.currency", is("USD")));

            // Verify the update persisted
            mockMvc.perform(get("/api/products/PROD-001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.price", is(89.99)));
        }

        @Test
        @DisplayName("should create pricing for product without existing pricing")
        void shouldCreatePricingForNewProduct() throws Exception {
            // PROD-004 exists in mock catalog but has no pricing
            String requestBody = """
                    {
                        "price": 99.99,
                        "currency": "EUR"
                    }
                    """;

            mockMvc.perform(put("/api/products/PROD-004")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.productId", is("PROD-004")))
                    .andExpect(jsonPath("$.name", is("Webcam HD")))
                    .andExpect(jsonPath("$.price", is(99.99)))
                    .andExpect(jsonPath("$.currency", is("EUR")));

            // Verify the pricing was created
            mockMvc.perform(get("/api/products/PROD-004"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.price", is(99.99)));
        }

        @Test
        @DisplayName("should return 404 when updating pricing for non-existent product")
        void shouldReturn404WhenProductNotFound() throws Exception {
            String requestBody = """
                    {
                        "price": 99.99,
                        "currency": "USD"
                    }
                    """;

            mockMvc.perform(put("/api/products/INVALID-001")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Product Not Found")));
        }

        @Test
        @DisplayName("should return 400 when price is missing")
        void shouldReturn400WhenPriceMissing() throws Exception {
            String requestBody = """
                    {
                        "currency": "USD"
                    }
                    """;

            mockMvc.perform(put("/api/products/PROD-001")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 when price is negative")
        void shouldReturn400WhenPriceNegative() throws Exception {
            String requestBody = """
                    {
                        "price": -10.00,
                        "currency": "USD"
                    }
                    """;

            mockMvc.perform(put("/api/products/PROD-001")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 400 when currency is missing")
        void shouldReturn400WhenCurrencyMissing() throws Exception {
            String requestBody = """
                    {
                        "price": 99.99
                    }
                    """;

            mockMvc.perform(put("/api/products/PROD-001")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Internal API /internal/products/{productId}")
    class InternalApi {

        @Test
        @DisplayName("should return product details from mock internal API")
        void shouldReturnProductDetails() throws Exception {
            mockMvc.perform(get("/internal/products/PROD-001"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.productId", is("PROD-001")))
                    .andExpect(jsonPath("$.name", is("Wireless Headphones")))
                    .andExpect(jsonPath("$.description", containsString("noise-canceling")))
                    .andExpect(jsonPath("$.category", is("Electronics")));
        }

        @Test
        @DisplayName("should return 404 for non-existent product in internal API")
        void shouldReturn404ForNonExistentProduct() throws Exception {
            mockMvc.perform(get("/internal/products/INVALID-001"))
                    .andExpect(status().isNotFound());
        }
    }
}
