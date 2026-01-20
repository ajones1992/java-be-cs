package com.example.api.repository;

import com.example.api.model.Item;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Repository interface for Item entities.
 * Extends MongoRepository to provide CRUD operations and custom query methods.
 */
@Repository
public interface ItemRepository extends MongoRepository<Item, String> {

    /**
     * Find items by name (case-insensitive, contains).
     *
     * @param name the name to search for
     * @return list of items matching the name
     */
    List<Item> findByNameContainingIgnoreCase(String name);

    /**
     * Find items with price less than the specified amount.
     *
     * @param price the maximum price
     * @return list of items with price less than the specified amount
     */
    List<Item> findByPriceLessThan(BigDecimal price);

    /**
     * Find items with price between the specified range.
     *
     * @param minPrice the minimum price
     * @param maxPrice the maximum price
     * @return list of items within the price range
     */
    List<Item> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
}
