package com.company.inventory.stock.domain;

/** Stock on hand can never become negative. */
public final class SufficientStockRule implements StockRule {

    @Override
    public void check(StockContext context) {
        if (context.resultingBalance() < 0) {
            throw new InsufficientStockException(context.productId(), context.currentBalance(), -context.delta());
        }
    }
}
