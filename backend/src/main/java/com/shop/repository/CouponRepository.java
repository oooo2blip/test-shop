package com.shop.repository;

import com.shop.entity.Coupon;
import com.shop.entity.CouponStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long>, JpaSpecificationExecutor<Coupon> {
    List<Coupon> findByStatus(CouponStatus status);
    Optional<Coupon> findByCode(String code);
    boolean existsByCode(String code);
}
