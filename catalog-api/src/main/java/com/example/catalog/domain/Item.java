package com.example.catalog.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    private UUID id;
    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private String sku;
    private Integer stockQuantity;
    private Boolean active;

    public static Item sample(UUID id, String name, String category, BigDecimal price) {
        return Item.builder()
                .id(id)
                .name(name)
                .description("Sample description for " + name)
                .category(category)
                .price(price)
                .sku(category.substring(0, 3).toUpperCase() + "-" + id.toString().substring(0, 8).toUpperCase())
                .stockQuantity(100)
                .active(true)
                .build();
    }
}