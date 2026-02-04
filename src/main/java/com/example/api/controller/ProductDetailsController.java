package com.example.api.controller;

import com.example.api.dto.ProductDetailsResponse;
import com.example.api.exception.ProductNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Mock controller simulating the internal Product Details API.
 *
 * <p>In a real system, this would be a separate microservice. This controller
 * provides product metadata (name, description, category) and is called by
 * the {@link com.example.api.client.ProductDetailsClient} via HTTP.
 *
 * <h2>Mock Data</h2>
 * <p>Contains 5 sample products:
 * <ul>
 *   <li>PROD-001: Wireless Headphones</li>
 *   <li>PROD-002: Mechanical Keyboard</li>
 *   <li>PROD-003: USB-C Hub</li>
 *   <li>PROD-004: Webcam HD</li>
 *   <li>PROD-005: Monitor Stand</li>
 * </ul>
 *
 * @see ProductDetailsResponse
 */
@RestController
@RequestMapping("/internal/products")
public class ProductDetailsController {

    private static final Logger logger = LoggerFactory.getLogger(ProductDetailsController.class);

    /**
     * Mock product data store - simulates an external product catalog.
     * In production, this would be a database or external service.
     */
    private static final Map<String, ProductDetailsResponse> PRODUCT_CATALOG = Map.of(
            "PROD-001", new ProductDetailsResponse(
                    "PROD-001",
                    "Wireless Headphones",
                    "Premium noise-canceling wireless headphones with 30-hour battery life",
                    "Electronics"
            ),
            "PROD-002", new ProductDetailsResponse(
                    "PROD-002",
                    "Mechanical Keyboard",
                    "RGB mechanical gaming keyboard with Cherry MX switches",
                    "Electronics"
            ),
            "PROD-003", new ProductDetailsResponse(
                    "PROD-003",
                    "USB-C Hub",
                    "7-in-1 USB-C multiport adapter with HDMI, USB-A, and SD card reader",
                    "Accessories"
            ),
            "PROD-004", new ProductDetailsResponse(
                    "PROD-004",
                    "Webcam HD",
                    "1080p HD webcam with built-in microphone and auto-focus",
                    "Electronics"
            ),
            "PROD-005", new ProductDetailsResponse(
                    "PROD-005",
                    "Monitor Stand",
                    "Adjustable aluminum monitor stand with cable management",
                    "Accessories"
            )
    );

    /**
     * Get product details by ID.
     *
     * <p>This endpoint simulates the internal product details API.
     *
     * @param productId the product identifier (e.g., "PROD-001")
     * @return product details including name, description, and category
     * @throws ProductNotFoundException if the product is not found in the catalog
     */
    @GetMapping("/{productId}")
    public ResponseEntity<ProductDetailsResponse> getProductDetails(@PathVariable String productId) {
        logger.debug("Internal API: GET /internal/products/{} - Fetching product details", productId);

        ProductDetailsResponse product = PRODUCT_CATALOG.get(productId);

        if (product == null) {
            logger.warn("Internal API: Product not found: {}", productId);
            throw new ProductNotFoundException("Product not found: " + productId, productId);
        }

        logger.debug("Internal API: Found product: {}", product.name());
        return ResponseEntity.ok(product);
    }
}
