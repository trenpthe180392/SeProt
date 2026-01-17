package com.inventory.pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * SaleDetail entity represents a line item in a sale.
 * 
 * CRITICAL: Each sale detail records:
 * - The exact batch from which goods were sold
 * - Quantity in base units
 * - Full traceability: sale → batch → import
 */
@Entity
@Table(name = "sale_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private Batch batch;

    @Column(name = "quantity_base", nullable = false)
    private Integer quantityBase; // Quantity sold in base units

    @Column(name = "price_per_base", nullable = false, precision = 19, scale = 2)
    private BigDecimal pricePerBase;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    public SaleDetail(Sale sale, Product product, Batch batch, Integer quantityBase, 
                     BigDecimal pricePerBase, BigDecimal subtotal) {
        this.sale = sale;
        this.product = product;
        this.batch = batch;
        this.quantityBase = quantityBase;
        this.pricePerBase = pricePerBase;
        this.subtotal = subtotal;
    }
}
