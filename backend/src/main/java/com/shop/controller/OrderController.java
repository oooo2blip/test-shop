package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.common.PageResult;
import com.shop.dto.OrderRequest;
import com.shop.entity.Order;
import com.shop.entity.OrderStatus;
import com.shop.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @GetMapping
    public ApiResponse<PageResult<Order>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        OrderStatus orderStatus = status != null && !status.isEmpty() ? OrderStatus.valueOf(status.toUpperCase()) : null;
        
        Sort sortOrder = direction.equalsIgnoreCase("asc") 
            ? Sort.by(sort).ascending() 
            : Sort.by(sort).descending();
        
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        
        Page<Order> orderPage = orderService.getAllOrdersPageable(orderStatus, keyword, pageable);
        
        return ApiResponse.success(PageResult.of(orderPage));
    }
    
    @GetMapping("/all")
    public ApiResponse<List<Order>> getAllOrdersWithoutPagination(
            @RequestParam(required = false) String status) {
        
        OrderStatus orderStatus = status != null ? OrderStatus.valueOf(status.toUpperCase()) : null;
        List<Order> orders = orderService.getAllOrders(orderStatus);
        return ApiResponse.success(orders);
    }
    
    @GetMapping("/my")
    public ApiResponse<PageResult<Order>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orderPage = orderService.getMyOrdersPageable(pageable);
        return ApiResponse.success(PageResult.of(orderPage));
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return ApiResponse.success(order);
    }
    
    @PostMapping("/create")
    public ApiResponse<Order> createOrder(@Valid @RequestBody OrderRequest request) {
        Order order = orderService.createOrder(request);
        return ApiResponse.success("订单创建成功", order);
    }
    
    @PutMapping("/{id}/status")
    public ApiResponse<Order> updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());
        Order updated = orderService.updateOrderStatus(id, newStatus);
        return ApiResponse.success("订单状态更新成功", updated);
    }
    
    @PutMapping("/{id}/pay")
    public ApiResponse<Order> payOrder(@PathVariable Long id) {
        Order updated = orderService.payOrder(id);
        return ApiResponse.success("订单付款成功", updated);
    }
    
    @PutMapping("/{id}/cancel")
    public ApiResponse<Order> cancelOrder(@PathVariable Long id) {
        Order updated = orderService.cancelOrder(id);
        return ApiResponse.success("订单取消成功", updated);
    }
    
    @PostMapping("/{id}/refund")
    public ApiResponse<Order> refundOrder(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        
        @SuppressWarnings("unchecked")
        List<Long> itemIds = (List<Long>) request.get("itemIds");
        String reason = (String) request.getOrDefault("reason", "");
        
        Order updated = orderService.refundOrder(id, itemIds, reason);
        return ApiResponse.success("退款成功", updated);
    }
}
