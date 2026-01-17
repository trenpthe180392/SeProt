package com.inventory.pos.service;

import com.inventory.pos.dto.ReportDTO;
import com.inventory.pos.repository.BatchRepository;
import com.inventory.pos.repository.SaleDetailRepository;
import com.inventory.pos.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {
    @Autowired
    private SaleRepository saleRepository;
    
    @Autowired
    private SaleDetailRepository saleDetailRepository;
    
    @Autowired
    private BatchRepository batchRepository;

    /**
     * Get revenue and import value report for a date range.
     */
    public ReportDTO getRevenueReport(LocalDateTime startDate, LocalDateTime endDate) {
        // Calculate total revenue from sales
        BigDecimal totalRevenue = saleDetailRepository.calculateTotalRevenue(startDate, endDate)
            .orElse(BigDecimal.ZERO);

        // Calculate total import value (sum of all batch import values in date range)
        // Note: This is a simplified calculation. In a real system, you might want to track
        // import transactions separately for more accurate reporting.
        List<com.inventory.pos.entity.Batch> batchesInRange = batchRepository.findAll().stream()
            .filter(batch -> {
                LocalDateTime importDate = batch.getImportDate();
                return !importDate.isBefore(startDate) && !importDate.isAfter(endDate);
            })
            .toList();

        BigDecimal totalImportValue = batchesInRange.stream()
            .map(batch -> batch.getImportPricePerBase()
                .multiply(BigDecimal.valueOf(batch.getQuantityBase())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Count total sales
        long totalSalesCount = saleRepository.findAll().stream()
            .filter(sale -> {
                LocalDateTime saleDate = sale.getSaleDate();
                return !saleDate.isBefore(startDate) && !saleDate.isAfter(endDate);
            })
            .count();

        // Count total items sold
        long totalItemsSold = saleDetailRepository.findAll().stream()
            .filter(detail -> {
                LocalDateTime saleDate = detail.getSale().getSaleDate();
                return !saleDate.isBefore(startDate) && !saleDate.isAfter(endDate);
            })
            .count();

        ReportDTO report = new ReportDTO();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setTotalRevenue(totalRevenue);
        report.setTotalImportValue(totalImportValue);
        report.setTotalSalesCount(totalSalesCount);
        report.setTotalItemsSold(totalItemsSold);

        return report;
    }
}
