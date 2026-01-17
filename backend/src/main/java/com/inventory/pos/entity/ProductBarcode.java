package com.inventory.pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ProductBarcode entity represents a packaging barcode (manufacturer barcode).
 * 
 * This barcode identifies:
 * - Product
 * - Unit (packaging unit)
 * 
 * It does NOT identify a specific batch.
 * Used during import to identify what product/unit is being imported.
 */
@Entity
@Table(name = "product_barcodes", uniqueConstraints = {
    @UniqueConstraint(columnNames = "barcode")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductBarcode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String barcode; // Unique packaging barcode

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_unit_id", nullable = false)
    private ProductUnit productUnit;

    public ProductBarcode(String barcode, ProductUnit productUnit) {
        this.barcode = barcode;
        this.productUnit = productUnit;
    }
}
