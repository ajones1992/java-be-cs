/**
 * REST API controllers.
 *
 * <p>This package contains Spring MVC controllers that expose REST endpoints
 * for the Product API.
 *
 * <h2>Controllers</h2>
 * <ul>
 *   <li>{@link com.example.api.controller.ProductController} - Public API endpoints
 *       at {@code /api/products/{productId}} for retrieving and updating products</li>
 *   <li>{@link com.example.api.controller.ProductDetailsController} - Mock internal API
 *       at {@code /internal/products/{productId}} simulating an external service</li>
 * </ul>
 *
 * <h2>API Endpoints</h2>
 * <table border="1">
 *   <tr><th>Method</th><th>Endpoint</th><th>Description</th></tr>
 *   <tr><td>GET</td><td>/api/products/{productId}</td><td>Get aggregated product info</td></tr>
 *   <tr><td>PUT</td><td>/api/products/{productId}</td><td>Update product pricing</td></tr>
 *   <tr><td>GET</td><td>/internal/products/{productId}</td><td>Get product details (mock)</td></tr>
 * </table>
 *
 * @see org.springframework.web.bind.annotation.RestController
 */
package com.example.api.controller;
