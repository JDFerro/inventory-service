package com.company.inventory.product;

import java.util.Locale;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specification pattern: each filter is a small reusable predicate. Optional filters are
 * composed without conditionals, falling back to "match everything".
 */
final class ProductSpecifications {

    private static final Specification<Product> ALL = (root, query, cb) -> cb.conjunction();

    private ProductSpecifications() {
    }

    static Specification<Product> matching(ProductSearchCriteria criteria) {
        Specification<Product> byText = Optional.ofNullable(criteria.query())
                .filter(text -> !text.isBlank())
                .map(ProductSpecifications::nameOrSkuContains)
                .orElse(ALL);
        Specification<Product> byStatus = Optional.ofNullable(criteria.active())
                .map(ProductSpecifications::hasActiveStatus)
                .orElse(ALL);
        return byText.and(byStatus);
    }

    private static Specification<Product> nameOrSkuContains(String text) {
        String pattern = "%" + text.trim().toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.<String>get("name")), pattern),
                cb.like(cb.lower(root.<String>get("sku")), pattern));
    }

    private static Specification<Product> hasActiveStatus(boolean active) {
        return (root, query, cb) -> cb.equal(root.get("active"), active);
    }
}
