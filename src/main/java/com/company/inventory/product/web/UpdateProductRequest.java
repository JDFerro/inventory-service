package com.company.inventory.product.web;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.stream.Stream;

/** Body of {@code PATCH /api/v1/products/{id}}: every field is optional, only those sent are changed. */
public record UpdateProductRequest(
        @Schema(example = "Mechanical keyboard v2")
        @Size(max = 150) @Pattern(regexp = ".*\\S.*", message = "must not be blank")
        String name,

        @Size(max = 1000)
        String description,

        @Schema(example = "139.90")
        @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 10, fraction = 2)
        BigDecimal unitPrice,

        Boolean active) {

    @JsonIgnore
    @Schema(hidden = true)
    @AssertTrue(message = "at least one field must be provided")
    public boolean isAtLeastOneFieldProvided() {
        return Stream.of(name, description, unitPrice, active).anyMatch(value -> value != null);
    }
}
