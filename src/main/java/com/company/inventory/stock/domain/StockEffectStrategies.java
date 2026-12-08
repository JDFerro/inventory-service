package com.company.inventory.stock.domain;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Registry / factory of {@link StockEffectStrategy} instances. Supporting a new
 * direction means adding a new strategy class and registering it; nothing here changes
 * (Open/Closed Principle).
 */
public final class StockEffectStrategies {

    private final Map<Direction, StockEffectStrategy> byDirection;

    public StockEffectStrategies(Collection<? extends StockEffectStrategy> strategies) {
        this.byDirection = strategies.stream()
                .collect(Collectors.toUnmodifiableMap(StockEffectStrategy::direction, Function.identity()));
    }

    public int deltaFor(MovementType type, int quantity) {
        return Optional.ofNullable(byDirection.get(type.direction()))
                .orElseThrow(() -> new IllegalStateException("No strategy registered for " + type.direction()))
                .deltaFor(quantity);
    }
}
