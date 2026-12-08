package com.company.inventory.stock;

import com.company.inventory.common.exception.ResourceNotFoundException;
import com.company.inventory.product.Product;
import com.company.inventory.product.ProductRepository;
import com.company.inventory.stock.domain.StockContext;
import com.company.inventory.stock.domain.StockEffectStrategies;
import com.company.inventory.stock.domain.StockRuleChain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Orchestrates a movement: lock the product, compute the signed effect on stock (strategy), run
 * the business rules (chain) and append the movement. It holds no business conditionals itself.
 */
@Service
class DefaultStockService implements StockService {

    private final ProductRepository products;
    private final StockMovementRepository movements;
    private final StockEffectStrategies strategies;
    private final StockRuleChain rules;

    DefaultStockService(
            ProductRepository products,
            StockMovementRepository movements,
            StockEffectStrategies strategies,
            StockRuleChain rules) {
        this.products = products;
        this.movements = movements;
        this.strategies = strategies;
        this.rules = rules;
    }

    @Override
    @Transactional
    public StockMovement register(RegisterMovementCommand command) {
        Product product = products.findByIdForUpdate(command.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", command.productId()));

        int delta = strategies.deltaFor(command.type(), command.quantity());
        long balance = movements.currentBalance(product.getId());
        rules.check(new StockContext(product.getId(), product.isActive(), balance, delta));

        return movements.save(new StockMovement(
                product.getId(), command.type(), command.quantity(), command.reason(), command.reference()));
    }

    @Override
    @Transactional(readOnly = true)
    public StockLevel levelOf(Long productId) {
        Product product = require(productId);
        return new StockLevel(product.getId(), product.getSku(), movements.currentBalance(productId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StockMovement> history(Long productId, Pageable pageable) {
        require(productId);
        return movements.findByProductId(productId, pageable);
    }

    private Product require(Long productId) {
        return products.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", productId));
    }
}
