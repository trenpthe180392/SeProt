package com.inventory.pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Product entity represents a product in the inventory system.
 * Each product has exactly ONE base unit (smallest unit stored in inventory).
 * All inventory quantities are stored ONLY in base units.
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "base_unit_id", nullable = false)
    private Unit baseUnit;

    @Column(name = "import_price_per_base", nullable = false, precision = 19, scale = 2)
    private BigDecimal importPricePerBase;

    @Column(name = "export_price_per_base", nullable = false, precision = 19, scale = 2)
    private BigDecimal exportPricePerBase;
}
