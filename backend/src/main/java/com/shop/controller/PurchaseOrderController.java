package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.common.PageResult;
import com.shop.dto.PurchaseOrderReceiveRequest;
import com.shop.dto.PurchaseOrderRequest;
import com.shop.entity.PurchaseOrder;
import com.shop.entity.PurchaseOrderStatus;
import com.shop.service.PurchaseOrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {
    
    private final PurchaseOrderService purchaseOrderService;
    
    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }
    
    @GetMapping
    public ApiResponse<PageResult<PurchaseOrder>> getAllPurchaseOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PurchaseOrderStatus status,
            @RequestParam(required = false) Long supplierId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sortOrder = direction.equalsIgnoreCase("asc") 
            ? Sort.by(sort).ascending() 
            : Sort.by(sort).descending();
        
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        
        Page<PurchaseOrder> purchaseOrderPage = purchaseOrderService.getAllPurchaseOrdersPageable(keyword, status, supplierId, pageable);
        
        return ApiResponse.success(PageResult.of(purchaseOrderPage));
    }
    
    @GetMapping("/all")
    public ApiResponse<List<PurchaseOrder>> getAllPurchaseOrdersWithoutPagination(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PurchaseOrderStatus status,
            @RequestParam(required = false) Long supplierId) {
        List<PurchaseOrder> purchaseOrders = purchaseOrderService.getAllPurchaseOrders(keyword, status, supplierId);
        return ApiResponse.success(purchaseOrders);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<PurchaseOrder> getPurchaseOrderById(@PathVariable Long id) {
        PurchaseOrder purchaseOrder = purchaseOrderService.getPurchaseOrderById(id);
        return ApiResponse.success(purchaseOrder);
    }
    
    @PostMapping
    public ApiResponse<PurchaseOrder> createPurchaseOrder(@Valid @RequestBody PurchaseOrderRequest request) {
        PurchaseOrder purchaseOrder = purchaseOrderService.createPurchaseOrder(request);
        return ApiResponse.success("采购单创建成功", purchaseOrder);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<PurchaseOrder> updatePurchaseOrder(@PathVariable Long id, @Valid @RequestBody PurchaseOrderRequest request) {
        PurchaseOrder purchaseOrder = purchaseOrderService.updatePurchaseOrder(id, request);
        return ApiResponse.success("采购单更新成功", purchaseOrder);
    }
    
    @PutMapping("/{id}/submit")
    public ApiResponse<PurchaseOrder> submitForApproval(@PathVariable Long id) {
        PurchaseOrder purchaseOrder = purchaseOrderService.submitForApproval(id);
        return ApiResponse.success("已提交审批", purchaseOrder);
    }
    
    @PutMapping("/{id}/approve")
    public ApiResponse<PurchaseOrder> approvePurchaseOrder(@PathVariable Long id, 
                                                   @RequestBody(required = false) Map<String, String> body) {
        String remark = body != null ? body.get("remark") : null;
        PurchaseOrder purchaseOrder = purchaseOrderService.approvePurchaseOrder(id, remark);
        return ApiResponse.success("采购单已审批通过", purchaseOrder);
    }
    
    @PutMapping("/{id}/reject")
    public ApiResponse<PurchaseOrder> rejectPurchaseOrder(@PathVariable Long id, 
                                                  @RequestBody(required = false) Map<String, String> body) {
        String remark = body != null ? body.get("remark") : null;
        PurchaseOrder purchaseOrder = purchaseOrderService.rejectPurchaseOrder(id, remark);
        return ApiResponse.success("采购单已拒绝", purchaseOrder);
    }
    
    @PutMapping("/{id}/receive")
    public ApiResponse<PurchaseOrder> receivePurchaseOrder(@PathVariable Long id, 
                                                   @Valid @RequestBody PurchaseOrderReceiveRequest request) {
        PurchaseOrder purchaseOrder = purchaseOrderService.receivePurchaseOrder(id, request);
        return ApiResponse.success("入库成功", purchaseOrder);
    }
    
    @PutMapping("/{id}/cancel")
    public ApiResponse<PurchaseOrder> cancelPurchaseOrder(@PathVariable Long id) {
        PurchaseOrder purchaseOrder = purchaseOrderService.cancelPurchaseOrder(id);
        return ApiResponse.success("采购单已取消", purchaseOrder);
    }
}
