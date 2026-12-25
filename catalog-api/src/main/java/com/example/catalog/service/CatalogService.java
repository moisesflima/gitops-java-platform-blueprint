package com.example.catalog.service;

import com.example.catalog.domain.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CatalogService {

    // In-memory store for demo (no database in MVP)
    private final Map<UUID, Item> items = new ConcurrentHashMap<>();

    public CatalogService() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        List<Item> samples = List.of(
                Item.sample(UUID.fromString("a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11"), "Java Programming Book", "BOOKS", new BigDecimal("49.99")),
                Item.sample(UUID.fromString("b1eebc99-9c0b-4ef8-bb6d-6bb9bd380a12"), "Spring Boot in Action", "BOOKS", new BigDecimal("54.99")),
                Item.sample(UUID.fromString("c2eebc99-9c0b-4ef8-bb6d-6bb9bd380a13"), "Wireless Headphones", "ELECTRONICS", new BigDecimal("199.99")),
                Item.sample(UUID.fromString("d3eebc99-9c0b-4ef8-bb6d-6bb9bd380a14"), "Mechanical Keyboard", "ELECTRONICS", new BigDecimal("129.99")),
                Item.sample(UUID.fromString("e4eebc99-9c0b-4ef8-bb6d-6bb9bd380a15"), "Coffee Maker", "HOME", new BigDecimal("79.99"))
        );

        samples.forEach(item -> items.put(item.getId(), item));
        log.info("Initialized catalog with {} sample items", samples.size());
    }

    public List<Item> findAll() {
        return items.values().stream()
                .filter(Item::getActive)
                .sorted(Comparator.comparing(Item::getName))
                .collect(Collectors.toList());
    }

    public List<Item> findByCategory(String category) {
        if (category == null || category.isBlank()) {
            return findAll();
        }
        return items.values().stream()
                .filter(item -> item.getActive() && category.equalsIgnoreCase(item.getCategory()))
                .sorted(Comparator.comparing(Item::getName))
                .collect(Collectors.toList());
    }

    public Optional<Item> findById(UUID id) {
        return Optional.ofNullable(items.get(id))
                .filter(Item::getActive);
    }

    public Optional<Item> findBySku(String sku) {
        return items.values().stream()
                .filter(item -> item.getActive() && sku.equals(item.getSku()))
                .findFirst();
    }

    public Item create(Item item) {
        Item newItem = item.toBuilder()
                .id(UUID.randomUUID())
                .active(true)
                .build();
        items.put(newItem.getId(), newItem);
        log.info("Created item: {}", newItem.getName());
        return newItem;
    }

    public Item update(UUID id, Item updates) {
        Item existing = items.get(id);
        if (existing == null || !existing.getActive()) {
            throw new NoSuchElementException("Item not found: " + id);
        }
        Item updated = existing.toBuilder()
                .name(updates.getName())
                .description(updates.getDescription())
                .category(updates.getCategory())
                .price(updates.getPrice())
                .stockQuantity(updates.getStockQuantity())
                .active(updates.getActive())
                .build();
        items.put(id, updated);
        log.info("Updated item: {}", id);
        return updated;
    }

    public void delete(UUID id) {
        Item existing = items.get(id);
        if (existing == null) {
            throw new NoSuchElementException("Item not found: " + id);
        }
        existing.setActive(false);
        items.put(id, existing);
        log.info("Deactivated item: {}", id);
    }

    public long count() {
        return items.values().stream().filter(Item::getActive).count();
    }

    public List<String> getCategories() {
        return items.values().stream()
                .filter(Item::getActive)
                .map(Item::getCategory)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}