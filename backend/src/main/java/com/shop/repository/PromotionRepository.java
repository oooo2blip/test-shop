package com.shop.repository;

import com.shop.entity.Promotion;
import com.shop.entity.PromotionStatus;
import com.shop.entity.PromotionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long>, JpaSpecificationExecutor<Promotion> {
    List<Promotion> findByStatus(PromotionStatus status);
    List<Promotion> findByType(PromotionType type);
    List<Promotion> findByStatusAndType(PromotionStatus status, PromotionType type);
}
