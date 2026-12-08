package com.company.inventory.product;

/**
 * Optional filters for listing products.
 *
 * @param query free text matched against name and SKU (may be {@code null})
 * @param active restrict to active / inactive products ({@code null} = both)
 */
public record ProductSearchCriteria(String query, Boolean active) {
}
