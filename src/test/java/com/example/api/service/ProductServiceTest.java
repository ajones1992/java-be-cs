package com.example.api.service;

import com.example.api.client.ProductDetailsClient;
import com.example.api.dto.ProductDetailsResponse;
import com.example.api.dto.ProductResponse;
import com.example.api.exception.ProductNotFoundException;
import com.example.api.model.PricingInfo;
import com.example.api.repository.PricingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ProductService}.
 *
 * <p>Tests the business logic in isolation using mocks for external dependencies.
 * Covers both success and error scenarios for all service methods.
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductDetailsClient productDetailsClient;

    @Mock
    private PricingRepository pricingRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productDetailsClient, pricingRepository);
    }

    @Nested
    @DisplayName("getProductById")
    class GetProductById {

        @Test
        @DisplayName("should return combined product response when both sources have data")
        void shouldReturnCombinedResponse() {
            // Given
            String productId = "PROD-001";

            ProductDetailsResponse details = new ProductDetailsResponse(
                    productId, "Wireless Headphones", "Premium headphones", "Electronics");

            PricingInfo pricing = new PricingInfo(productId, new BigDecimal("79.99"), "USD");

            when(productDetailsClient.getProductDetails(productId)).thenReturn(details);
            when(pricingRepository.findByProductId(productId)).thenReturn(Optional.of(pricing));

            // When
            ProductResponse response = productService.getProductById(productId);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getProductId()).isEqualTo(productId);
            assertThat(response.getName()).isEqualTo("Wireless Headphones");
            assertThat(response.getPrice()).isEqualByComparingTo(new BigDecimal("79.99"));
            assertThat(response.getCurrency()).isEqualTo("USD");

            verify(productDetailsClient).getProductDetails(productId);
            verify(pricingRepository).findByProductId(productId);
        }

        @Test
        @DisplayName("should throw ProductNotFoundException when product details not found")
        void shouldThrowWhenProductDetailsNotFound() {
            // Given
            String productId = "INVALID-001";

            when(productDetailsClient.getProductDetails(productId))
                    .thenThrow(new ProductNotFoundException("Product not found: " + productId, productId));

            // When/Then
            assertThatThrownBy(() -> productService.getProductById(productId))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessageContaining("Product not found");

            verify(productDetailsClient).getProductDetails(productId);
            verify(pricingRepository, never()).findByProductId(any());
        }

        @Test
        @DisplayName("should throw ProductNotFoundException when pricing not found")
        void shouldThrowWhenPricingNotFound() {
            // Given
            String productId = "PROD-001";

            ProductDetailsResponse details = new ProductDetailsResponse(
                    productId, "Wireless Headphones", "Premium headphones", "Electronics");

            when(productDetailsClient.getProductDetails(productId)).thenReturn(details);
            when(pricingRepository.findByProductId(productId)).thenReturn(Optional.empty());

            // When/Then
            assertThatThrownBy(() -> productService.getProductById(productId))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessageContaining("Pricing not found");

            verify(productDetailsClient).getProductDetails(productId);
            verify(pricingRepository).findByProductId(productId);
        }
    }

    @Nested
    @DisplayName("updateProductPricing")
    class UpdateProductPricing {

        @Test
        @DisplayName("should update existing pricing and return combined response")
        void shouldUpdateExistingPricing() {
            // Given
            String productId = "PROD-001";
            BigDecimal newPrice = new BigDecimal("99.99");
            String currency = "USD";

            ProductDetailsResponse details = new ProductDetailsResponse(
                    productId, "Wireless Headphones", "Premium headphones", "Electronics");

            PricingInfo existingPricing = new PricingInfo(productId, new BigDecimal("79.99"), "USD");
            PricingInfo updatedPricing = new PricingInfo(productId, newPrice, currency);

            when(productDetailsClient.getProductDetails(productId)).thenReturn(details);
            when(pricingRepository.findByProductId(productId)).thenReturn(Optional.of(existingPricing));
            when(pricingRepository.save(any(PricingInfo.class))).thenReturn(updatedPricing);

            // When
            ProductResponse response = productService.updateProductPricing(productId, newPrice, currency);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getProductId()).isEqualTo(productId);
            assertThat(response.getName()).isEqualTo("Wireless Headphones");
            assertThat(response.getPrice()).isEqualByComparingTo(newPrice);
            assertThat(response.getCurrency()).isEqualTo(currency);

            verify(productDetailsClient).getProductDetails(productId);
            verify(pricingRepository).findByProductId(productId);
            verify(pricingRepository).save(any(PricingInfo.class));
        }

        @Test
        @DisplayName("should create new pricing when none exists")
        void shouldCreateNewPricing() {
            // Given
            String productId = "PROD-001";
            BigDecimal price = new BigDecimal("79.99");
            String currency = "USD";

            ProductDetailsResponse details = new ProductDetailsResponse(
                    productId, "Wireless Headphones", "Premium headphones", "Electronics");

            PricingInfo newPricing = new PricingInfo(productId, price, currency);

            when(productDetailsClient.getProductDetails(productId)).thenReturn(details);
            when(pricingRepository.findByProductId(productId)).thenReturn(Optional.empty());
            when(pricingRepository.save(any(PricingInfo.class))).thenReturn(newPricing);

            // When
            ProductResponse response = productService.updateProductPricing(productId, price, currency);

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getProductId()).isEqualTo(productId);
            assertThat(response.getPrice()).isEqualByComparingTo(price);

            verify(pricingRepository).save(any(PricingInfo.class));
        }

        @Test
        @DisplayName("should throw ProductNotFoundException when product doesn't exist")
        void shouldThrowWhenProductNotFound() {
            // Given
            String productId = "INVALID-001";
            BigDecimal price = new BigDecimal("79.99");
            String currency = "USD";

            when(productDetailsClient.getProductDetails(productId))
                    .thenThrow(new ProductNotFoundException("Product not found: " + productId, productId));

            // When/Then
            assertThatThrownBy(() -> productService.updateProductPricing(productId, price, currency))
                    .isInstanceOf(ProductNotFoundException.class)
                    .hasMessageContaining("Product not found");

            verify(productDetailsClient).getProductDetails(productId);
            verify(pricingRepository, never()).save(any());
        }
    }
}
