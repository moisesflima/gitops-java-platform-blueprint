package com.example.catalog;

import com.example.catalog.domain.Item;
import com.example.catalog.service.CatalogService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class CatalogServiceTest {

    @Autowired
    CatalogService catalogService;

    @Test
    @Order(1)
    @DisplayName("Should initialize with sample data")
    void shouldInitializeWithSampleData() {
        List<Item> items = catalogService.findAll();
        assertThat(items).hasSize(5);
        assertThat(items).allMatch(Item::getActive);
    }

    @Test
    @Order(2)
    @DisplayName("Should find all items")
    void shouldFindAllItems() {
        List<Item> items = catalogService.findAll();
        assertThat(items).hasSize(5);
        assertThat(items).extracting(Item::getName)
                .containsExactlyInAnyOrder(
                        "Java Programming Book",
                        "Spring Boot in Action",
                        "Wireless Headphones",
                        "Mechanical Keyboard",
                        "Coffee Maker"
                );
    }

    @Test
    @Order(3)
    @DisplayName("Should filter items by category")
    void shouldFilterItemsByCategory() {
        List<Item> books = catalogService.findByCategory("BOOKS");
        assertThat(books).hasSize(2);
        assertThat(books).allMatch(item -> "BOOKS".equals(item.getCategory()));

        List<Item> electronics = catalogService.findByCategory("ELECTRONICS");
        assertThat(electronics).hasSize(2);
    }

    @Test
    @Order(4)
    @DisplayName("Should find item by ID")
    void shouldFindItemById() {
        UUID id = UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11");
        Optional<Item> item = catalogService.findById(id);
        assertThat(item).isPresent();
        assertThat(item.get().getName()).isEqualTo("Java Programming Book");
        assertThat(item.get().getPrice()).isEqualByComparingTo("49.99");
    }

    @Test
    @Order(5)
    @DisplayName("Should return empty for non-existent item")
    void shouldReturnEmptyForNonExistentItem() {
        UUID randomId = UUID.randomUUID();
        Optional<Item> item = catalogService.findById(randomId);
        assertThat(item).isEmpty();
    }

    @Test
    @Order(6)
    @DisplayName("Should create new item")
    void shouldCreateNewItem() {
        Item newItem = Item.builder()
                .name("Test Item")
                .description("Test description")
                .category("TEST")
                .price(new BigDecimal("29.99"))
                .sku("TEST-001")
                .stockQuantity(50)
                .active(true)
                .build();

        Item created = catalogService.create(newItem);
        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Test Item");
        assertThat(created.getActive()).isTrue();

        // Verify it's in the catalog
        Optional<Item> found = catalogService.findById(created.getId());
        assertThat(found).isPresent();
    }

    @Test
    @Order(7)
    @DisplayName("Should update existing item")
    void shouldUpdateExistingItem() {
        UUID id = UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11");
        Item updates = Item.builder()
                .name("Updated Java Book")
                .price(new BigDecimal("59.99"))
                .stockQuantity(200)
                .build();

        Item updated = catalogService.update(id, updates);
        assertThat(updated.getName()).isEqualTo("Updated Java Book");
        assertThat(updated.getPrice()).isEqualByComparingTo("59.99");
        assertThat(updated.getStockQuantity()).isEqualTo(200);
        // Unchanged fields
        assertThat(updated.getCategory()).isEqualTo("BOOKS");
    }

    @Test
    @Order(8)
    @DisplayName("Should throw exception when updating non-existent item")
    void shouldThrowWhenUpdatingNonExistentItem() {
        UUID randomId = UUID.randomUUID();
        Item updates = Item.builder().name("Test").build();
        assertThatThrownBy(() -> catalogService.update(randomId, updates))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @Order(9)
    @DisplayName("Should soft delete item")
    void shouldSoftDeleteItem() {
        UUID id = UUID.fromString("b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a12");
        catalogService.delete(id);

        Optional<Item> deleted = catalogService.findById(id);
        assertThat(deleted).isEmpty(); // Not found because inactive

        // But still exists in store
        // Verify count decreased
        assertThat(catalogService.count()).isEqualTo(4);
    }

    @Test
    @Order(10)
    @DisplayName("Should get all categories")
    void shouldGetAllCategories() {
        List<String> categories = catalogService.getCategories();
        assertThat(categories).containsExactly("BOOKS", "ELECTRONICS", "HOME");
    }
}