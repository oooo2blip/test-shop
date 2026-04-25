package com.shop.service;

import com.shop.dto.StockAdjustmentRequest;
import com.shop.entity.*;
import com.shop.repository.ProductRepository;
import com.shop.repository.StockAdjustmentRepository;
import com.shop.repository.UserRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.math.BigDecimal;
import java.util.List;

@Service
public class InventoryService {
    
    private final ProductRepository productRepository;
    private final StockAdjustmentRepository stockAdjustmentRepository;
    private final UserRepository userRepository;
    
    public InventoryService(ProductRepository productRepository,
                            StockAdjustmentRepository stockAdjustmentRepository,
                            UserRepository userRepository) {
        this.productRepository = productRepository;
        this.stockAdjustmentRepository = stockAdjustmentRepository;
        this.userRepository = userRepository;
    }
    
    public List<Product> getAllInventory(String keyword, Long categoryId, Boolean lowStockOnly) {
        Specification<Product> spec = buildSpecification(keyword, categoryId, lowStockOnly);
        return productRepository.findAll(spec);
    }
    
    public org.springframework.data.domain.Page<Product> getAllInventoryPageable(String keyword, Long categoryId, Boolean lowStockOnly, org.springframework.data.domain.Pageable pageable) {
        Specification<Product> spec = buildSpecification(keyword, categoryId, lowStockOnly);
        return productRepository.findAll(spec, pageable);
    }
    
    private Specification<Product> buildSpecification(String keyword, Long categoryId, Boolean lowStockOnly) {
        Specification<Product> spec = Specification.where(null);
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(root.get("name"), "%" + keyword + "%"),
                            cb.like(root.get("description"), "%" + keyword + "%")
                    )
            );
        }
        
        if (categoryId != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("category").get("id"), categoryId)
            );
        }
        
        if (lowStockOnly != null && lowStockOnly) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThan(root.get("stock"), root.get("minStock")));
        }
        
        return spec;
    }
    
    public List<Product> getLowStockProducts() {
        return productRepository.findAll((root, query, cb) ->
                cb.lessThan(root.get("stock"), root.get("minStock"))
        );
    }
    
    public List<StockAdjustment> getAdjustmentHistory(Long productId) {
        if (productId != null) {
            return stockAdjustmentRepository.findByProductIdOrderByCreatedAtDesc(productId);
        }
        return stockAdjustmentRepository.findAll((root, query, cb) ->
                query.orderBy(cb.desc(root.get("createdAt"))).getResultList();
    }
    
    @Transactional
    public StockAdjustment createAdjustment(StockAdjustmentRequest request) {
        User currentUser = getCurrentUser();
        
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("商品不存在"));
        
        int newStock = calculateNewStock(product.getStock(), request.getType(), request.getQuantity());
        if (newStock < 0) {
            throw new RuntimeException("库存不足");
        }
        
        product.setStock(newStock);
        productRepository.save(product);
        
        StockAdjustment adjustment = new StockAdjustment();
        adjustment.setProduct(product);
        adjustment.setUser(currentUser);
        adjustment.setType(request.getType());
        adjustment.setQuantity(request.getQuantity());
        adjustment.setRemark(request.getRemark());
        
        if (product.getPurchasePrice() != null) {
            adjustment.setUnitPrice(product.getPurchasePrice());
            adjustment.setTotalAmount(product.getPurchasePrice().multiply(BigDecimal.valueOf(request.getQuantity())));
        }
        
        return stockAdjustmentRepository.save(adjustment);
    }
    
    private int calculateNewStock(int currentStock, StockAdjustmentType type, int quantity) {
        return switch (type) {
            case IN, PROFIT -> currentStock + quantity;
            case OUT, LOSS -> currentStock - quantity;
        };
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
