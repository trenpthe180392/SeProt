package com.inventory.pos.controller;

import com.inventory.pos.dto.SaleResponse;
import com.inventory.pos.dto.SellGoodsRequest;
import com.inventory.pos.service.SaleService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for selling goods.
 * 
 * CRITICAL: Selling MUST be done by scanning the Batch QR Code.
 * This ensures exact batch identification and accurate inventory deduction.
 */
@RestController
@RequestMapping("/api/sales")
@CrossOrigin(origins = "http://localhost:5173")
public class SaleController {
    @Autowired
    private SaleService saleService;

    @PostMapping("/sell")
    public ResponseEntity<SaleResponse> sellGoods(@Valid @RequestBody SellGoodsRequest request) {
        SaleResponse response = saleService.sellGoods(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{saleId}")
    public ResponseEntity<SaleResponse> getSale(@PathVariable Long saleId) {
        SaleResponse sale = saleService.getSale(saleId);
        return ResponseEntity.ok(sale);
    }
}
