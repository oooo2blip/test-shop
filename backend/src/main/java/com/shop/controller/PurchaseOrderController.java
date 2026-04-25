package com.shop.controller;

import com.shop.dto.PurchaseOrderReceiveRequest;
import com.shop.dto.PurchaseOrderRequest;
import com.shop.entity.PurchaseOrder;
import com.shop.entity.PurchaseOrderStatus;
import com.shop.service.PurchaseOrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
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
    public ResponseEntity<List<PurchaseOrder>> getAllPurchaseOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PurchaseOrderStatus status,
            @RequestParam(required = false) Long supplierId) {
        List<PurchaseOrder> purchaseOrders = purchaseOrderService.getAllPurchaseOrders(keyword, status, supplierId);
        return ResponseEntity.ok(purchaseOrders);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getPurchaseOrderById(@PathVariable Long id) {
        try {
            PurchaseOrder purchaseOrder = purchaseOrderService.getPurchaseOrderById(id);
            return ResponseEntity.ok(purchaseOrder);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createPurchaseOrder(@Valid @RequestBody PurchaseOrderRequest request) {
        try {
            PurchaseOrder purchaseOrder = purchaseOrderService.createPurchaseOrder(request);
            return ResponseEntity.ok(purchaseOrder);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePurchaseOrder(@PathVariable Long id, @Valid @RequestBody PurchaseOrderRequest request) {
        try {
            PurchaseOrder purchaseOrder = purchaseOrderService.updatePurchaseOrder(id, request);
            return ResponseEntity.ok(purchaseOrder);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/submit")
    public ResponseEntity<?> submitForApproval(@PathVariable Long id) {
        try {
            PurchaseOrder purchaseOrder = purchaseOrderService.submitForApproval(id);
            return ResponseEntity.ok(purchaseOrder);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approvePurchaseOrder(@PathVariable Long id, 
                                                   @RequestBody(required = false) Map<String, String> body) {
        try {
            String remark = body != null ? body.get("remark") : null;
            PurchaseOrder purchaseOrder = purchaseOrderService.approvePurchaseOrder(id, remark);
            return ResponseEntity.ok(purchaseOrder);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/reject")
    public ResponseEntity<?> rejectPurchaseOrder(@PathVariable Long id, 
                                                  @RequestBody(required = false) Map<String, String> body) {
        try {
            String remark = body != null ? body.get("remark") : null;
            PurchaseOrder purchaseOrder = purchaseOrderService.rejectPurchaseOrder(id, remark);
            return ResponseEntity.ok(purchaseOrder);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/receive")
    public ResponseEntity<?> receivePurchaseOrder(@PathVariable Long id, 
                                                   @Valid @RequestBody PurchaseOrderReceiveRequest request) {
        try {
            PurchaseOrder purchaseOrder = purchaseOrderService.receivePurchaseOrder(id, request);
            return ResponseEntity.ok(purchaseOrder);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelPurchaseOrder(@PathVariable Long id) {
        try {
            PurchaseOrder purchaseOrder = purchaseOrderService.cancelPurchaseOrder(id);
            return ResponseEntity.ok(purchaseOrder);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
