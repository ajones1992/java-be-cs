package com.example.api.controller;

import com.example.api.dto.PricingUpdateRequest;
import com.example.api.dto.ProductResponse;
import com.example.api.service.ProductService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Product operations.
 *
 * <p>This controller provides the public API endpoints for retrieving and updating
 * product information. It aggregates data from the internal Product Details API
 * and the MongoDB pricing store.
 *
 * <h2>Endpoints</h2>
 * <ul>
 *   <li>{@code GET /api/products/{productId}} - Get aggregated product info</li>
 *   <li>{@code PUT /api/products/{productId}} - Update product pricing</li>
 * </ul>
 *
 * @see ProductService
 * @see ProductResponse
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    /**
     * Creates a new ProductController with the specified service.
     *
     * @param productService the service for product operations
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Get product information by ID.
     *
     * <p>Aggregates data from the internal product API (name, description, category)
     * and the pricing data store (price, currency).
     *
     * @param productId the product identifier (e.g., "PROD-001")
     * @return ResponseEntity containing the aggregated ProductResponse
     * @throws com.example.api.exception.ProductNotFoundException if product or pricing not found
     */
    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProduct(@PathVariable String productId) {
        logger.debug("GET /api/products/{} - Fetching product", productId);
        ProductResponse response = productService.getProductById(productId);
        return ResponseEntity.ok(response);
    }

    /**
     * Update product pricing.
     *
     * <p>Updates the price and currency for an existing product. If no pricing
     * record exists, a new one will be created.
     *
     * @param productId the product identifier (e.g., "PROD-001")
     * @param request   the pricing update request containing price and currency
     * @return ResponseEntity containing the updated ProductResponse
     * @throws com.example.api.exception.ProductNotFoundException if product not found in internal API
     */
    @PutMapping("/{productId}")
    public ResponseEntity<ProductResponse> updateProductPricing(
            @PathVariable String productId,
            @Valid @RequestBody PricingUpdateRequest request) {
        logger.debug("PUT /api/products/{} - Updating pricing to {} {}",
                productId, request.price(), request.currency());
        ProductResponse response = productService.updateProductPricing(
                productId, request.price(), request.currency());
        return ResponseEntity.ok(response);
    }
}
