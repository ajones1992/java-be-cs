package com.example.api.service;

import com.example.api.model.Item;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Item business logic.
 */
public interface ItemService {

    /**
     * Get all items.
     *
     * @return list of all items
     */
    List<Item> getAllItems();

    /**
     * Get an item by its ID.
     *
     * @param id the item ID
     * @return optional containing the item if found
     */
    Optional<Item> getItemById(String id);

    /**
     * Create a new item.
     *
     * @param item the item to create
     * @return the created item with generated ID
     */
    Item createItem(Item item);

    /**
     * Update an existing item.
     *
     * @param id the ID of the item to update
     * @param item the updated item data
     * @return the updated item
     */
    Item updateItem(String id, Item item);

    /**
     * Delete an item by its ID.
     *
     * @param id the ID of the item to delete
     */
    void deleteItem(String id);

    /**
     * Search items by name.
     *
     * @param name the name to search for
     * @return list of items matching the name
     */
    List<Item> searchByName(String name);
}
