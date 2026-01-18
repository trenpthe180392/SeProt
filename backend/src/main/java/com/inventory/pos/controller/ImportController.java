package com.inventory.pos.controller;

import com.inventory.pos.dto.ImportGoodsRequest;
import com.inventory.pos.dto.ImportGoodsResponse;
import com.inventory.pos.service.ImportService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for importing goods.
 * 
 * Flow:
 * 1. Scan packaging barcode
 * 2. System identifies product and unit
 * 3. User inputs quantity, import price, expiry date
 * 4. System creates batch and generates batch QR code
 */
@RestController
@RequestMapping("/api/imports")
@CrossOrigin(origins = "http://localhost:5173")
public class ImportController {
    @Autowired
    private ImportService importService;

    @PostMapping
    public ResponseEntity<ImportGoodsResponse> importGoods(@Valid @RequestBody ImportGoodsRequest request) {
        ImportGoodsResponse response = importService.importGoods(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
