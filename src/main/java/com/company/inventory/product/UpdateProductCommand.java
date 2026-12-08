package com.company.inventory.product;

import java.math.BigDecimal;

/** Partial update: a {@code null} component means "leave unchanged". */
public record UpdateProductCommand(String name, String description, BigDecimal unitPrice, Boolean active) {
}
