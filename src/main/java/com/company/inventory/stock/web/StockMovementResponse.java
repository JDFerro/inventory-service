package com.company.inventory.stock.web;

import com.company.inventory.stock.domain.MovementType;
import java.time.Instant;

public record StockMovementResponse(
        Long id,
        Long productId,
        MovementType type,
        int quantity,
        String reason,
        String reference,
        Instant createdAt) {
}
