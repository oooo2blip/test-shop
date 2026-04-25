package com.shop.repository;

import com.shop.entity.PurchaseOrder;
import com.shop.entity.PurchaseOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long>, JpaSpecificationExecutor<PurchaseOrder> {
    List<PurchaseOrder> findByStatus(PurchaseOrderStatus status);
    Optional<PurchaseOrder> findByOrderNo(String orderNo);
}
