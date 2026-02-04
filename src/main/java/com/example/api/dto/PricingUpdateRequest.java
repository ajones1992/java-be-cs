package com.example.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Request body for updating product pricing.
 * Used in PUT /api/products/{productId} endpoint.
 *
 * <p>Example JSON:
 * <pre>
 * {
 *     "price": 89.99,
 *     "currency": "USD"
 * }
 * </pre>
 *
 * @see com.example.api.controller.ProductController#updateProductPricing
 */
public record PricingUpdateRequest(
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be positive")
        BigDecimal price,

        @NotBlank(message = "Currency is required")
        String currency
) {
    /**
     * Creates a new pricing update request.
     *
     * @param price    the new price (must be positive)
     * @param currency the currency code (e.g., "USD", "EUR")
     */
    public PricingUpdateRequest {
        // Compact constructor for validation or normalization if needed
    }
}
