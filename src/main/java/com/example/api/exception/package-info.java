/**
 * Exception handling for the Product API.
 *
 * <p>This package contains custom exceptions and the global exception handler
 * that provides consistent error responses across all API endpoints.
 *
 * <h2>Custom Exceptions</h2>
 * <ul>
 *   <li>{@link com.example.api.exception.ProductNotFoundException} - Thrown when
 *       a product or its pricing cannot be found (HTTP 404)</li>
 *   <li>{@link com.example.api.exception.ProductServiceException} - Thrown when
 *       there's an error communicating with external services (HTTP 503)</li>
 * </ul>
 *
 * <h2>Exception Handler</h2>
 * <ul>
 *   <li>{@link com.example.api.exception.GlobalExceptionHandler} - Central handler
 *       using {@code @RestControllerAdvice} for consistent error responses</li>
 * </ul>
 *
 * <h2>Error Response</h2>
 * <ul>
 *   <li>{@link com.example.api.exception.ErrorResponse} - Standard error response
 *       structure with timestamp, status, message, and field errors</li>
 * </ul>
 *
 * @see org.springframework.web.bind.annotation.RestControllerAdvice
 */
package com.example.api.exception;
