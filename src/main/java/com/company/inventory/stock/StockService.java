package com.company.inventory.stock;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Use cases of the stock ledger. */
public interface StockService {

    /** Appends a movement to the ledger after checking every business rule. */
    StockMovement register(RegisterMovementCommand command);

    StockLevel levelOf(Long productId);

    Page<StockMovement> history(Long productId, Pageable pageable);
}
