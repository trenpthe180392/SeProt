package com.inventory.pos.repository;

import com.inventory.pos.entity.BatchCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BatchCodeRepository extends JpaRepository<BatchCode, Long> {
    Optional<BatchCode> findByCode(String code);
    Optional<BatchCode> findByBatchId(Long batchId);
}
