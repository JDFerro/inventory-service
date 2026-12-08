package com.company.inventory.stock.domain;

/** Removes stock. */
public final class OutboundStrategy implements StockEffectStrategy {

    @Override
    public Direction direction() {
        return Direction.OUTBOUND;
    }

    @Override
    public int deltaFor(int quantity) {
        return -quantity;
    }
}
