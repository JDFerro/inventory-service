package com.company.inventory.stock;

import com.company.inventory.stock.domain.MovementType;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    /**
     * Sum of the quantities of the movements that add stock minus the sum of those that remove it.
     * The set of "adding" types is passed in, so the direction of each type is defined in one
     * place only ({@link MovementType}).
     */
    @Query("""
            select coalesce(sum(case when m.type in (:inbound) then m.quantity else (0 - m.quantity) end), 0)
            from StockMovement m
            where m.productId = :productId
            """)
    long balanceOf(@Param("productId") Long productId, @Param("inbound") Collection<MovementType> inbound);

    /** Stock on hand (0 when the product has no movements). */
    default long currentBalance(Long productId) {
        return balanceOf(productId, MovementType.inboundTypes());
    }

    Page<StockMovement> findByProductId(Long productId, Pageable pageable);
}
