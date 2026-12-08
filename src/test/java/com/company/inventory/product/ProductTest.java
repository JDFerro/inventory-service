package com.company.inventory.product;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductTest {

    private Product newProduct() {
        return new Product("  kb-1 ", "  Keyboard ", "Mechanical", new BigDecimal("149.90"));
    }

    @Test
    void constructorNormalizesSkuAndName() {
        Product product = newProduct();

        assertThat(product.getSku()).isEqualTo("KB-1");
        assertThat(product.getName()).isEqualTo("Keyboard");
        assertThat(product.isActive()).isTrue();
    }

    @Test
    void applyChangesOnlyTouchesTheProvidedFields() {
        Product product = newProduct();

        product.applyChanges(new UpdateProductCommand(null, null, new BigDecimal("99.00"), null));

        assertThat(product.getUnitPrice()).isEqualByComparingTo("99.00");
        assertThat(product.getName()).isEqualTo("Keyboard");
        assertThat(product.getDescription()).isEqualTo("Mechanical");
        assertThat(product.isActive()).isTrue();
    }

    @Test
    void applyChangesCanReactivateAProduct() {
        Product product = newProduct();
        product.deactivate();

        product.applyChanges(new UpdateProductCommand(null, null, null, true));

        assertThat(product.isActive()).isTrue();
    }
}
