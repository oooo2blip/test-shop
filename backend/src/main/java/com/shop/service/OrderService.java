package com.shop.service;

import com.shop.dto.OrderItemRequest;
import com.shop.dto.OrderRequest;
import com.shop.entity.*;
import com.shop.repository.OrderRepository;
import com.shop.repository.ProductRepository;
import com.shop.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    
    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    
    @Transactional
    public Order createOrder(OrderRequest request) {
        User currentUser = getCurrentUser();
        
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUser(currentUser);
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));
            
            if (product.getStatus() != ProductStatus.ACTIVE) {
                throw new RuntimeException("商品已下架");
            }
            
            if (product.getStock() < itemReq.getQuantity()) {
                throw new RuntimeException("商品库存不足");
            }
            
            BigDecimal unitPrice = product.getPrice();
            BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(totalPrice);
            
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setTotalPrice(totalPrice);
            
            order.addItem(orderItem);
            
            product.setStock(product.getStock() - itemReq.getQuantity());
            productRepository.save(product);
        }
        
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayableAmount(totalAmount);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setRemark(request.getRemark());
        
        return orderRepository.save(order);
    }
    
    public List<Order> getAllOrders(OrderStatus status) {
        if (status != null) {
            return orderRepository.findByStatus(status);
        }
        return orderRepository.findAll();
    }
    
    public Page<Order> getAllOrdersPageable(OrderStatus status, String keyword, Pageable pageable) {
        Specification<Order> spec = Specification.where(null);
        
        if (status != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.like(root.get("orderNo"), "%" + keyword.toUpperCase() + "%")
            );
        }
        
        return orderRepository.findAll(spec, pageable);
    }
    
    public List<Order> getMyOrders() {
        User currentUser = getCurrentUser();
        return orderRepository.findByUser(currentUser);
    }
    
    public Page<Order> getMyOrdersPageable(Pageable pageable) {
        User currentUser = getCurrentUser();
        Specification<Order> spec = Specification.where((root, query, cb) ->
                cb.equal(root.get("user"), currentUser)
        );
        return orderRepository.findAll(spec, pageable);
    }
    
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
    }
    
    @Transactional
    public Order updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = getOrderById(id);
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order payOrder(Long id) {
        Order order = getOrderById(id);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("订单状态不正确");
        }
        order.setStatus(OrderStatus.PAID);
        order.setActualPaid(order.getPayableAmount());
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order cancelOrder(Long id) {
        Order order = getOrderById(id);
        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new RuntimeException("已完成的订单无法取消");
        }
        
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product);
        }
        
        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }
    
    @Transactional
    public Order refundOrder(Long id, List<Long> itemIds, String reason) {
        Order order = getOrderById(id);
        
        if (order.getStatus() != OrderStatus.PAID && order.getStatus() != OrderStatus.COMPLETED) {
            throw new RuntimeException("只有已付款或已完成的订单才能退款");
        }
        
        if (itemIds == null || itemIds.isEmpty()) {
            throw new RuntimeException("请选择要退款的商品");
        }
        
        BigDecimal refundAmount = BigDecimal.ZERO;
        
        for (OrderItem item : order.getItems()) {
            if (itemIds.contains(item.getId())) {
                refundAmount = refundAmount.add(item.getTotalPrice());
                
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }
        
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("退款金额不能为零");
        }
        
        boolean allItemsRefunded = itemIds.size() == order.getItems().size();
        if (allItemsRefunded) {
            order.setStatus(OrderStatus.REFUNDED);
        } else {
            order.setStatus(OrderStatus.PARTIALLY_REFUNDED);
        }
        
        return orderRepository.save(order);
    }
    
    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String uuid = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "ORD" + timestamp + uuid;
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
