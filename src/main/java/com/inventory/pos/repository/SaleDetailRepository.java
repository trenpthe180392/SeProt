package com.inventory.pos.repository;

import com.inventory.pos.entity.SaleDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SaleDetailRepository extends JpaRepository<SaleDetail, Long> {
    List<SaleDetail> findBySaleId(Long saleId);
    List<SaleDetail> findByBatchId(Long batchId);
    
    @Query("SELECT SUM(sd.subtotal) FROM SaleDetail sd WHERE sd.sale.saleDate BETWEEN :startDate AND :endDate")
    Optional<BigDecimal> calculateTotalRevenue(@Param("startDate") LocalDateTime startDate, 
                                               @Param("endDate") LocalDateTime endDate);
}
