package com.shop.controller;

import com.shop.dto.StockAdjustmentRequest;
import com.shop.entity.Product;
import com.shop.entity.StockAdjustment;
import com.shop.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }
    
    @GetMapping
    public List<Product> getInventoryList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean lowStockOnly) {
        return inventoryService.getAllInventory(keyword, categoryId, lowStockOnly);
    }
    
    @GetMapping("/low-stock")
    public List<Product> getLowStockProducts() {
        return inventoryService.getLowStockProducts();
    }
    
    @GetMapping("/adjustments")
    public List<StockAdjustment> getAdjustmentHistory(
            @RequestParam(required = false) Long productId) {
        return inventoryService.getAdjustmentHistory(productId);
    }
    
    @PostMapping("/adjust")
    public ResponseEntity<?> createAdjustment(@Valid @RequestBody StockAdjustmentRequest request) {
        try {
            StockAdjustment adjustment = inventoryService.createAdjustment(request);
            return ResponseEntity.ok(adjustment);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
