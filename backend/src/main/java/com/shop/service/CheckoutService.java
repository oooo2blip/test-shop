package com.shop.service;

import com.shop.dto.CheckoutRequest;
import com.shop.dto.OrderItemRequest;
import com.shop.entity.*;
import com.shop.repository.*;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class CheckoutService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final MemberRepository memberRepository;
    private final UserRepository userRepository;
    private final PointsAdjustmentRepository pointsAdjustmentRepository;
    private final ApplicationEventPublisher eventPublisher;
    
    private static final BigDecimal POINTS_RATE = new BigDecimal("0.01");
    private static final int POINTS_PER_YUAN = 1;
    
    public CheckoutService(OrderRepository orderRepository,
                           ProductRepository productRepository,
                           MemberRepository memberRepository,
                           UserRepository userRepository,
                           PointsAdjustmentRepository pointsAdjustmentRepository,
                           ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.pointsAdjustmentRepository = pointsAdjustmentRepository;
        this.eventPublisher = eventPublisher;
    }
    
    @Transactional
    public Order checkout(CheckoutRequest request) {
        User currentUser = getCurrentUser();
        
        Member member = null;
        if (request.getMemberId() != null) {
            member = memberRepository.findById(request.getMemberId())
                    .orElseThrow(() -> new RuntimeException("会员不存在"));
        } else if (request.getMemberPhone() != null && !request.getMemberPhone().isEmpty()) {
            member = memberRepository.findByPhone(request.getMemberPhone())
                    .orElseThrow(() -> new RuntimeException("会员不存在"));
        }
        
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUser(currentUser);
        order.setMember(member);
        order.setPaymentMethod(request.getPaymentMethod());
        order.setRemark(request.getRemark());
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (OrderItemRequest itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new RuntimeException("商品不存在"));
            
            if (product.getStatus() != ProductStatus.ACTIVE) {
                throw new RuntimeException("商品已下架：" + product.getName());
            }
            
            if (product.getStock() < itemReq.getQuantity()) {
                throw new RuntimeException("商品库存不足：" + product.getName());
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
        
        BigDecimal discountAmount = request.getDiscountAmount() != null ? request.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal pointsDiscount = BigDecimal.ZERO;
        
        if (member != null && request.getPointsUsed() != null && request.getPointsUsed() > 0) {
            if (request.getPointsUsed() > member.getPoints()) {
                throw new RuntimeException("积分不足");
            }
            pointsDiscount = BigDecimal.valueOf(request.getPointsUsed()).multiply(POINTS_RATE);
            discountAmount = discountAmount.add(pointsDiscount);
            
            member.setPoints(member.getPoints() - request.getPointsUsed());
            memberRepository.save(member);
            
            PointsAdjustment pointsAdjustment = new PointsAdjustment();
            pointsAdjustment.setMember(member);
            pointsAdjustment.setUser(currentUser);
            pointsAdjustment.setPoints(-request.getPointsUsed());
            pointsAdjustment.setReason("消费抵扣");
            pointsAdjustment.setOrder(order);
            pointsAdjustmentRepository.save(pointsAdjustment);
        }
        
        order.setDiscountAmount(discountAmount);
        order.setPayableAmount(totalAmount.subtract(discountAmount).max(BigDecimal.ZERO));
        order.setActualPaid(order.getPayableAmount());
        order.setStatus(OrderStatus.PAID);
        
        Order savedOrder = orderRepository.save(order);
        
        if (member != null) {
            int earnedPoints = order.getActualPaid().intValue() * POINTS_PER_YUAN;
            if (earnedPoints > 0) {
                member.setPoints(member.getPoints() + earnedPoints);
                memberRepository.save(member);
                
                PointsAdjustment pointsAdjustment = new PointsAdjustment();
                pointsAdjustment.setMember(member);
                pointsAdjustment.setUser(currentUser);
                pointsAdjustment.setPoints(earnedPoints);
                pointsAdjustment.setReason("消费获得积分");
                pointsAdjustment.setOrder(savedOrder);
                pointsAdjustmentRepository.save(pointsAdjustment);
            }
        }
        
        eventPublisher.publishEvent(new OrderCompletedEvent(savedOrder));
        
        return savedOrder;
    }
    
    public Product getProductByBarcode(String barcode) {
        return productRepository.findByBarcode(barcode)
                .orElseThrow(() -> new RuntimeException("未找到条码为 [" + barcode + "] 的商品"));
    }
    
    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String uuid = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return "POS" + timestamp + uuid;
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
