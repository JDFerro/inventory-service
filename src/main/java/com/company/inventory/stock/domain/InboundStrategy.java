package com.company.inventory.stock.domain;

/** Adds stock. */
public final class InboundStrategy implements StockEffectStrategy {

    @Override
    public Direction direction() {
        return Direction.INBOUND;
    }

    @Override
    public int deltaFor(int quantity) {
        return quantity;
    }
}
