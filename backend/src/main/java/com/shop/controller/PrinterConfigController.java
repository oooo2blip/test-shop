package com.shop.controller;

import com.shop.dto.PrinterConfigRequest;
import com.shop.entity.PrinterConfig;
import com.shop.service.PrinterConfigService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/printer-configs")
public class PrinterConfigController {
    
    private final PrinterConfigService printerConfigService;
    
    public PrinterConfigController(PrinterConfigService printerConfigService) {
        this.printerConfigService = printerConfigService;
    }
    
    @GetMapping
    public ResponseEntity<List<PrinterConfig>> getAllConfigs() {
        List<PrinterConfig> configs = printerConfigService.getAllConfigs();
        return ResponseEntity.ok(configs);
    }
    
    @GetMapping("/default")
    public ResponseEntity<?> getDefaultConfig() {
        try {
            PrinterConfig config = printerConfigService.getDefaultConfig();
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getConfigById(@PathVariable Long id) {
        try {
            PrinterConfig config = printerConfigService.getConfigById(id);
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createConfig(@Valid @RequestBody PrinterConfigRequest request) {
        try {
            PrinterConfig config = printerConfigService.createConfig(request);
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateConfig(@PathVariable Long id, @Valid @RequestBody PrinterConfigRequest request) {
        try {
            PrinterConfig config = printerConfigService.updateConfig(id, request);
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/set-default")
    public ResponseEntity<?> setDefaultConfig(@PathVariable Long id) {
        try {
            PrinterConfig config = printerConfigService.getConfigById(id);
            printerConfigService.setDefaultConfig(config);
            return ResponseEntity.ok(config);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteConfig(@PathVariable Long id) {
        try {
            printerConfigService.deleteConfig(id);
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
