package com.shop.service;

import com.shop.dto.CouponRequest;
import com.shop.entity.Coupon;
import com.shop.entity.CouponStatus;
import com.shop.entity.Product;
import com.shop.entity.User;
import com.shop.repository.CouponRepository;
import com.shop.repository.ProductRepository;
import com.shop.repository.UserRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CouponService {
    
    private final CouponRepository couponRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    
    public CouponService(CouponRepository couponRepository,
                        ProductRepository productRepository,
                        UserRepository userRepository) {
        this.couponRepository = couponRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    
    public List<Coupon> getAllCoupons(String keyword, CouponStatus status) {
        Specification<Coupon> spec = buildSpecification(keyword, status);
        return couponRepository.findAll(spec);
    }
    
    public org.springframework.data.domain.Page<Coupon> getAllCouponsPageable(String keyword, CouponStatus status, org.springframework.data.domain.Pageable pageable) {
        Specification<Coupon> spec = buildSpecification(keyword, status);
        return couponRepository.findAll(spec, pageable);
    }
    
    private Specification<Coupon> buildSpecification(String keyword, CouponStatus status) {
        Specification<Coupon> spec = Specification.where(null);
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(root.get("name"), "%" + keyword + "%"),
                            cb.like(root.get("code"), "%" + keyword + "%")
                    )
            );
        }
        
        if (status != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }
        
        return spec;
    }
    
    public Coupon getCouponById(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("优惠券不存在"));
    }
    
    public Coupon getCouponByCode(String code) {
        return couponRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("优惠券不存在"));
    }
    
    @Transactional
    public Coupon createCoupon(CouponRequest request) {
        User currentUser = getCurrentUser();
        
        if (request.getCode() != null && couponRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("优惠券码已存在");
        }
        
        Coupon coupon = new Coupon();
        coupon.setName(request.getName());
        coupon.setCode(request.getCode() != null ? request.getCode() : generateCouponCode());
        coupon.setStatus(CouponStatus.AVAILABLE);
        coupon.setDiscountAmount(request.getDiscountAmount());
        coupon.setDiscountPercentage(request.getDiscountPercentage());
        coupon.setMinAmount(request.getMinAmount());
        coupon.setStartTime(request.getStartTime());
        coupon.setEndTime(request.getEndTime());
        coupon.setTotalQuantity(request.getTotalQuantity());
        coupon.setUsedQuantity(0);
        coupon.setPerUserLimit(request.getPerUserLimit());
        coupon.setRemark(request.getRemark());
        coupon.setCreatedBy(currentUser);
        
        if (request.getProductIds() != null && !request.getProductIds().isEmpty()) {
            List<Product> products = productRepository.findAllById(request.getProductIds());
            coupon.setProducts(products);
        }
        
        return couponRepository.save(coupon);
    }
    
    @Transactional
    public Coupon updateCoupon(Long id, CouponRequest request) {
        Coupon coupon = getCouponById(id);
        
        if (coupon.getStatus() != CouponStatus.AVAILABLE) {
            throw new RuntimeException("只能编辑可用状态的优惠券");
        }
        
        if (request.getName() != null) {
            coupon.setName(request.getName());
        }
        if (request.getDiscountAmount() != null) {
            coupon.setDiscountAmount(request.getDiscountAmount());
        }
        if (request.getDiscountPercentage() != null) {
            coupon.setDiscountPercentage(request.getDiscountPercentage());
        }
        if (request.getMinAmount() != null) {
            coupon.setMinAmount(request.getMinAmount());
        }
        if (request.getStartTime() != null) {
            coupon.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            coupon.setEndTime(request.getEndTime());
        }
        if (request.getTotalQuantity() != null) {
            coupon.setTotalQuantity(request.getTotalQuantity());
        }
        if (request.getPerUserLimit() != null) {
            coupon.setPerUserLimit(request.getPerUserLimit());
        }
        if (request.getRemark() != null) {
            coupon.setRemark(request.getRemark());
        }
        
        if (request.getProductIds() != null) {
            List<Product> products = productRepository.findAllById(request.getProductIds());
            coupon.setProducts(products);
        }
        
        return couponRepository.save(coupon);
    }
    
    @Transactional
    public Coupon deactivateCoupon(Long id) {
        Coupon coupon = getCouponById(id);
        
        if (coupon.getStatus() != CouponStatus.AVAILABLE) {
            throw new RuntimeException("只能停用可用状态的优惠券");
        }
        
        coupon.setStatus(CouponStatus.CANCELLED);
        return couponRepository.save(coupon);
    }
    
    @Transactional
    public void useCoupon(Coupon coupon, User user) {
        if (coupon.getStatus() != CouponStatus.AVAILABLE) {
            throw new RuntimeException("优惠券不可用");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (coupon.getStartTime() != null && coupon.getStartTime().isAfter(now)) {
            throw new RuntimeException("优惠券尚未生效");
        }
        if (coupon.getEndTime() != null && coupon.getEndTime().isBefore(now)) {
            coupon.setStatus(CouponStatus.EXPIRED);
            couponRepository.save(coupon);
            throw new RuntimeException("优惠券已过期");
        }
        
        if (coupon.getTotalQuantity() != null && coupon.getUsedQuantity() >= coupon.getTotalQuantity()) {
            throw new RuntimeException("优惠券已被领完");
        }
        
        coupon.setStatus(CouponStatus.USED);
        coupon.setUsedBy(user);
        coupon.setUsedAt(now);
        coupon.setUsedQuantity(coupon.getUsedQuantity() + 1);
        couponRepository.save(coupon);
    }
    
    private String generateCouponCode() {
        String code;
        do {
            code = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        } while (couponRepository.existsByCode(code));
        return code;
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
