package com.example.catalog;

import com.example.catalog.domain.Item;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ItemControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @Order(1)
    @DisplayName("GET /api/items - should return all items")
    void shouldReturnAllItems() throws Exception {
        mockMvc.perform(get("/api/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)))
                .andExpect(jsonPath("$[*].active", everyItem(is(true))));
    }

    @Test
    @Order(2)
    @DisplayName("GET /api/items?category=BOOKS - should filter by category")
    void shouldFilterByCategory() throws Exception {
        mockMvc.perform(get("/api/items").param("category", "BOOKS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].category", everyItem(is("BOOKS"))));
    }

    @Test
    @Order(3)
    @DisplayName("GET /api/items/{id} - should return item by ID")
    void shouldReturnItemById() throws Exception {
        UUID id = UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11");
        mockMvc.perform(get("/api/items/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id.toString())))
                .andExpect(jsonPath("$.name", is("Java Programming Book")))
                .andExpect(jsonPath("$.price", is(49.99)));
    }

    @Test
    @Order(4)
    @DisplayName("GET /api/items/{id} - should return 404 for non-existent item")
    void shouldReturn404ForNonExistentItem() throws Exception {
        UUID randomId = UUID.randomUUID();
        mockMvc.perform(get("/api/items/{id}", randomId))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(5)
    @DisplayName("POST /api/items - should create item")
    void shouldCreateItem() throws Exception {
        String requestBody = """
                {
                    "name": "Test Item",
                    "description": "Test Description",
                    "category": "TEST",
                    "price": 29.99,
                    "sku": "TEST-001",
                    "stockQuantity": 10,
                    "active": true
                }
                """;

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Test Item")))
                .andExpect(jsonPath("$.sku", is("TEST-001")))
                .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    @Order(6)
    @DisplayName("PUT /api/items/{id} - should update item")
    void shouldUpdateItem() throws Exception {
        UUID id = UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11");
        String requestBody = """
                {
                    "name": "Updated Java Book",
                    "description": "Updated Description",
                    "category": "BOOKS",
                    "price": 59.99,
                    "sku": "BOOK-JAVA-001",
                    "stockQuantity": 200,
                    "active": true
                }
                """;

        mockMvc.perform(put("/api/items/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Java Book")))
                .andExpect(jsonPath("$.price", is(59.99)));
    }

    @Test
    @Order(7)
    @DisplayName("DELETE /api/items/{id} - should delete item")
    void shouldDeleteItem() throws Exception {
        UUID id = UUID.fromString("b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a12");
        mockMvc.perform(delete("/api/items/{id}", id))
                .andExpect(status().isNoContent());

        // Verify item is no longer returned
        mockMvc.perform(get("/api/items/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(8)
    @DisplayName("GET /api/items/categories - should return all categories")
    void shouldReturnCategories() throws Exception {
        mockMvc.perform(get("/api/items/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$", containsInAnyOrder("BOOKS", "ELECTRONICS", "HOME")));
    }
}