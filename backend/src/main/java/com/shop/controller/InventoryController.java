package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.common.PageResult;
import com.shop.dto.StockAdjustmentRequest;
import com.shop.entity.Product;
import com.shop.entity.StockAdjustment;
import com.shop.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {
    
    private final InventoryService inventoryService;
    
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }
    
    @GetMapping
    public ApiResponse<PageResult<Product>> getInventoryList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean lowStockOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sortOrder = direction.equalsIgnoreCase("asc") 
            ? Sort.by(sort).ascending() 
            : Sort.by(sort).descending();
        
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        
        Page<Product> inventoryPage = inventoryService.getAllInventoryPageable(keyword, categoryId, lowStockOnly, pageable);
        
        return ApiResponse.success(PageResult.of(inventoryPage));
    }
    
    @GetMapping("/all")
    public ApiResponse<List<Product>> getInventoryListWithoutPagination(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean lowStockOnly) {
        List<Product> products = inventoryService.getAllInventory(keyword, categoryId, lowStockOnly);
        return ApiResponse.success(products);
    }
    
    @GetMapping("/low-stock")
    public ApiResponse<List<Product>> getLowStockProducts() {
        List<Product> products = inventoryService.getLowStockProducts();
        return ApiResponse.success(products);
    }
    
    @GetMapping("/adjustments")
    public ApiResponse<List<StockAdjustment>> getAdjustmentHistory(
            @RequestParam(required = false) Long productId) {
        List<StockAdjustment> adjustments = inventoryService.getAdjustmentHistory(productId);
        return ApiResponse.success(adjustments);
    }
    
    @PostMapping("/adjust")
    public ApiResponse<StockAdjustment> createAdjustment(@Valid @RequestBody StockAdjustmentRequest request) {
        StockAdjustment adjustment = inventoryService.createAdjustment(request);
        return ApiResponse.success("库存调整成功", adjustment);
    }
}
