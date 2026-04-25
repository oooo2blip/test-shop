package com.shop.repository;

import com.shop.entity.StockAdjustment;
import com.shop.entity.StockAdjustmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockAdjustmentRepository extends JpaRepository<StockAdjustment, Long>, JpaSpecificationExecutor<StockAdjustment> {
    List<StockAdjustment> findByProductIdOrderByCreatedAtDesc(Long productId);
    List<StockAdjustment> findByType(StockAdjustmentType type);
    List<StockAdjustment> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime start, LocalDateTime end);
}
