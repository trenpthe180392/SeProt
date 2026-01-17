package com.inventory.pos.service;

import com.inventory.pos.dto.InventoryByBatchDTO;
import com.inventory.pos.dto.InventoryByProductDTO;
import com.inventory.pos.entity.Batch;
import com.inventory.pos.entity.BatchCode;
import com.inventory.pos.repository.BatchCodeRepository;
import com.inventory.pos.repository.BatchRepository;
import com.inventory.pos.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class InventoryService {
    @Autowired
    private BatchRepository batchRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private BatchCodeRepository batchCodeRepository;

    /**
     * Get current inventory aggregated by product.
     * Sums up all active batch quantities for each product.
     */
    public List<InventoryByProductDTO> getInventoryByProduct() {
        return productRepository.findAll().stream()
            .map(product -> {
                List<Batch> activeBatches = batchRepository.findByProductId(product.getId()).stream()
                    .filter(b -> b.getStatus() == Batch.BatchStatus.ACTIVE)
                    .collect(Collectors.toList());

                Integer totalQuantityBase = activeBatches.stream()
                    .mapToInt(Batch::getQuantityBase)
                    .sum();

                BigDecimal averageImportPrice = activeBatches.isEmpty() ? BigDecimal.ZERO :
                    activeBatches.stream()
                        .map(b -> b.getImportPricePerBase().multiply(BigDecimal.valueOf(b.getQuantityBase())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(totalQuantityBase), 2, RoundingMode.HALF_UP);

                InventoryByProductDTO dto = new InventoryByProductDTO();
                dto.setProductId(product.getId());
                dto.setProductName(product.getName());
                dto.setBaseUnitName(product.getBaseUnit().getName());
                dto.setTotalQuantityBase(totalQuantityBase);
                dto.setAverageImportPrice(averageImportPrice);
                dto.setActiveBatchCount(activeBatches.size());
                return dto;
            })
            .filter(dto -> dto.getTotalQuantityBase() > 0) // Only show products with inventory
            .collect(Collectors.toList());
    }

    /**
     * Get inventory by batch.
     * Shows all batches with their current status and quantities.
     */
    public List<InventoryByBatchDTO> getInventoryByBatch() {
        return batchRepository.findAll().stream()
            .map(batch -> {
                InventoryByBatchDTO dto = new InventoryByBatchDTO();
                dto.setBatchId(batch.getId());
                
                // Get batch QR code
                batchCodeRepository.findByBatchId(batch.getId())
                    .ifPresent(bc -> dto.setBatchQrCode(bc.getCode()));
                
                dto.setProductId(batch.getProduct().getId());
                dto.setProductName(batch.getProduct().getName());
                dto.setQuantityBase(batch.getQuantityBase());
                dto.setImportPricePerBase(batch.getImportPricePerBase());
                dto.setImportDate(batch.getImportDate());
                dto.setExpiryDate(batch.getExpiryDate());
                dto.setStatus(batch.getStatus().name());
                return dto;
            })
            .collect(Collectors.toList());
    }

    /**
     * Get batches near expiry (within specified days).
     */
    public List<InventoryByBatchDTO> getNearExpiryBatches(Integer days) {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(days);
        
        List<Batch> nearExpiryBatches = batchRepository.findNearExpiryBatches(today, futureDate);
        
        return nearExpiryBatches.stream()
            .map(batch -> {
                InventoryByBatchDTO dto = new InventoryByBatchDTO();
                dto.setBatchId(batch.getId());
                
                batchCodeRepository.findByBatchId(batch.getId())
                    .ifPresent(bc -> dto.setBatchQrCode(bc.getCode()));
                
                dto.setProductId(batch.getProduct().getId());
                dto.setProductName(batch.getProduct().getName());
                dto.setQuantityBase(batch.getQuantityBase());
                dto.setImportPricePerBase(batch.getImportPricePerBase());
                dto.setImportDate(batch.getImportDate());
                dto.setExpiryDate(batch.getExpiryDate());
                dto.setStatus(batch.getStatus().name());
                return dto;
            })
            .collect(Collectors.toList());
    }
}
