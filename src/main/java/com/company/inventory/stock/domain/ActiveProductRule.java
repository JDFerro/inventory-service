package com.company.inventory.stock.domain;

/** Inactive products cannot receive stock movements. */
public final class ActiveProductRule implements StockRule {

    @Override
    public void check(StockContext context) {
        if (!context.productActive()) {
            throw new InactiveProductException(context.productId());
        }
    }
}
