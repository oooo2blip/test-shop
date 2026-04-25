package com.shop.repository;

import com.shop.entity.Notification;
import com.shop.entity.NotificationStatus;
import com.shop.entity.NotificationType;
import com.shop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>, JpaSpecificationExecutor<Notification> {
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    List<Notification> findByUserAndStatusOrderByCreatedAtDesc(User user, NotificationStatus status);
    List<Notification> findByUserAndTypeOrderByCreatedAtDesc(User user, NotificationType type);
    long countByUserAndStatus(User user, NotificationStatus status);
}
