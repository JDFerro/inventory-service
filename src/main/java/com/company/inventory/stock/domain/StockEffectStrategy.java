package com.company.inventory.stock.domain;

/**
 * Strategy: converts the positive quantity requested by a client into the signed
 * change applied to the ledger, for one {@link Direction}.
 */
public interface StockEffectStrategy {

    Direction direction();

    int deltaFor(int quantity);
}
