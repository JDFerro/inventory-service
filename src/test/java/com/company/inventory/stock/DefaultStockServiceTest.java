package com.company.inventory.stock;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.company.inventory.common.exception.ResourceNotFoundException;
import com.company.inventory.product.Product;
import com.company.inventory.product.ProductRepository;
import com.company.inventory.stock.domain.ActiveProductRule;
import com.company.inventory.stock.domain.InactiveProductException;
import com.company.inventory.stock.domain.InboundStrategy;
import com.company.inventory.stock.domain.InsufficientStockException;
import com.company.inventory.stock.domain.MovementType;
import com.company.inventory.stock.domain.OutboundStrategy;
import com.company.inventory.stock.domain.StockEffectStrategies;
import com.company.inventory.stock.domain.StockRuleChain;
import com.company.inventory.stock.domain.SufficientStockRule;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class DefaultStockServiceTest {

    private static final Long PRODUCT_ID = 1L;

    @Mock
    private ProductRepository products;

    @Mock
    private StockMovementRepository movements;

    private DefaultStockService service;

    @BeforeEach
    void setUp() {
        service = new DefaultStockService(
                products,
                movements,
                new StockEffectStrategies(List.of(new InboundStrategy(), new OutboundStrategy())),
                new StockRuleChain(List.of(new ActiveProductRule(), new SufficientStockRule())));
    }

    @Test
    void receiptAppendsAMovementWithTheQuantityReceived() {
        when(products.findByIdForUpdate(PRODUCT_ID)).thenReturn(Optional.of(product(true)));
        when(movements.currentBalance(PRODUCT_ID)).thenReturn(0L);
        when(movements.save(any(StockMovement.class))).thenAnswer(call -> call.getArgument(0));

        StockMovement saved = service.register(command(MovementType.RECEIPT, 50));

        assertThat(saved.getQuantity()).isEqualTo(50);
        assertThat(saved.getType()).isEqualTo(MovementType.RECEIPT);
        assertThat(saved.getProductId()).isEqualTo(PRODUCT_ID);
    }

    @Test
    void issueStoresThePositiveQuantityWhenThereIsEnoughStock() {
        when(products.findByIdForUpdate(PRODUCT_ID)).thenReturn(Optional.of(product(true)));
        when(movements.currentBalance(PRODUCT_ID)).thenReturn(30L);
        when(movements.save(any(StockMovement.class))).thenAnswer(call -> call.getArgument(0));

        service.register(command(MovementType.ISSUE, 20));

        ArgumentCaptor<StockMovement> captor = ArgumentCaptor.forClass(StockMovement.class);
        verify(movements).save(captor.capture());
        assertThat(captor.getValue().getQuantity()).isEqualTo(20);
        assertThat(captor.getValue().getType()).isEqualTo(MovementType.ISSUE);
    }

    @Test
    void issueBeyondTheBalanceIsRejectedAndNothingIsSaved() {
        when(products.findByIdForUpdate(PRODUCT_ID)).thenReturn(Optional.of(product(true)));
        when(movements.currentBalance(PRODUCT_ID)).thenReturn(10L);

        assertThatThrownBy(() -> service.register(command(MovementType.ISSUE, 11)))
                .isInstanceOf(InsufficientStockException.class);
        verify(movements, never()).save(any());
    }

    @Test
    void inactiveProductRejectsMovements() {
        when(products.findByIdForUpdate(PRODUCT_ID)).thenReturn(Optional.of(product(false)));
        when(movements.currentBalance(PRODUCT_ID)).thenReturn(10L);

        assertThatThrownBy(() -> service.register(command(MovementType.RECEIPT, 5)))
                .isInstanceOf(InactiveProductException.class);
        verify(movements, never()).save(any());
    }

    @Test
    void unknownProductIsReportedAsNotFound() {
        when(products.findByIdForUpdate(PRODUCT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.register(command(MovementType.RECEIPT, 5)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void levelOfReportsTheLedgerBalance() {
        when(products.findById(PRODUCT_ID)).thenReturn(Optional.of(product(true)));
        when(movements.currentBalance(PRODUCT_ID)).thenReturn(30L);

        StockLevel level = service.levelOf(PRODUCT_ID);

        assertThat(level.quantityOnHand()).isEqualTo(30L);
        assertThat(level.sku()).isEqualTo("SKU-1");
    }

    private static RegisterMovementCommand command(MovementType type, int quantity) {
        return new RegisterMovementCommand(PRODUCT_ID, type, quantity, null, null);
    }

    private static Product product(boolean active) {
        Product product = new Product("sku-1", "Keyboard", null, new BigDecimal("149.90"));
        ReflectionTestUtils.setField(product, "id", PRODUCT_ID);
        ReflectionTestUtils.setField(product, "active", active);
        return product;
    }
}
