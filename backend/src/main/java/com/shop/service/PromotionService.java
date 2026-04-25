package com.shop.service;

import com.shop.dto.PromotionRequest;
import com.shop.entity.Product;
import com.shop.entity.Promotion;
import com.shop.entity.PromotionStatus;
import com.shop.entity.PromotionType;
import com.shop.entity.User;
import com.shop.repository.ProductRepository;
import com.shop.repository.PromotionRepository;
import com.shop.repository.UserRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PromotionService {
    
    private final PromotionRepository promotionRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    
    public PromotionService(PromotionRepository promotionRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository) {
        this.promotionRepository = promotionRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    
    public List<Promotion> getAllPromotions(String keyword, PromotionType type, PromotionStatus status) {
        Specification<Promotion> spec = buildSpecification(keyword, type, status);
        return promotionRepository.findAll(spec);
    }
    
    public org.springframework.data.domain.Page<Promotion> getAllPromotionsPageable(String keyword, PromotionType type, PromotionStatus status, org.springframework.data.domain.Pageable pageable) {
        Specification<Promotion> spec = buildSpecification(keyword, type, status);
        return promotionRepository.findAll(spec, pageable);
    }
    
    private Specification<Promotion> buildSpecification(String keyword, PromotionType type, PromotionStatus status) {
        Specification<Promotion> spec = Specification.where(null);
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.like(root.get("name"), "%" + keyword + "%")
            );
        }
        
        if (type != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("type"), type)
            );
        }
        
        if (status != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), status)
            );
        }
        
        return spec;
    }
    
    public Promotion getPromotionById(Long id) {
        return promotionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("促销活动不存在"));
    }
    
    @Transactional
    public Promotion createPromotion(PromotionRequest request) {
        User currentUser = getCurrentUser();
        
        Promotion promotion = new Promotion();
        promotion.setName(request.getName());
        promotion.setType(request.getType());
        promotion.setStatus(PromotionStatus.DRAFT);
        promotion.setStartTime(request.getStartTime());
        promotion.setEndTime(request.getEndTime());
        promotion.setMinAmount(request.getMinAmount());
        promotion.setDiscountAmount(request.getDiscountAmount());
        promotion.setDiscountPercentage(request.getDiscountPercentage());
        promotion.setSpecialPrice(request.getSpecialPrice());
        promotion.setMaxUses(request.getMaxUses());
        promotion.setUsedCount(0);
        promotion.setRemark(request.getRemark());
        promotion.setCreatedBy(currentUser);
        
        if (request.getProductIds() != null && !request.getProductIds().isEmpty()) {
            List<Product> products = productRepository.findAllById(request.getProductIds());
            promotion.setProducts(products);
        }
        
        return promotionRepository.save(promotion);
    }
    
    @Transactional
    public Promotion updatePromotion(Long id, PromotionRequest request) {
        Promotion promotion = getPromotionById(id);
        
        if (promotion.getStatus() != PromotionStatus.DRAFT) {
            throw new RuntimeException("只能编辑草稿状态的促销活动");
        }
        
        if (request.getName() != null) {
            promotion.setName(request.getName());
        }
        if (request.getType() != null) {
            promotion.setType(request.getType());
        }
        if (request.getStartTime() != null) {
            promotion.setStartTime(request.getStartTime());
        }
        if (request.getEndTime() != null) {
            promotion.setEndTime(request.getEndTime());
        }
        if (request.getMinAmount() != null) {
            promotion.setMinAmount(request.getMinAmount());
        }
        if (request.getDiscountAmount() != null) {
            promotion.setDiscountAmount(request.getDiscountAmount());
        }
        if (request.getDiscountPercentage() != null) {
            promotion.setDiscountPercentage(request.getDiscountPercentage());
        }
        if (request.getSpecialPrice() != null) {
            promotion.setSpecialPrice(request.getSpecialPrice());
        }
        if (request.getMaxUses() != null) {
            promotion.setMaxUses(request.getMaxUses());
        }
        if (request.getRemark() != null) {
            promotion.setRemark(request.getRemark());
        }
        
        if (request.getProductIds() != null) {
            List<Product> products = productRepository.findAllById(request.getProductIds());
            promotion.setProducts(products);
        }
        
        return promotionRepository.save(promotion);
    }
    
    @Transactional
    public Promotion activatePromotion(Long id) {
        Promotion promotion = getPromotionById(id);
        
        if (promotion.getStatus() != PromotionStatus.DRAFT) {
            throw new RuntimeException("只能激活草稿状态的促销活动");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (promotion.getStartTime() != null && promotion.getStartTime().isAfter(now)) {
            throw new RuntimeException("促销活动尚未到开始时间");
        }
        if (promotion.getEndTime() != null && promotion.getEndTime().isBefore(now)) {
            throw new RuntimeException("促销活动已过期");
        }
        
        promotion.setStatus(PromotionStatus.ACTIVE);
        return promotionRepository.save(promotion);
    }
    
    @Transactional
    public Promotion deactivatePromotion(Long id) {
        Promotion promotion = getPromotionById(id);
        
        if (promotion.getStatus() != PromotionStatus.ACTIVE) {
            throw new RuntimeException("只能停用进行中的促销活动");
        }
        
        promotion.setStatus(PromotionStatus.CANCELLED);
        return promotionRepository.save(promotion);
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
