package com.inventory.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductUnitDTO {
    private Long id;
    private Long productId;
    private String productName;
    private Long unitId;
    private String unitName;
    private Integer ratioToBase;
}
