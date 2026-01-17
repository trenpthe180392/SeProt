package com.inventory.pos.repository;

import com.inventory.pos.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Long> {
    List<Batch> findByProductId(Long productId);
    List<Batch> findByStatus(Batch.BatchStatus status);
    
    @Query("SELECT b FROM Batch b WHERE b.status = 'ACTIVE' AND b.expiryDate IS NOT NULL AND b.expiryDate <= :date")
    List<Batch> findActiveBatchesExpiringByDate(@Param("date") LocalDate date);
    
    @Query("SELECT b FROM Batch b WHERE b.status = 'ACTIVE' AND b.expiryDate IS NOT NULL AND b.expiryDate BETWEEN :today AND :futureDate")
    List<Batch> findNearExpiryBatches(@Param("today") LocalDate today, @Param("futureDate") LocalDate futureDate);
}
