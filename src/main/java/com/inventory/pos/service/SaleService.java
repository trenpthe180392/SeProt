package com.inventory.pos.service;

import com.inventory.pos.dto.SaleDetailResponse;
import com.inventory.pos.dto.SaleResponse;
import com.inventory.pos.dto.SellGoodsRequest;
import com.inventory.pos.entity.Batch;
import com.inventory.pos.entity.BatchCode;
import com.inventory.pos.entity.Product;
import com.inventory.pos.entity.ProductUnit;
import com.inventory.pos.entity.Sale;
import com.inventory.pos.entity.SaleDetail;
import com.inventory.pos.exception.BusinessException;
import com.inventory.pos.exception.ResourceNotFoundException;
import com.inventory.pos.repository.BatchCodeRepository;
import com.inventory.pos.repository.BatchRepository;
import com.inventory.pos.repository.ProductUnitRepository;
import com.inventory.pos.repository.SaleDetailRepository;
import com.inventory.pos.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service for selling goods.
 * 
 * CRITICAL: Selling MUST be done by scanning the Batch QR Code.
 * This ensures:
 * - Exact batch identification
 * - Accurate inventory deduction from the correct batch
 * - Full traceability (sale → batch → import)
 * 
 * FEFO is NOT automatically applied - batch selection is determined by
 * physical goods chosen by customer from shelf.
 */
@Service
@Transactional
public class SaleService {
    @Autowired
    private BatchCodeRepository batchCodeRepository;
    
    @Autowired
    private BatchRepository batchRepository;
    
    @Autowired
    private ProductUnitRepository productUnitRepository;
    
    @Autowired
    private SaleRepository saleRepository;
    
    @Autowired
    private SaleDetailRepository saleDetailRepository;

    /**
     * Sell goods by scanning batch QR code.
     * Deducts quantity from the exact batch identified by the QR code.
     */
    public SaleResponse sellGoods(SellGoodsRequest request) {
        // Step 1: Find batch by QR code
        BatchCode batchCode = batchCodeRepository.findByCode(request.getBatchQrCode())
            .orElseThrow(() -> new ResourceNotFoundException("Batch QR code not found: " + request.getBatchQrCode()));

        Batch batch = batchCode.getBatch();
        Product product = batch.getProduct();

        // Step 2: Validate batch status
        if (batch.getStatus() != Batch.BatchStatus.ACTIVE) {
            throw new BusinessException("Batch is not active. Status: " + batch.getStatus());
        }

        // Step 3: Validate batch is not expired
        if (batch.getExpiryDate() != null && batch.getExpiryDate().isBefore(java.time.LocalDate.now())) {
            // Update batch status to EXPIRED
            batch.setStatus(Batch.BatchStatus.EXPIRED);
            batchRepository.save(batch);
            throw new BusinessException("Batch has expired. Expiry date: " + batch.getExpiryDate());
        }

        // Step 4: Convert quantity to base units if unit is provided
        Integer quantityBase;
        if (request.getUnitId() != null) {
            // Find product unit to get ratio
            ProductUnit productUnit = productUnitRepository.findByProductIdAndUnitId(
                product.getId(), request.getUnitId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "ProductUnit not found for product " + product.getId() + " and unit " + request.getUnitId()));
            
            quantityBase = request.getQuantity() * productUnit.getRatioToBase();
        } else {
            // Quantity is already in base units
            quantityBase = request.getQuantity();
        }

        // Step 5: Validate batch has sufficient quantity
        if (batch.getQuantityBase() < quantityBase) {
            throw new BusinessException(
                String.format("Insufficient quantity. Available: %d, Requested: %d", 
                    batch.getQuantityBase(), quantityBase));
        }

        // Step 6: Deduct quantity from batch
        batch.setQuantityBase(batch.getQuantityBase() - quantityBase);
        
        // Step 7: Update batch status if empty
        if (batch.getQuantityBase() == 0) {
            batch.setStatus(Batch.BatchStatus.EMPTY);
        }
        
        batch = batchRepository.save(batch);

        // Step 8: Create sale record
        BigDecimal pricePerBase = product.getExportPricePerBase();
        BigDecimal subtotal = pricePerBase.multiply(BigDecimal.valueOf(quantityBase));
        
        Sale sale = new Sale(LocalDateTime.now(), subtotal);
        sale = saleRepository.save(sale);

        // Step 9: Create sale detail with batch reference
        SaleDetail saleDetail = new SaleDetail(
            sale,
            product,
            batch,
            quantityBase,
            pricePerBase,
            subtotal
        );
        saleDetail = saleDetailRepository.save(saleDetail);

        // Step 10: Build response
        SaleResponse response = new SaleResponse();
        response.setSaleId(sale.getId());
        response.setSaleDate(sale.getSaleDate());
        response.setTotalAmount(sale.getTotalAmount());
        
        List<SaleDetailResponse> details = new ArrayList<>();
        SaleDetailResponse detailResponse = new SaleDetailResponse();
        detailResponse.setSaleDetailId(saleDetail.getId());
        detailResponse.setProductId(product.getId());
        detailResponse.setProductName(product.getName());
        detailResponse.setBatchId(batch.getId());
        detailResponse.setQuantityBase(quantityBase);
        detailResponse.setPricePerBase(pricePerBase);
        detailResponse.setSubtotal(subtotal);
        details.add(detailResponse);
        
        response.setDetails(details);

        return response;
    }

    public SaleResponse getSale(Long saleId) {
        Sale sale = saleRepository.findById(saleId)
            .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + saleId));
        
        List<SaleDetail> saleDetails = saleDetailRepository.findBySaleId(saleId);
        
        SaleResponse response = new SaleResponse();
        response.setSaleId(sale.getId());
        response.setSaleDate(sale.getSaleDate());
        response.setTotalAmount(sale.getTotalAmount());
        
        List<SaleDetailResponse> details = saleDetails.stream()
            .map(this::toDetailDTO)
            .toList();
        response.setDetails(details);
        
        return response;
    }

    private SaleDetailResponse toDetailDTO(SaleDetail saleDetail) {
        SaleDetailResponse dto = new SaleDetailResponse();
        dto.setSaleDetailId(saleDetail.getId());
        dto.setProductId(saleDetail.getProduct().getId());
        dto.setProductName(saleDetail.getProduct().getName());
        dto.setBatchId(saleDetail.getBatch().getId());
        dto.setQuantityBase(saleDetail.getQuantityBase());
        dto.setPricePerBase(saleDetail.getPricePerBase());
        dto.setSubtotal(saleDetail.getSubtotal());
        return dto;
    }
}
