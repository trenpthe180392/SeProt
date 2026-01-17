package com.inventory.pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ProductUnit entity represents the relationship between a product and a unit.
 * It defines how many base units are equivalent to this unit.
 * 
 * Example: Product "Milk" has base unit "liter"
 * - ProductUnit: product="Milk", unit="liter", ratio_to_base=1
 * - ProductUnit: product="Milk", unit="carton", ratio_to_base=12 (1 carton = 12 liters)
 */
@Entity
@Table(name = "product_units", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"product_id", "unit_id"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductUnit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unit_id", nullable = false)
    private Unit unit;

    @Column(name = "ratio_to_base", nullable = false)
    private Integer ratioToBase; // Must be > 0

    public ProductUnit(Product product, Unit unit, Integer ratioToBase) {
        this.product = product;
        this.unit = unit;
        this.ratioToBase = ratioToBase;
    }
}
