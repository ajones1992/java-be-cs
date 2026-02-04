/**
 * Business logic and service layer.
 *
 * <p>This package contains service classes that encapsulate the business logic
 * of the application, orchestrating data access and external service calls.
 *
 * <h2>Services</h2>
 * <ul>
 *   <li>{@link com.example.api.service.ProductService} - Main service that
 *       orchestrates data aggregation from the internal Product Details API
 *       and the MongoDB pricing store</li>
 * </ul>
 *
 * <h2>Design Principles</h2>
 * <ul>
 *   <li><b>Single Responsibility</b> - Each service handles one domain area</li>
 *   <li><b>Dependency Injection</b> - Services receive dependencies via constructor</li>
 *   <li><b>Transaction Management</b> - Services manage data consistency</li>
 *   <li><b>Logging</b> - Comprehensive logging for debugging and monitoring</li>
 * </ul>
 *
 * @see org.springframework.stereotype.Service
 */
package com.example.api.service;
