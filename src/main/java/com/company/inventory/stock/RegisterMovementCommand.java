package com.company.inventory.stock;

import com.company.inventory.stock.domain.MovementType;

/**
 * Input of the "register stock movement" use case.
 *
 * @param quantity always positive; the movement type decides whether it adds or removes stock
 */
public record RegisterMovementCommand(
        Long productId, MovementType type, int quantity, String reason, String reference) {
}
