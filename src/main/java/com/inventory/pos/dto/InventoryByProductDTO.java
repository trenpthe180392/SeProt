package com.inventory.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryByProductDTO {
    private Long productId;
    private String productName;
    private String baseUnitName;
    private Integer totalQuantityBase; // Sum of all active batch quantities
    private BigDecimal averageImportPrice;
    private Integer activeBatchCount;
}
