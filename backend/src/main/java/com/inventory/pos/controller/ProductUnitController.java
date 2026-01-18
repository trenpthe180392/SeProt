package com.inventory.pos.controller;

import com.inventory.pos.dto.ProductUnitDTO;
import com.inventory.pos.service.ProductUnitService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/product-units")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductUnitController {
    @Autowired
    private ProductUnitService productUnitService;

    @PostMapping
    public ResponseEntity<ProductUnitDTO> createProductUnit(@Valid @RequestBody ProductUnitDTO productUnitDTO) {
        ProductUnitDTO created = productUnitService.createProductUnit(productUnitDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductUnitDTO>> getProductUnitsByProduct(@PathVariable Long productId) {
        List<ProductUnitDTO> productUnits = productUnitService.getProductUnitsByProduct(productId);
        return ResponseEntity.ok(productUnits);
    }
}
