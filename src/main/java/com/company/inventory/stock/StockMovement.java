package com.company.inventory.stock;

import com.company.inventory.stock.domain.MovementType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

/**
 * One immutable row of the stock ledger. There are no setters: a movement is never edited;
 * mistakes are corrected with a compensating adjustment movement.
 */
@Entity
@Table(name = "stock_movements")
public class StockMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false, updatable = false)
    private Long productId;

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_type", nullable = false, updatable = false, length = 30)
    private MovementType type;

    /** Positive quantity of this movement; the type decides whether it adds or removes stock. */
    @Column(nullable = false, updatable = false)
    private int quantity;

    @Column(length = 255, updatable = false)
    private String reason;

    @Column(length = 100, updatable = false)
    private String reference;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected StockMovement() {
        // required by JPA
    }

    public StockMovement(Long productId, MovementType type, int quantity, String reason, String reference) {
        this.productId = productId;
        this.type = type;
        this.quantity = quantity;
        this.reason = reason;
        this.reference = reference;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public MovementType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getReason() {
        return reason;
    }

    public String getReference() {
        return reference;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
