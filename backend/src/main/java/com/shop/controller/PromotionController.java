package com.shop.controller;

import com.shop.dto.PromotionRequest;
import com.shop.entity.Promotion;
import com.shop.entity.PromotionStatus;
import com.shop.entity.PromotionType;
import com.shop.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {
    
    private final PromotionService promotionService;
    
    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }
    
    @GetMapping
    public ResponseEntity<List<Promotion>> getAllPromotions(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PromotionType type,
            @RequestParam(required = false) PromotionStatus status) {
        List<Promotion> promotions = promotionService.getAllPromotions(keyword, type, status);
        return ResponseEntity.ok(promotions);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getPromotionById(@PathVariable Long id) {
        try {
            Promotion promotion = promotionService.getPromotionById(id);
            return ResponseEntity.ok(promotion);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createPromotion(@Valid @RequestBody PromotionRequest request) {
        try {
            Promotion promotion = promotionService.createPromotion(request);
            return ResponseEntity.ok(promotion);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updatePromotion(@PathVariable Long id, @Valid @RequestBody PromotionRequest request) {
        try {
            Promotion promotion = promotionService.updatePromotion(id, request);
            return ResponseEntity.ok(promotion);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/activate")
    public ResponseEntity<?> activatePromotion(@PathVariable Long id) {
        try {
            Promotion promotion = promotionService.activatePromotion(id);
            return ResponseEntity.ok(promotion);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/deactivate")
    public ResponseEntity<?> deactivatePromotion(@PathVariable Long id) {
        try {
            Promotion promotion = promotionService.deactivatePromotion(id);
            return ResponseEntity.ok(promotion);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
