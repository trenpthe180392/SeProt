package com.inventory.pos.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for selling goods.
 * 
 * CRITICAL: Selling MUST be done by scanning the Batch QR Code.
 * This ensures exact batch identification and deduction.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SellGoodsRequest {
    @NotNull(message = "Batch QR code is required")
    private String batchQrCode; // Batch QR code scanned from physical goods

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantity; // Quantity to sell (in base unit or converted unit)

    private Long unitId; // Optional: if provided, quantity is in this unit (will be converted to base)
    // If unitId is null, quantity is assumed to be in base unit
}
