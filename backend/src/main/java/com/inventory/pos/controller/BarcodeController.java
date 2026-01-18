package com.inventory.pos.controller;

import com.inventory.pos.dto.ProductBarcodeDTO;
import com.inventory.pos.service.BarcodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/barcodes")
@CrossOrigin(origins = "http://localhost:5173")
public class BarcodeController {
    @Autowired
    private BarcodeService barcodeService;

    /**
     * Register a packaging barcode (manufacturer barcode).
     * POST /api/barcodes/register?barcode={barcode}&productUnitId={productUnitId}
     */
    @PostMapping("/register")
    public ResponseEntity<ProductBarcodeDTO> registerBarcode(
            @RequestParam String barcode,
            @RequestParam Long productUnitId) {
        ProductBarcodeDTO registered = barcodeService.registerBarcode(barcode, productUnitId);
        return new ResponseEntity<>(registered, HttpStatus.CREATED);
    }

    @GetMapping("/{barcode}")
    public ResponseEntity<ProductBarcodeDTO> getBarcode(@PathVariable String barcode) {
        ProductBarcodeDTO productBarcode = barcodeService.getBarcode(barcode);
        return ResponseEntity.ok(productBarcode);
    }
}
