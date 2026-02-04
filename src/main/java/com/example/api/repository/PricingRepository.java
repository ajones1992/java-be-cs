package com.example.api.repository;

import com.example.api.model.PricingInfo;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for PricingInfo entities.
 * Provides data access operations for the product_pricing collection.
 */
@Repository
public interface PricingRepository extends MongoRepository<PricingInfo, String> {

    /**
     * Find pricing information by product ID.
     *
     * @param productId the product identifier
     * @return optional containing pricing info if found
     */
    Optional<PricingInfo> findByProductId(String productId);

    /**
     * Check if pricing exists for a product.
     *
     * @param productId the product identifier
     * @return true if pricing exists
     */
    boolean existsByProductId(String productId);

    /**
     * Delete pricing by product ID.
     *
     * @param productId the product identifier
     */
    void deleteByProductId(String productId);
}
