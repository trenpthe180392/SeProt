package com.inventory.pos.service;

import com.inventory.pos.dto.ImportGoodsRequest;
import com.inventory.pos.dto.ImportGoodsResponse;
import com.inventory.pos.entity.Batch;
import com.inventory.pos.entity.BatchCode;
import com.inventory.pos.entity.Product;
import com.inventory.pos.entity.ProductBarcode;
import com.inventory.pos.exception.BusinessException;
import com.inventory.pos.repository.BatchCodeRepository;
import com.inventory.pos.repository.BatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Service for importing goods and creating batches.
 * 
 * CRITICAL FLOW:
 * 1. Scan packaging barcode
 * 2. Identify product and unit
 * 3. Convert quantity to base units
 * 4. Create batch
 * 5. Generate unique batch QR code
 * 6. Return QR code for printing/attachment
 */
@Service
@Transactional
public class ImportService {
    @Autowired
    private BarcodeService barcodeService;
    
    @Autowired
    private BatchRepository batchRepository;
    
    @Autowired
    private BatchCodeRepository batchCodeRepository;

    /**
     * Import goods by scanning packaging barcode.
     * Creates a new batch and generates a batch QR code.
     */
    public ImportGoodsResponse importGoods(ImportGoodsRequest request) {
        // Step 1: Find product barcode
        ProductBarcode productBarcode = barcodeService.getBarcodeEntity(request.getBarcode());
        Product product = productBarcode.getProductUnit().getProduct();
        Integer ratioToBase = productBarcode.getProductUnit().getRatioToBase();

        // Step 2: Validate quantity
        if (request.getQuantity() <= 0) {
            throw new BusinessException("Quantity must be greater than 0");
        }

        // Step 3: Validate expiry date (if provided)
        if (request.getExpiryDate() != null && request.getExpiryDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Expiry date cannot be in the past");
        }

        // Step 4: Convert quantity to base units
        // quantity_base = quantity * ratio_to_base
        Integer quantityBase = request.getQuantity() * ratioToBase;

        // Step 5: Create batch
        Batch batch = new Batch(
            product,
            quantityBase,
            request.getImportPricePerBase(),
            request.getExpiryDate()
        );
        batch = batchRepository.save(batch);

        // Step 6: Generate unique batch QR code
        // Using UUID for uniqueness, but can be customized (e.g., BATCH-{id}-{timestamp})
        String batchQrCode = generateBatchQrCode(batch.getId());
        
        BatchCode batchCode = new BatchCode(batchQrCode, batch);
        batchCodeRepository.save(batchCode);

        // Step 7: Return response with batch QR code
        ImportGoodsResponse response = new ImportGoodsResponse();
        response.setBatchId(batch.getId());
        response.setProductId(product.getId());
        response.setProductName(product.getName());
        response.setQuantityBase(quantityBase);
        response.setImportPricePerBase(batch.getImportPricePerBase());
        response.setImportDate(batch.getImportDate());
        response.setExpiryDate(batch.getExpiryDate());
        response.setBatchQrCode(batchQrCode);

        return response;
    }

    /**
     * Generate a unique batch QR code.
     * Format: BATCH-{UUID}
     * This code will be printed and attached to physical goods.
     */
    private String generateBatchQrCode(Long batchId) {
        // Using UUID for uniqueness, prefixed with BATCH- for identification
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        return "BATCH-" + batchId + "-" + uuid;
    }
}
