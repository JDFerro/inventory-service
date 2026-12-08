package com.company.inventory.stock.domain;

import com.company.inventory.common.exception.BusinessRuleViolationException;

public class InactiveProductException extends BusinessRuleViolationException {

    public InactiveProductException(Long productId) {
        super("PRODUCT_INACTIVE",
                "Product %d is inactive and cannot receive stock movements".formatted(productId));
    }
}
