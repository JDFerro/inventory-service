package com.company.inventory.common.exception;

/**
 * Base type for violations of a business rule (as opposed to malformed input).
 * Each subclass carries a stable machine-readable {@code code} that API clients can rely on.
 * Mapped to HTTP 422.
 */
public abstract class BusinessRuleViolationException extends RuntimeException {

    private final String code;

    protected BusinessRuleViolationException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
