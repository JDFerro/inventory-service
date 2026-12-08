package com.company.inventory.product.web;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal unitPrice,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
