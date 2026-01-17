package com.inventory.pos.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request DTO for importing goods.
 * 
 * Flow:
 * 1. Scan packaging barcode
 * 2. System identifies product and unit
 * 3. User inputs quantity, import price, expiry date
 * 4. System creates batch and generates batch QR code
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportGoodsRequest {
    @NotNull(message = "Barcode is required")
    private String barcode; // Packaging barcode

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private Integer quantity; // Quantity in scanned unit

    @NotNull(message = "Import price per base unit is required")
    @Positive(message = "Import price must be positive")
    private BigDecimal importPricePerBase;

    private LocalDate expiryDate; // Optional
}
