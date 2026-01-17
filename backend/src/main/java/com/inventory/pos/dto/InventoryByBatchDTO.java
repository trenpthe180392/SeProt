package com.inventory.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryByBatchDTO {
    private Long batchId;
    private String batchQrCode;
    private Long productId;
    private String productName;
    private Integer quantityBase;
    private BigDecimal importPricePerBase;
    private LocalDateTime importDate;
    private LocalDate expiryDate;
    private String status;
}
