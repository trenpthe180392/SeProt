package com.inventory.pos.repository;

import com.inventory.pos.entity.ProductUnit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductUnitRepository extends JpaRepository<ProductUnit, Long> {
    List<ProductUnit> findByProductId(Long productId);
    Optional<ProductUnit> findByProductIdAndUnitId(Long productId, Long unitId);
}
