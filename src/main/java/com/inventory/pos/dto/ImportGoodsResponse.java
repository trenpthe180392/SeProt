package com.inventory.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Response DTO after importing goods.
 * Contains the generated batch QR code that must be printed and attached to physical goods.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImportGoodsResponse {
    private Long batchId;
    private Long productId;
    private String productName;
    private Integer quantityBase; // Quantity in base units
    private BigDecimal importPricePerBase;
    private LocalDateTime importDate;
    private LocalDate expiryDate;
    private String batchQrCode; // CRITICAL: This QR code must be scanned when selling
}
