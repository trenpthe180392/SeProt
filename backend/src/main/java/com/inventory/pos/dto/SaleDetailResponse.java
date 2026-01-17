package com.inventory.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleDetailResponse {
    private Long saleDetailId;
    private Long productId;
    private String productName;
    private Long batchId;
    private Integer quantityBase;
    private BigDecimal pricePerBase;
    private BigDecimal subtotal;
}
