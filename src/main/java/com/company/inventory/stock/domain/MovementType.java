package com.company.inventory.stock.domain;

import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Business reasons for a change in stock. The quantity sent by clients is always positive. */
public enum MovementType {
    RECEIPT(Direction.INBOUND),
    ADJUSTMENT_INCREASE(Direction.INBOUND),
    ISSUE(Direction.OUTBOUND),
    ADJUSTMENT_DECREASE(Direction.OUTBOUND);

    private final Direction direction;

    MovementType(Direction direction) {
        this.direction = direction;
    }

    public Direction direction() {
        return direction;
    }

    /** Types that add stock. */
    public static Set<MovementType> inboundTypes() {
        return Stream.of(values())
                .filter(type -> type.direction == Direction.INBOUND)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(MovementType.class)));
    }
}
