/**
 * HTTP clients for communicating with external services.
 *
 * <p>This package contains client classes that handle HTTP communication
 * with external APIs. Currently includes:
 *
 * <ul>
 *   <li>{@link com.example.api.client.ProductDetailsClient} - Client for the internal
 *       Product Details API using Spring WebFlux WebClient</li>
 * </ul>
 *
 * <h2>Design Principles</h2>
 * <ul>
 *   <li>Non-blocking HTTP calls using WebClient</li>
 *   <li>Proper error handling with custom exceptions</li>
 *   <li>Configurable timeouts and base URLs</li>
 *   <li>Testable design with injectable dependencies</li>
 * </ul>
 *
 * @see com.example.api.config.WebClientConfig
 */
package com.example.api.client;
