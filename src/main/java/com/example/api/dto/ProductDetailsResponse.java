package com.example.api.dto;

/**
 * DTO representing the response from the internal Product Details API.
 *
 * <p>Contains product metadata including name, description, and category.
 * This data is fetched from the mock internal API at {@code /internal/products/{productId}}.
 *
 * <p>Example JSON:
 * <pre>
 * {
 *     "productId": "PROD-001",
 *     "name": "Wireless Headphones",
 *     "description": "Premium noise-canceling wireless headphones",
 *     "category": "Electronics"
 * }
 * </pre>
 *
 * @param productId   the unique product identifier
 * @param name        the product name
 * @param description the product description
 * @param category    the product category
 * @see com.example.api.controller.ProductDetailsController
 * @see com.example.api.client.ProductDetailsClient
 */
public record ProductDetailsResponse(
        String productId,
        String name,
        String description,
        String category
) {
    /**
     * Creates a new ProductDetailsResponse.
     *
     * @param productId   the unique product identifier
     * @param name        the product name
     * @param description the product description
     * @param category    the product category
     */
    public ProductDetailsResponse {
        // Compact constructor - validation could be added here if needed
    }
}
