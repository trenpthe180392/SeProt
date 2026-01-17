package com.inventory.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaleResponse {
    private Long saleId;
    private LocalDateTime saleDate;
    private BigDecimal totalAmount;
    private List<SaleDetailResponse> details;
}
