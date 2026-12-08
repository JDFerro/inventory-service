package com.company.inventory.stock.web;

import com.company.inventory.stock.RegisterMovementCommand;
import com.company.inventory.stock.StockLevel;
import com.company.inventory.stock.StockMovement;
import org.springframework.stereotype.Component;

@Component
public class StockWebMapper {

    public RegisterMovementCommand toCommand(Long productId, RegisterMovementRequest request) {
        return new RegisterMovementCommand(
                productId, request.type(), request.quantity(), request.reason(), request.reference());
    }

    public StockMovementResponse toResponse(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getProductId(),
                movement.getType(),
                movement.getQuantity(),
                movement.getReason(),
                movement.getReference(),
                movement.getCreatedAt());
    }

    public StockLevelResponse toResponse(StockLevel level) {
        return new StockLevelResponse(level.productId(), level.sku(), level.quantityOnHand());
    }
}
