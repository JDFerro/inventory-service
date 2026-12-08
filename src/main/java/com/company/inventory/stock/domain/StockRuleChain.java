package com.company.inventory.stock.domain;

import java.util.List;

/** Composite: applies every registered rule, in order, to a movement. */
public final class StockRuleChain {

    private final List<StockRule> rules;

    public StockRuleChain(List<? extends StockRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public void check(StockContext context) {
        rules.forEach(rule -> rule.check(context));
    }
}
