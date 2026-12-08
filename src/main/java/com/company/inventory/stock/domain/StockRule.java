package com.company.inventory.stock.domain;

import com.company.inventory.common.exception.BusinessRuleViolationException;

/**
 * One business rule, one class (Single Responsibility). Services do not contain
 * conditionals about stock: they delegate to the rules, which throw when violated.
 */
public interface StockRule {

    /** @throws BusinessRuleViolationException when the movement is not allowed */
    void check(StockContext context);
}
