package com.example.api.client;

import com.example.api.dto.ProductDetailsResponse;
import com.example.api.exception.ProductNotFoundException;
import com.example.api.exception.ProductServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * HTTP client for communicating with the internal Product Details API.
 * Uses WebClient for non-blocking HTTP calls.
 */
@Component
public class ProductDetailsClient {

    private static final Logger logger = LoggerFactory.getLogger(ProductDetailsClient.class);

    private final WebClient.Builder webClientBuilder;
    private String baseUrl;
    private WebClient webClient;

    public ProductDetailsClient(
            WebClient.Builder webClientBuilder,
            @Value("${product.details.api.base-url:http://localhost:8080}") String baseUrl) {
        this.webClientBuilder = webClientBuilder;
        this.baseUrl = baseUrl;
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    /**
     * Sets the base URL for the internal API.
     * This is primarily used for testing with random ports.
     *
     * @param baseUrl the new base URL
     */
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        logger.debug("Updated base URL to: {}", baseUrl);
    }

    /**
     * Fetches product details from the internal API.
     *
     * @param productId the product identifier
     * @return product details including name, description, and category
     * @throws ProductNotFoundException if the product is not found
     * @throws ProductServiceException if there's an error communicating with the service
     */
    public ProductDetailsResponse getProductDetails(String productId) {
        logger.debug("Fetching product details for productId: {} from {}", productId, baseUrl);
        
        try {
            ProductDetailsResponse response = webClient.get()
                    .uri("/internal/products/{productId}", productId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, clientResponse -> {
                        if (clientResponse.statusCode().value() == 404) {
                            return Mono.error(new ProductNotFoundException(
                                    "Product not found: " + productId, productId));
                        }
                        return Mono.error(new ProductServiceException(
                                "Client error fetching product details: " + clientResponse.statusCode()));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, clientResponse ->
                            Mono.error(new ProductServiceException(
                                    "Server error fetching product details: " + clientResponse.statusCode())))
                    .bodyToMono(ProductDetailsResponse.class)
                    .block();
            
            logger.debug("Successfully fetched product details for: {}", productId);
            return response;
            
        } catch (ProductNotFoundException | ProductServiceException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Error fetching product details for productId: {}", productId, e);
            throw new ProductServiceException("Error fetching product details: " + e.getMessage(), e);
        }
    }
}
