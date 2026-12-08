package com.company.inventory.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Use cases of the product catalog. Controllers depend on this abstraction, not on its implementation. */
public interface ProductService {

    Product create(CreateProductCommand command);

    Page<Product> search(ProductSearchCriteria criteria, Pageable pageable);

    Product getById(Long id);

    Product update(Long id, UpdateProductCommand command);

    /** Soft delete: the product is kept (stock history references it) but becomes inactive. */
    void deactivate(Long id);
}
