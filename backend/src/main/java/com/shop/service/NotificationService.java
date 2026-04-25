package com.shop.service;

import com.shop.entity.*;
import com.shop.repository.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    
    public NotificationService(NotificationRepository notificationRepository,
                              ProductRepository productRepository,
                              OrderRepository orderRepository,
                              UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }
    
    public List<Notification> getCurrentUserNotifications(NotificationStatus status, NotificationType type) {
        User currentUser = getCurrentUser();
        
        Specification<Notification> spec = Specification.where((root, query, cb) ->
                cb.equal(root.get("user"), currentUser)
        );
        
        if (status != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }
        
        if (type != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("type"), type)
            );
        }
        
        return notificationRepository.findAll(spec, (root, query, cb) -> {
            query.orderBy(cb.desc(root.get("createdAt")));
            return query.getRestriction();
        });
    }
    
    public Notification getNotificationById(Long id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("通知不存在"));
    }
    
    public long getUnreadCount() {
        User currentUser = getCurrentUser();
        return notificationRepository.countByUserAndStatus(currentUser, NotificationStatus.UNREAD);
    }
    
    @Transactional
    public Notification markAsRead(Long id) {
        Notification notification = getNotificationById(id);
        notification.setStatus(NotificationStatus.READ);
        notification.setReadAt(LocalDateTime.now());
        return notificationRepository.save(notification);
    }
    
    @Transactional
    public void markAllAsRead() {
        User currentUser = getCurrentUser();
        List<Notification> unreadNotifications = notificationRepository.findByUserAndStatusOrderByCreatedAtDesc(
                currentUser, NotificationStatus.UNREAD
        );
        
        for (Notification notification : unreadNotifications) {
            notification.setStatus(NotificationStatus.READ);
            notification.setReadAt(LocalDateTime.now());
        }
        
        notificationRepository.saveAll(unreadNotifications);
    }
    
    @Transactional
    public Notification archiveNotification(Long id) {
        Notification notification = getNotificationById(id);
        notification.setStatus(NotificationStatus.ARCHIVED);
        return notificationRepository.save(notification);
    }
    
    @Transactional
    public void sendNotification(User user, NotificationType type, String title, String content, 
                                 Long relatedId, String relatedType, String link) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setStatus(NotificationStatus.UNREAD);
        notification.setRelatedId(relatedId);
        notification.setRelatedType(relatedType);
        notification.setLink(link);
        notification.setPriority(type == NotificationType.LOW_STOCK ? 1 : 0);
        
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void sendLowStockNotification(Product product) {
        List<User> admins = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN || u.getRole() == Role.MANAGER)
                .toList();
        
        String title = "库存预警：" + product.getName();
        String content = "商品 [" + product.getName() + "] 的库存为 " + product.getStock() + 
                        "，低于最小库存阈值 " + product.getMinStock() + "，请及时补货。";
        
        for (User admin : admins) {
            sendNotification(admin, NotificationType.LOW_STOCK, title, content, 
                    product.getId(), "PRODUCT", "/products/" + product.getId());
        }
    }
    
    @Transactional
    public void sendNewOrderNotification(Order order) {
        List<User> admins = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN || u.getRole() == Role.MANAGER)
                .toList();
        
        String title = "新订单提醒：" + order.getOrderNo();
        String content = "收到新订单，订单号：" + order.getOrderNo() + 
                        "，金额：" + order.getActualPaid() + " 元。";
        
        for (User admin : admins) {
            sendNotification(admin, NotificationType.NEW_ORDER, title, content, 
                    order.getId(), "ORDER", "/orders/" + order.getId());
        }
    }
    
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void checkLowStockProducts() {
        List<Product> lowStockProducts = productRepository.findByStatusAndStockLessThan(
                ProductStatus.ACTIVE, 10
        );
        
        for (Product product : lowStockProducts) {
            if (product.getMinStock() != null && product.getStock() <= product.getMinStock()) {
                sendLowStockNotification(product);
            }
        }
    }
    
    private User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            String username = ((UserDetails) principal).getUsername();
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
        }
        throw new RuntimeException("无法获取当前用户");
    }
}
