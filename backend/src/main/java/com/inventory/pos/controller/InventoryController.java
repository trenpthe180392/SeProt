package com.inventory.pos.controller;

import com.inventory.pos.dto.InventoryByBatchDTO;
import com.inventory.pos.dto.InventoryByProductDTO;
import com.inventory.pos.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "http://localhost:5173")
public class InventoryController {
    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/by-product")
    public ResponseEntity<List<InventoryByProductDTO>> getInventoryByProduct() {
        List<InventoryByProductDTO> inventory = inventoryService.getInventoryByProduct();
        return ResponseEntity.ok(inventory);
    }

    @GetMapping("/by-batch")
    public ResponseEntity<List<InventoryByBatchDTO>> getInventoryByBatch() {
        List<InventoryByBatchDTO> inventory = inventoryService.getInventoryByBatch();
        return ResponseEntity.ok(inventory);
    }

    @GetMapping("/near-expiry")
    public ResponseEntity<List<InventoryByBatchDTO>> getNearExpiryBatches(
            @RequestParam(defaultValue = "30") Integer days) {
        List<InventoryByBatchDTO> batches = inventoryService.getNearExpiryBatches(days);
        return ResponseEntity.ok(batches);
    }
}
