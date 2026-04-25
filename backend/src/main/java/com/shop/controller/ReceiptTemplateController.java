package com.shop.controller;

import com.shop.dto.ReceiptTemplateRequest;
import com.shop.entity.ReceiptTemplate;
import com.shop.service.ReceiptTemplateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/receipt-templates")
public class ReceiptTemplateController {
    
    private final ReceiptTemplateService receiptTemplateService;
    
    public ReceiptTemplateController(ReceiptTemplateService receiptTemplateService) {
        this.receiptTemplateService = receiptTemplateService;
    }
    
    @GetMapping
    public ResponseEntity<List<ReceiptTemplate>> getAllTemplates() {
        List<ReceiptTemplate> templates = receiptTemplateService.getAllTemplates();
        return ResponseEntity.ok(templates);
    }
    
    @GetMapping("/default")
    public ResponseEntity<?> getDefaultTemplate() {
        try {
            ReceiptTemplate template = receiptTemplateService.getDefaultTemplate();
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getTemplateById(@PathVariable Long id) {
        try {
            ReceiptTemplate template = receiptTemplateService.getTemplateById(id);
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createTemplate(@Valid @RequestBody ReceiptTemplateRequest request) {
        try {
            ReceiptTemplate template = receiptTemplateService.createTemplate(request);
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTemplate(@PathVariable Long id, @Valid @RequestBody ReceiptTemplateRequest request) {
        try {
            ReceiptTemplate template = receiptTemplateService.updateTemplate(id, request);
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/set-default")
    public ResponseEntity<?> setDefaultTemplate(@PathVariable Long id) {
        try {
            ReceiptTemplate template = receiptTemplateService.getTemplateById(id);
            receiptTemplateService.setDefaultTemplate(template);
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTemplate(@PathVariable Long id) {
        try {
            receiptTemplateService.deleteTemplate(id);
            Map<String, String> result = new HashMap<>();
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
