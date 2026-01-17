package com.inventory.pos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductBarcodeDTO {
    private Long id;
    private String barcode;
    private Long productUnitId;
    private Long productId;
    private String productName;
    private Long unitId;
    private String unitName;
    private Integer ratioToBase;
}
