package com.company.inventory.stock.web;

import com.company.inventory.stock.domain.MovementType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Body of {@code POST /api/v1/products/{productId}/stock-movements}. */
public record RegisterMovementRequest(
        @Schema(example = "RECEIPT")
        @NotNull
        MovementType type,

        @Schema(description = "Always positive; the type decides whether stock increases or decreases", example = "50")
        @NotNull @Positive @Max(1_000_000)
        Integer quantity,

        @Schema(example = "Purchase order received")
        @Size(max = 255)
        String reason,

        @Schema(example = "PO-2026-0042")
        @Size(max = 100)
        String reference) {
}
