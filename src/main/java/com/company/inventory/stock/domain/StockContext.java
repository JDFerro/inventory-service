package com.company.inventory.stock.domain;

/**
 * Immutable snapshot of everything a {@link StockRule} needs to decide whether a movement
 * is allowed. It is a plain value (no JPA, no Spring), which keeps rules trivially testable.
 *
 * @param productId       product the movement applies to
 * @param productActive   whether the product is currently active
 * @param currentBalance  stock on hand before the movement
 * @param delta           signed change the movement would apply
 */
public record StockContext(Long productId, boolean productActive, long currentBalance, int delta) {

    public long resultingBalance() {
        return currentBalance + delta;
    }
}
