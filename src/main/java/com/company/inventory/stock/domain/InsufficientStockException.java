package com.company.inventory.stock.domain;

import com.company.inventory.common.exception.BusinessRuleViolationException;

public class InsufficientStockException extends BusinessRuleViolationException {

    public InsufficientStockException(Long productId, long available, int requested) {
        super("INSUFFICIENT_STOCK",
                "Insufficient stock for product %d: available %d, requested %d".formatted(productId, available, requested));
    }
}
