package com.inventory.pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * BatchCode entity represents a system-generated QR code for a specific batch.
 * 
 * CRITICAL: This is the code that MUST be scanned when selling goods.
 * It ensures exact batch identification and deduction.
 * 
 * The code is generated at import time and printed/attached to physical goods.
 */
@Entity
@Table(name = "batch_codes", uniqueConstraints = {
    @UniqueConstraint(columnNames = "code")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code; // Unique QR code (UUID or string)

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false, unique = true)
    private Batch batch;

    public BatchCode(String code, Batch batch) {
        this.code = code;
        this.batch = batch;
    }
}
