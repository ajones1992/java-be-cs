package com.example.api.service;

import com.example.api.client.ProductDetailsClient;
import com.example.api.dto.ProductDetailsResponse;
import com.example.api.dto.ProductResponse;
import com.example.api.exception.ProductNotFoundException;
import com.example.api.model.PricingInfo;
import com.example.api.repository.PricingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Service layer for product operations.
 *
 * <p>This service orchestrates calls to the internal Product Details API
 * and the MongoDB pricing data store to provide aggregated product information.
 *
 * <h2>Data Sources</h2>
 * <ul>
 *   <li><b>Product Details API</b> - Provides name, description, category via HTTP</li>
 *   <li><b>MongoDB</b> - Provides price and currency from product_pricing collection</li>
 * </ul>
 *
 * @see ProductDetailsClient
 * @see PricingRepository
 * @see ProductResponse
 */
@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    private final ProductDetailsClient productDetailsClient;
    private final PricingRepository pricingRepository;

    /**
     * Creates a new ProductService with the specified dependencies.
     *
     * @param productDetailsClient client for fetching product details from internal API
     * @param pricingRepository    repository for pricing data access
     */
    public ProductService(ProductDetailsClient productDetailsClient, PricingRepository pricingRepository) {
        this.productDetailsClient = productDetailsClient;
        this.pricingRepository = pricingRepository;
    }

    /**
     * Retrieves product information by aggregating data from multiple sources.
     *
     * <p>This method:
     * <ol>
     *   <li>Fetches product details (name, description, category) from the internal API</li>
     *   <li>Fetches pricing (price, currency) from MongoDB</li>
     *   <li>Combines the data into a single response</li>
     * </ol>
     *
     * @param productId the product identifier (e.g., "PROD-001")
     * @return combined product response with name and price
     * @throws ProductNotFoundException if product details or pricing is not found
     */
    public ProductResponse getProductById(String productId) {
        logger.debug("Getting product by ID: {}", productId);

        // Fetch product details from internal API
        ProductDetailsResponse details = productDetailsClient.getProductDetails(productId);
        logger.debug("Fetched product details: {}", details.name());

        // Fetch pricing from MongoDB
        PricingInfo pricing = pricingRepository.findByProductId(productId)
                .orElseThrow(() -> {
                    logger.warn("Pricing not found for product: {}", productId);
                    return new ProductNotFoundException(
                            "Pricing not found for product: " + productId, productId);
                });
        logger.debug("Fetched pricing: {} {}", pricing.getPrice(), pricing.getCurrency());

        // Combine and return response
        ProductResponse response = ProductResponse.builder()
                .productId(productId)
                .name(details.name())
                .price(pricing.getPrice())
                .currency(pricing.getCurrency())
                .build();

        logger.info("Successfully retrieved product: {} with price: {} {}",
                response.getName(), response.getPrice(), response.getCurrency());

        return response;
    }

    /**
     * Updates the pricing for a product.
     *
     * <p>This method:
     * <ol>
     *   <li>Verifies the product exists in the internal API</li>
     *   <li>Finds or creates a pricing record in MongoDB</li>
     *   <li>Updates the price and currency</li>
     *   <li>Returns the updated product response</li>
     * </ol>
     *
     * @param productId the product identifier (e.g., "PROD-001")
     * @param price     the new price (must be positive)
     * @param currency  the currency code (e.g., "USD", "EUR")
     * @return updated product response with new pricing
     * @throws ProductNotFoundException if product is not found in internal API
     */
    public ProductResponse updateProductPricing(String productId, BigDecimal price, String currency) {
        logger.debug("Updating pricing for product: {} to {} {}", productId, price, currency);

        // Verify product exists in internal API
        ProductDetailsResponse details = productDetailsClient.getProductDetails(productId);
        logger.debug("Verified product exists: {}", details.name());

        // Find or create pricing record
        PricingInfo pricing = pricingRepository.findByProductId(productId)
                .orElse(new PricingInfo(productId, price, currency));

        // Update pricing
        pricing.setPrice(price);
        pricing.setCurrency(currency);
        pricing.setLastUpdated(Instant.now());

        // Save to MongoDB
        PricingInfo savedPricing = pricingRepository.save(pricing);
        logger.info("Updated pricing for product: {} to {} {}",
                productId, savedPricing.getPrice(), savedPricing.getCurrency());

        // Return combined response
        return ProductResponse.builder()
                .productId(productId)
                .name(details.name())
                .price(savedPricing.getPrice())
                .currency(savedPricing.getCurrency())
                .build();
    }
}
