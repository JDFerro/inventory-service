package com.company.inventory.product;

import com.company.inventory.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class DefaultProductService implements ProductService {

    private final ProductRepository products;

    DefaultProductService(ProductRepository products) {
        this.products = products;
    }

    @Override
    @Transactional
    public Product create(CreateProductCommand command) {
        Product product = new Product(command.sku(), command.name(), command.description(), command.unitPrice());
        // Flush now so a duplicate SKU (unique constraint) fails inside this call, not at commit time.
        return products.saveAndFlush(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Product> search(ProductSearchCriteria criteria, Pageable pageable) {
        return products.findAll(ProductSpecifications.matching(criteria), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Product getById(Long id) {
        return require(id);
    }

    @Override
    @Transactional
    public Product update(Long id, UpdateProductCommand command) {
        Product product = require(id);
        product.applyChanges(command);
        return products.saveAndFlush(product);
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        require(id).deactivate();
    }

    private Product require(Long id) {
        return products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }
}
