package com.example.catalog.controller;

import com.example.catalog.domain.Item;
import com.example.catalog.service.CatalogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Catalog", description = "Item catalog management")
public class ItemController {

    private final CatalogService catalogService;

    @GetMapping
    @Operation(summary = "List all active items", description = "Returns all active items, optionally filtered by category")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Successful response",
            content = @Content(schema = @Schema(implementation = Item.class)))
    })
    public ResponseEntity<List<Item>> listItems(
            @Parameter(description = "Filter by category") @RequestParam(required = false) String category) {
        log.info("GET /api/items category={}", category);
        List<Item> items = (category != null && !category.isBlank())
                ? catalogService.findByCategory(category)
                : catalogService.findAll();
        return ResponseEntity.ok(items);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get item by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Item found"),
        @ApiResponse(responseCode = "404", description = "Item not found")
    })
    public ResponseEntity<Item> getItem(
            @Parameter(description = "Item UUID") @PathVariable UUID id) {
        log.info("GET /api/items/{}", id);
        return catalogService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Create item")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Item created"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<Item> createItem(@Valid @RequestBody Item item) {
        log.info("POST /api/items {}", item.getName());
        Item created = catalogService.create(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update item")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Item updated"),
        @ApiResponse(responseCode = "404", description = "Item not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<Item> updateItem(
            @PathVariable UUID id,
            @Valid @RequestBody Item item) {
        log.info("PUT /api/items/{}", id);
        Item updated = catalogService.update(id, item);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete item (soft delete)")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Item deleted"),
        @ApiResponse(responseCode = "404", description = "Item not found")
    })
    public ResponseEntity<Void> deleteItem(@PathVariable UUID id) {
        log.info("DELETE /api/items/{}", id);
        catalogService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/categories")
    @Operation(summary = "Get all categories")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of categories")
    })
    public ResponseEntity<List<String>> getCategories() {
        log.info("GET /api/items/categories");
        return ResponseEntity.ok(catalogService.getCategories());
    }
}