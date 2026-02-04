/**
 * Spring configuration classes.
 *
 * <p>This package contains configuration classes that customize Spring Boot's
 * auto-configuration and define application beans.
 *
 * <h2>Configuration Classes</h2>
 * <ul>
 *   <li>{@link com.example.api.config.WebClientConfig} - Configures the WebClient
 *       with timeouts and connection settings</li>
 *   <li>{@link com.example.api.config.DataInitializer} - Populates MongoDB with
 *       sample pricing data on application startup</li>
 * </ul>
 *
 * <h2>External Configuration</h2>
 * <p>Configuration properties are loaded from {@code application.yml}:
 * <ul>
 *   <li>{@code product.details.api.base-url} - Internal API base URL</li>
 *   <li>{@code product.details.api.timeout} - HTTP client timeout in milliseconds</li>
 *   <li>{@code spring.data.mongodb.*} - MongoDB connection settings</li>
 * </ul>
 *
 * @see org.springframework.context.annotation.Configuration
 */
package com.example.api.config;
