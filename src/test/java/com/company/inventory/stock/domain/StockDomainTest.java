package com.company.inventory.stock.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Pure unit tests: the stock domain has no Spring or JPA dependencies. */
class StockDomainTest {

    private final StockEffectStrategies strategies =
            new StockEffectStrategies(List.of(new InboundStrategy(), new OutboundStrategy()));
    private final StockRuleChain rules =
            new StockRuleChain(List.of(new ActiveProductRule(), new SufficientStockRule()));

    @ParameterizedTest
    @CsvSource({
        "RECEIPT, 50, 50",
        "ADJUSTMENT_INCREASE, 3, 3",
        "ISSUE, 20, -20",
        "ADJUSTMENT_DECREASE, 4, -4"
    })
    void strategyConvertsPositiveQuantityIntoSignedDelta(MovementType type, int quantity, int expectedDelta) {
        assertThat(strategies.deltaFor(type, quantity)).isEqualTo(expectedDelta);
    }

    @Test
    void onlyReceiptsAndIncreasesAddStock() {
        assertThat(MovementType.inboundTypes())
                .containsExactlyInAnyOrder(MovementType.RECEIPT, MovementType.ADJUSTMENT_INCREASE);
    }

    @Test
    void missingStrategyIsAConfigurationError() {
        StockEffectStrategies onlyInbound = new StockEffectStrategies(List.of(new InboundStrategy()));

        assertThatThrownBy(() -> onlyInbound.deltaFor(MovementType.ISSUE, 1))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void issuingExactlyTheBalanceIsAllowed() {
        assertThatCode(() -> rules.check(new StockContext(1L, true, 30, -30))).doesNotThrowAnyException();
    }

    @Test
    void issuingMoreThanTheBalanceIsRejected() {
        assertThatThrownBy(() -> rules.check(new StockContext(1L, true, 30, -31)))
                .isInstanceOf(InsufficientStockException.class)
                .hasMessage("Insufficient stock for product 1: available 30, requested 31");
    }

    @Test
    void receivingStockOnAProductWithoutStockIsAllowed() {
        assertThatCode(() -> rules.check(new StockContext(1L, true, 0, 10))).doesNotThrowAnyException();
    }

    @Test
    void inactiveProductsRejectEveryMovement() {
        assertThatThrownBy(() -> rules.check(new StockContext(1L, false, 100, 5)))
                .isInstanceOf(InactiveProductException.class)
                .extracting("code")
                .isEqualTo("PRODUCT_INACTIVE");
    }
}
