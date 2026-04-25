package com.shop.service;

import com.shop.entity.Product;
import com.shop.entity.ProductStatus;
import com.shop.repository.OrderRepository;
import com.shop.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    
    public DashboardService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }
    
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime today = LocalDateTime.now();
        
        Long todayOrdersCount = orderRepository.countByCreatedAt(today);
        Double todaySales = orderRepository.sumActualPaidByCreatedAt(today);
        
        List<Product> lowStockProducts = productRepository.findByStatusAndStockLessThan(
                ProductStatus.ACTIVE, 10
        );
        
        stats.put("todayOrdersCount", todayOrdersCount != null ? todayOrdersCount : 0L);
        stats.put("todaySales", todaySales != null ? todaySales : 0.0);
        stats.put("lowStockProductsCount", lowStockProducts.size());
        stats.put("lowStockProducts", lowStockProducts);
        
        return stats;
    }
}
