package com.inventory.pos.service;

import com.inventory.pos.dto.ProductBarcodeDTO;
import com.inventory.pos.entity.ProductBarcode;
import com.inventory.pos.entity.ProductUnit;
import com.inventory.pos.exception.BusinessException;
import com.inventory.pos.exception.ResourceNotFoundException;
import com.inventory.pos.repository.ProductBarcodeRepository;
import com.inventory.pos.repository.ProductUnitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BarcodeService {
    @Autowired
    private ProductBarcodeRepository productBarcodeRepository;
    
    @Autowired
    private ProductUnitRepository productUnitRepository;

    /**
     * Register a packaging barcode (manufacturer barcode).
     * This barcode identifies product + unit, but NOT a specific batch.
     */
    public ProductBarcodeDTO registerBarcode(String barcode, Long productUnitId) {
        // Check if barcode already exists
        if (productBarcodeRepository.findByBarcode(barcode).isPresent()) {
            throw new BusinessException("Barcode already registered: " + barcode);
        }

        ProductUnit productUnit = productUnitRepository.findById(productUnitId)
            .orElseThrow(() -> new ResourceNotFoundException("ProductUnit not found with id: " + productUnitId));

        ProductBarcode productBarcode = new ProductBarcode(barcode, productUnit);
        productBarcode = productBarcodeRepository.save(productBarcode);
        return toDTO(productBarcode);
    }

    public ProductBarcodeDTO getBarcode(String barcode) {
        ProductBarcode productBarcode = productBarcodeRepository.findByBarcode(barcode)
            .orElseThrow(() -> new ResourceNotFoundException("Barcode not found: " + barcode));
        return toDTO(productBarcode);
    }

    private ProductBarcodeDTO toDTO(ProductBarcode productBarcode) {
        ProductBarcodeDTO dto = new ProductBarcodeDTO();
        dto.setId(productBarcode.getId());
        dto.setBarcode(productBarcode.getBarcode());
        dto.setProductUnitId(productBarcode.getProductUnit().getId());
        dto.setProductId(productBarcode.getProductUnit().getProduct().getId());
        dto.setProductName(productBarcode.getProductUnit().getProduct().getName());
        dto.setUnitId(productBarcode.getProductUnit().getUnit().getId());
        dto.setUnitName(productBarcode.getProductUnit().getUnit().getName());
        dto.setRatioToBase(productBarcode.getProductUnit().getRatioToBase());
        return dto;
    }

    public ProductBarcode getBarcodeEntity(String barcode) {
        return productBarcodeRepository.findByBarcode(barcode)
            .orElseThrow(() -> new ResourceNotFoundException("Barcode not found: " + barcode));
    }
}
