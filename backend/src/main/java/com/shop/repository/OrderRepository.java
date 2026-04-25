package com.shop.repository;

import com.shop.entity.Order;
import com.shop.entity.OrderStatus;
import com.shop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {
    List<Order> findByStatus(OrderStatus status);
    List<Order> findByUser(User user);
    List<Order> findByStatusAndCreatedAtBetween(OrderStatus status, LocalDateTime start, LocalDateTime end);
    List<Order> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE DATE(o.createdAt) = DATE(:date)")
    Long countByCreatedAt(LocalDateTime date);
    
    @Query("SELECT COALESCE(SUM(o.actualPaid), 0) FROM Order o WHERE DATE(o.createdAt) = DATE(:date)")
    Double sumActualPaidByCreatedAt(LocalDateTime date);
}
