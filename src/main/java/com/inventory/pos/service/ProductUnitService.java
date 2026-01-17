package com.inventory.pos.service;

import com.inventory.pos.dto.ProductUnitDTO;
import com.inventory.pos.entity.Product;
import com.inventory.pos.entity.ProductUnit;
import com.inventory.pos.entity.Unit;
import com.inventory.pos.exception.BusinessException;
import com.inventory.pos.exception.ResourceNotFoundException;
import com.inventory.pos.repository.ProductRepository;
import com.inventory.pos.repository.ProductUnitRepository;
import com.inventory.pos.repository.UnitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductUnitService {
    @Autowired
    private ProductUnitRepository productUnitRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UnitRepository unitRepository;

    public ProductUnitDTO createProductUnit(ProductUnitDTO productUnitDTO) {
        Product product = productRepository.findById(productUnitDTO.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + productUnitDTO.getProductId()));
        
        Unit unit = unitRepository.findById(productUnitDTO.getUnitId())
            .orElseThrow(() -> new ResourceNotFoundException("Unit not found with id: " + productUnitDTO.getUnitId()));

        if (productUnitDTO.getRatioToBase() <= 0) {
            throw new BusinessException("Ratio to base must be greater than 0");
        }

        // Check if this product-unit combination already exists
        productUnitRepository.findByProductIdAndUnitId(productUnitDTO.getProductId(), productUnitDTO.getUnitId())
            .ifPresent(pu -> {
                throw new BusinessException("Product-Unit mapping already exists");
            });

        ProductUnit productUnit = new ProductUnit(product, unit, productUnitDTO.getRatioToBase());
        productUnit = productUnitRepository.save(productUnit);
        return toDTO(productUnit);
    }

    public List<ProductUnitDTO> getProductUnitsByProduct(Long productId) {
        return productUnitRepository.findByProductId(productId).stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    private ProductUnitDTO toDTO(ProductUnit productUnit) {
        ProductUnitDTO dto = new ProductUnitDTO();
        dto.setId(productUnit.getId());
        dto.setProductId(productUnit.getProduct().getId());
        dto.setProductName(productUnit.getProduct().getName());
        dto.setUnitId(productUnit.getUnit().getId());
        dto.setUnitName(productUnit.getUnit().getName());
        dto.setRatioToBase(productUnit.getRatioToBase());
        return dto;
    }

    public ProductUnit getProductUnitEntity(Long id) {
        return productUnitRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("ProductUnit not found with id: " + id));
    }
}
