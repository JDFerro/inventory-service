package com.company.inventory.product.web;

import com.company.inventory.product.CreateProductCommand;
import com.company.inventory.product.Product;
import com.company.inventory.product.UpdateProductCommand;
import org.springframework.stereotype.Component;

/** Translates between the HTTP contract (DTOs) and the application layer (commands, entities). */
@Component
public class ProductWebMapper {

    public CreateProductCommand toCommand(CreateProductRequest request) {
        return new CreateProductCommand(request.sku(), request.name(), request.description(), request.unitPrice());
    }

    public UpdateProductCommand toCommand(UpdateProductRequest request) {
        return new UpdateProductCommand(request.name(), request.description(), request.unitPrice(), request.active());
    }

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getUnitPrice(),
                product.isActive(),
                product.getCreatedAt(),
                product.getUpdatedAt());
    }
}
