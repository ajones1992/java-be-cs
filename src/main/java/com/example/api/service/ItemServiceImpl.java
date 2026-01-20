package com.example.api.service;

import com.example.api.exception.ResourceNotFoundException;
import com.example.api.model.Item;
import com.example.api.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Implementation of the ItemService interface.
 * Contains business logic for Item operations.
 */
@Service
public class ItemServiceImpl implements ItemService {

    private static final Logger logger = LoggerFactory.getLogger(ItemServiceImpl.class);

    private final ItemRepository itemRepository;

    public ItemServiceImpl(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Override
    public List<Item> getAllItems() {
        logger.debug("Fetching all items");
        return itemRepository.findAll();
    }

    @Override
    public Optional<Item> getItemById(String id) {
        logger.debug("Fetching item with id: {}", id);
        return itemRepository.findById(id);
    }

    @Override
    public Item createItem(Item item) {
        logger.debug("Creating new item: {}", item.getName());
        LocalDateTime now = LocalDateTime.now();
        item.setCreatedAt(now);
        item.setUpdatedAt(now);
        Item savedItem = itemRepository.save(item);
        logger.info("Created item with id: {}", savedItem.getId());
        return savedItem;
    }

    @Override
    public Item updateItem(String id, Item item) {
        logger.debug("Updating item with id: {}", id);
        
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item", "id", id));

        existingItem.setName(item.getName());
        existingItem.setDescription(item.getDescription());
        existingItem.setPrice(item.getPrice());
        existingItem.setUpdatedAt(LocalDateTime.now());

        Item updatedItem = itemRepository.save(existingItem);
        logger.info("Updated item with id: {}", updatedItem.getId());
        return updatedItem;
    }

    @Override
    public void deleteItem(String id) {
        logger.debug("Deleting item with id: {}", id);
        
        if (!itemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Item", "id", id);
        }
        
        itemRepository.deleteById(id);
        logger.info("Deleted item with id: {}", id);
    }

    @Override
    public List<Item> searchByName(String name) {
        logger.debug("Searching items by name: {}", name);
        return itemRepository.findByNameContainingIgnoreCase(name);
    }
}
