package com.company.inventory.stock.web;

public record StockLevelResponse(Long productId, String sku, long quantityOnHand) {
}
