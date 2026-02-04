/**
 * Data access layer using Spring Data MongoDB.
 *
 * <p>This package contains repository interfaces that provide data access
 * operations for MongoDB collections.
 *
 * <h2>Repositories</h2>
 * <ul>
 *   <li>{@link com.example.api.repository.PricingRepository} - Repository for
 *       {@link com.example.api.model.PricingInfo} entities, providing CRUD
 *       operations and custom query methods</li>
 * </ul>
 *
 * <h2>Spring Data MongoDB</h2>
 * <p>Repositories extend {@code MongoRepository} which provides:
 * <ul>
 *   <li>Standard CRUD operations (save, findById, findAll, delete)</li>
 *   <li>Query derivation from method names</li>
 *   <li>Pagination and sorting support</li>
 * </ul>
 *
 * @see org.springframework.data.mongodb.repository.MongoRepository
 */
package com.example.api.repository;
