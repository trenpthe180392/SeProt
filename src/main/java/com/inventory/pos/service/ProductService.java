package com.inventory.pos.service;

import com.inventory.pos.dto.ProductDTO;
import com.inventory.pos.entity.Product;
import com.inventory.pos.entity.Unit;
import com.inventory.pos.exception.ResourceNotFoundException;
import com.inventory.pos.repository.ProductRepository;
import com.inventory.pos.repository.UnitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UnitRepository unitRepository;

    public ProductDTO createProduct(ProductDTO productDTO) {
        Unit baseUnit = unitRepository.findById(productDTO.getBaseUnitId())
            .orElseThrow(() -> new ResourceNotFoundException("Unit not found with id: " + productDTO.getBaseUnitId()));

        Product product = new Product();
        product.setName(productDTO.getName());
        product.setBaseUnit(baseUnit);
        product.setImportPricePerBase(productDTO.getImportPricePerBase());
        product.setExportPricePerBase(productDTO.getExportPricePerBase());

        product = productRepository.save(product);
        return toDTO(product);
    }

    public ProductDTO getProduct(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return toDTO(product);
    }

    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    private ProductDTO toDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setBaseUnitId(product.getBaseUnit().getId());
        dto.setBaseUnitName(product.getBaseUnit().getName());
        dto.setImportPricePerBase(product.getImportPricePerBase());
        dto.setExportPricePerBase(product.getExportPricePerBase());
        return dto;
    }

    public Product getProductEntity(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }
}
