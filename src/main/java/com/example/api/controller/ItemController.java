package com.example.api.controller;

import com.example.api.exception.ResourceNotFoundException;
import com.example.api.model.Item;
import com.example.api.service.ItemService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Item operations.
 * Provides CRUD endpoints for managing items.
 */
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private static final Logger logger = LoggerFactory.getLogger(ItemController.class);

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * Get all items.
     *
     * @return list of all items
     */
    @GetMapping
    public ResponseEntity<List<Item>> getAllItems() {
        logger.debug("GET /api/items - Fetching all items");
        List<Item> items = itemService.getAllItems();
        return ResponseEntity.ok(items);
    }

    /**
     * Get an item by ID.
     *
     * @param id the item ID
     * @return the item if found
     */
    @GetMapping("/{id}")
    public ResponseEntity<Item> getItemById(@PathVariable String id) {
        logger.debug("GET /api/items/{} - Fetching item by ID", id);
        Item item = itemService.getItemById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item", "id", id));
        return ResponseEntity.ok(item);
    }

    /**
     * Create a new item.
     *
     * @param item the item to create
     * @return the created item
     */
    @PostMapping
    public ResponseEntity<Item> createItem(@Valid @RequestBody Item item) {
        logger.debug("POST /api/items - Creating new item: {}", item.getName());
        Item createdItem = itemService.createItem(item);
        return new ResponseEntity<>(createdItem, HttpStatus.CREATED);
    }

    /**
     * Update an existing item.
     *
     * @param id the ID of the item to update
     * @param item the updated item data
     * @return the updated item
     */
    @PutMapping("/{id}")
    public ResponseEntity<Item> updateItem(@PathVariable String id, @Valid @RequestBody Item item) {
        logger.debug("PUT /api/items/{} - Updating item", id);
        Item updatedItem = itemService.updateItem(id, item);
        return ResponseEntity.ok(updatedItem);
    }

    /**
     * Delete an item.
     *
     * @param id the ID of the item to delete
     * @return no content response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable String id) {
        logger.debug("DELETE /api/items/{} - Deleting item", id);
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Search items by name.
     *
     * @param name the name to search for
     * @return list of items matching the name
     */
    @GetMapping("/search")
    public ResponseEntity<List<Item>> searchByName(@RequestParam String name) {
        logger.debug("GET /api/items/search?name={} - Searching items", name);
        List<Item> items = itemService.searchByName(name);
        return ResponseEntity.ok(items);
    }
}
