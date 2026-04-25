package com.shop.repository;

import com.shop.entity.PointsAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PointsAdjustmentRepository extends JpaRepository<PointsAdjustment, Long> {
    List<PointsAdjustment> findByMemberIdOrderByCreatedAtDesc(Long memberId);
}
