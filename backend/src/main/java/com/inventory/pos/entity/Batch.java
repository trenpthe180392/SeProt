package com.inventory.pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Batch entity represents a specific batch of imported goods.
 * 
 * CRITICAL RULES:
 * - Each import operation creates exactly ONE batch
 * - Batches are NEVER merged
 * - Batch quantity decreases only through selling
 * - All quantities are stored in BASE units
 * - Batch status tracks lifecycle: ACTIVE -> (EXPIRED/EMPTY)
 */
@Entity
@Table(name = "batches")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Batch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "quantity_base", nullable = false)
    private Integer quantityBase; // Remaining quantity in base unit

    @Column(name = "import_price_per_base", nullable = false, precision = 19, scale = 2)
    private BigDecimal importPricePerBase;

    @Column(name = "import_date", nullable = false)
    private LocalDateTime importDate;

    @Column(name = "expiry_date")
    private LocalDate expiryDate; // Nullable

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BatchStatus status;

    public enum BatchStatus {
        ACTIVE,   // Batch is active and available for sale
        EXPIRED,  // Batch has passed expiry date
        EMPTY     // Batch quantity has reached zero
    }

    public Batch(Product product, Integer quantityBase, BigDecimal importPricePerBase, 
                 LocalDate expiryDate) {
        this.product = product;
        this.quantityBase = quantityBase;
        this.importPricePerBase = importPricePerBase;
        this.importDate = LocalDateTime.now();
        this.expiryDate = expiryDate;
        this.status = BatchStatus.ACTIVE;
    }
}
