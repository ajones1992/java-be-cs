package com.example.api.controller;

import com.example.api.model.Item;
import com.example.api.repository.ItemRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for ItemController.
 * Tests the REST API endpoints with embedded MongoDB.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ItemControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ItemRepository itemRepository;

    @BeforeEach
    void setUp() {
        itemRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /api/items - Should return empty list when no items exist")
    void getAllItems_WhenNoItems_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/items"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/items - Should return all items")
    void getAllItems_WhenItemsExist_ReturnsAllItems() throws Exception {
        // Given
        Item item1 = new Item("Item 1", "Description 1", new BigDecimal("10.99"));
        Item item2 = new Item("Item 2", "Description 2", new BigDecimal("20.99"));
        itemRepository.save(item1);
        itemRepository.save(item2);

        // When & Then
        mockMvc.perform(get("/api/items"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("Item 1")))
                .andExpect(jsonPath("$[1].name", is("Item 2")));
    }

    @Test
    @DisplayName("GET /api/items/{id} - Should return item when exists")
    void getItemById_WhenItemExists_ReturnsItem() throws Exception {
        // Given
        Item item = new Item("Test Item", "Test Description", new BigDecimal("15.99"));
        Item savedItem = itemRepository.save(item);

        // When & Then
        mockMvc.perform(get("/api/items/{id}", savedItem.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(savedItem.getId())))
                .andExpect(jsonPath("$.name", is("Test Item")))
                .andExpect(jsonPath("$.description", is("Test Description")))
                .andExpect(jsonPath("$.price", is(15.99)));
    }

    @Test
    @DisplayName("GET /api/items/{id} - Should return 404 when item not found")
    void getItemById_WhenItemNotFound_Returns404() throws Exception {
        mockMvc.perform(get("/api/items/{id}", "nonexistent-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message", containsString("Item not found")));
    }

    @Test
    @DisplayName("POST /api/items - Should create new item")
    void createItem_WithValidData_ReturnsCreatedItem() throws Exception {
        // Given
        Item item = new Item("New Item", "New Description", new BigDecimal("25.99"));

        // When & Then
        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.name", is("New Item")))
                .andExpect(jsonPath("$.description", is("New Description")))
                .andExpect(jsonPath("$.price", is(25.99)))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.updatedAt", notNullValue()));
    }

    @Test
    @DisplayName("POST /api/items - Should return 400 when name is blank")
    void createItem_WithBlankName_Returns400() throws Exception {
        // Given
        Item item = new Item("", "Description", new BigDecimal("10.99"));

        // When & Then
        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors", hasSize(greaterThan(0))));
    }

    @Test
    @DisplayName("POST /api/items - Should return 400 when price is null")
    void createItem_WithNullPrice_Returns400() throws Exception {
        // Given
        Item item = new Item("Item Name", "Description", null);

        // When & Then
        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("PUT /api/items/{id} - Should update existing item")
    void updateItem_WithValidData_ReturnsUpdatedItem() throws Exception {
        // Given
        Item item = new Item("Original Name", "Original Description", new BigDecimal("10.99"));
        Item savedItem = itemRepository.save(item);

        Item updatedItem = new Item("Updated Name", "Updated Description", new BigDecimal("19.99"));

        // When & Then
        mockMvc.perform(put("/api/items/{id}", savedItem.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedItem)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(savedItem.getId())))
                .andExpect(jsonPath("$.name", is("Updated Name")))
                .andExpect(jsonPath("$.description", is("Updated Description")))
                .andExpect(jsonPath("$.price", is(19.99)));
    }

    @Test
    @DisplayName("PUT /api/items/{id} - Should return 404 when item not found")
    void updateItem_WhenItemNotFound_Returns404() throws Exception {
        // Given
        Item item = new Item("Updated Name", "Updated Description", new BigDecimal("19.99"));

        // When & Then
        mockMvc.perform(put("/api/items/{id}", "nonexistent-id")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(item)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/items/{id} - Should delete existing item")
    void deleteItem_WhenItemExists_Returns204() throws Exception {
        // Given
        Item item = new Item("Item to Delete", "Description", new BigDecimal("10.99"));
        Item savedItem = itemRepository.save(item);

        // When & Then
        mockMvc.perform(delete("/api/items/{id}", savedItem.getId()))
                .andExpect(status().isNoContent());

        // Verify item is deleted
        mockMvc.perform(get("/api/items/{id}", savedItem.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/items/{id} - Should return 404 when item not found")
    void deleteItem_WhenItemNotFound_Returns404() throws Exception {
        mockMvc.perform(delete("/api/items/{id}", "nonexistent-id"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/items/search - Should find items by name")
    void searchByName_WhenItemsMatch_ReturnsMatchingItems() throws Exception {
        // Given
        Item item1 = new Item("Apple iPhone", "Smartphone", new BigDecimal("999.99"));
        Item item2 = new Item("Apple MacBook", "Laptop", new BigDecimal("1999.99"));
        Item item3 = new Item("Samsung Galaxy", "Smartphone", new BigDecimal("899.99"));
        itemRepository.save(item1);
        itemRepository.save(item2);
        itemRepository.save(item3);

        // When & Then
        mockMvc.perform(get("/api/items/search")
                        .param("name", "Apple"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name", everyItem(containsString("Apple"))));
    }

    @Test
    @DisplayName("GET /api/items/search - Should return empty list when no matches")
    void searchByName_WhenNoMatches_ReturnsEmptyList() throws Exception {
        // Given
        Item item = new Item("Test Item", "Description", new BigDecimal("10.99"));
        itemRepository.save(item);

        // When & Then
        mockMvc.perform(get("/api/items/search")
                        .param("name", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
