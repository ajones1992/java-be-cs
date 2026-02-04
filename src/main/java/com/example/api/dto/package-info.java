/**
 * Data Transfer Objects (DTOs) for API communication.
 *
 * <p>This package contains DTOs used for request/response serialization
 * in the REST API. DTOs separate the API contract from internal domain models.
 *
 * <h2>Response DTOs</h2>
 * <ul>
 *   <li>{@link com.example.api.dto.ProductResponse} - Aggregated product response
 *       combining data from internal API and pricing store</li>
 *   <li>{@link com.example.api.dto.ProductDetailsResponse} - Response from the
 *       internal Product Details API (Java record)</li>
 * </ul>
 *
 * <h2>Request DTOs</h2>
 * <ul>
 *   <li>{@link com.example.api.dto.PricingUpdateRequest} - Request body for
 *       updating product pricing (Java record with validation)</li>
 * </ul>
 *
 * <h2>Design Notes</h2>
 * <p>Simple DTOs are implemented as Java records for immutability and reduced
 * boilerplate. Complex DTOs that require builder patterns remain as classes.
 *
 * @see java.lang.Record
 */
package com.example.api.dto;
