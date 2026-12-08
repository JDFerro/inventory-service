package com.company.inventory.product;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Catalog entry. It deliberately holds no stock quantity: stock is derived from the
 * stock ledger (see the {@code stock} package), so a product can be created without it.
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false, length = 64)
    private String sku;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private boolean active = true;

    @Version
    private long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Product() {
        // required by JPA
    }

    public Product(String sku, String name, String description, BigDecimal unitPrice) {
        this.sku = sku.trim().toUpperCase(Locale.ROOT);
        this.name = name.trim();
        this.description = description;
        this.unitPrice = unitPrice;
    }

    /** Applies only the fields that were provided (PATCH semantics). */
    public void applyChanges(UpdateProductCommand changes) {
        Optional.ofNullable(changes.name()).map(String::trim).ifPresent(value -> this.name = value);
        Optional.ofNullable(changes.description()).ifPresent(value -> this.description = value);
        Optional.ofNullable(changes.unitPrice()).ifPresent(value -> this.unitPrice = value);
        Optional.ofNullable(changes.active()).ifPresent(value -> this.active = value);
    }

    public void deactivate() {
        this.active = false;
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
