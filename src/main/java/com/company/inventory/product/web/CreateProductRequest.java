package com.company.inventory.product.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Body of {@code POST /api/v1/products}. There is no stock field: stock is managed through movements. */
public record CreateProductRequest(
        @Schema(example = "KB-MECH-001")
        @NotBlank @Size(max = 64)
        @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "may only contain letters, digits, '.', '_' and '-'")
        String sku,

        @Schema(example = "Mechanical keyboard")
        @NotBlank @Size(max = 150)
        String name,

        @Schema(example = "75% layout, hot-swappable switches")
        @Size(max = 1000)
        String description,

        @Schema(example = "149.90")
        @NotNull @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 10, fraction = 2)
        BigDecimal unitPrice) {
}
