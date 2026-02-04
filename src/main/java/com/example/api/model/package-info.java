/**
 * Domain models and MongoDB entities.
 *
 * <p>This package contains domain model classes that represent the core
 * business entities of the application.
 *
 * <h2>Entities</h2>
 * <ul>
 *   <li>{@link com.example.api.model.PricingInfo} - MongoDB document entity
 *       representing product pricing information stored in the
 *       {@code product_pricing} collection</li>
 * </ul>
 *
 * <h2>MongoDB Mapping</h2>
 * <p>Entities use Spring Data MongoDB annotations:
 * <ul>
 *   <li>{@code @Document} - Maps class to MongoDB collection</li>
 *   <li>{@code @Id} - Marks the document identifier field</li>
 *   <li>{@code @Indexed} - Creates database indexes for query optimization</li>
 *   <li>{@code @LastModifiedDate} - Automatic timestamp updates</li>
 * </ul>
 *
 * @see org.springframework.data.mongodb.core.mapping.Document
 */
package com.example.api.model;
