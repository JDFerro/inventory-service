package com.company.inventory.stock;

/** Stock on hand for a product at a point in time. */
public record StockLevel(Long productId, String sku, long quantityOnHand) {
}
