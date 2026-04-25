package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.common.PageResult;
import com.shop.dto.PromotionRequest;
import com.shop.entity.Promotion;
import com.shop.entity.PromotionStatus;
import com.shop.entity.PromotionType;
import com.shop.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {
    
    private final PromotionService promotionService;
    
    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }
    
    @GetMapping
    public ApiResponse<PageResult<Promotion>> getAllPromotions(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PromotionType type,
            @RequestParam(required = false) PromotionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sortOrder = direction.equalsIgnoreCase("asc") 
            ? Sort.by(sort).ascending() 
            : Sort.by(sort).descending();
        
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        
        Page<Promotion> promotionPage = promotionService.getAllPromotionsPageable(keyword, type, status, pageable);
        
        return ApiResponse.success(PageResult.of(promotionPage));
    }
    
    @GetMapping("/all")
    public ApiResponse<List<Promotion>> getAllPromotionsWithoutPagination(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PromotionType type,
            @RequestParam(required = false) PromotionStatus status) {
        List<Promotion> promotions = promotionService.getAllPromotions(keyword, type, status);
        return ApiResponse.success(promotions);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Promotion> getPromotionById(@PathVariable Long id) {
        Promotion promotion = promotionService.getPromotionById(id);
        return ApiResponse.success(promotion);
    }
    
    @PostMapping
    public ApiResponse<Promotion> createPromotion(@Valid @RequestBody PromotionRequest request) {
        Promotion promotion = promotionService.createPromotion(request);
        return ApiResponse.success("促销活动创建成功", promotion);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Promotion> updatePromotion(@PathVariable Long id, @Valid @RequestBody PromotionRequest request) {
        Promotion promotion = promotionService.updatePromotion(id, request);
        return ApiResponse.success("促销活动更新成功", promotion);
    }
    
    @PutMapping("/{id}/activate")
    public ApiResponse<Promotion> activatePromotion(@PathVariable Long id) {
        Promotion promotion = promotionService.activatePromotion(id);
        return ApiResponse.success("促销活动已激活", promotion);
    }
    
    @PutMapping("/{id}/deactivate")
    public ApiResponse<Promotion> deactivatePromotion(@PathVariable Long id) {
        Promotion promotion = promotionService.deactivatePromotion(id);
        return ApiResponse.success("促销活动已停用", promotion);
    }
}
