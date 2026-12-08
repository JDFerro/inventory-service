package com.company.inventory.product;

import java.math.BigDecimal;

/** Input of the "create product" use case, independent of the web layer. */
public record CreateProductCommand(String sku, String name, String description, BigDecimal unitPrice) {
}
