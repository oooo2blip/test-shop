package com.shop.controller;

import com.shop.service.PrintService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/print")
public class PrintController {
    
    private final PrintService printService;
    
    public PrintController(PrintService printService) {
        this.printService = printService;
    }
    
    @GetMapping("/receipt/{orderId}")
    public ResponseEntity<?> generateReceiptContent(@PathVariable Long orderId,
                                                    @RequestParam(required = false) Long templateId) {
        try {
            String content;
            if (templateId != null) {
                content = printService.generateReceiptContent(orderId, templateId);
            } else {
                content = printService.generateReceiptContent(orderId);
            }
            
            Map<String, String> result = new HashMap<>();
            result.put("content", content);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping("/order/{orderId}")
    public ResponseEntity<?> printOrder(@PathVariable Long orderId,
                                        @RequestParam(required = false) Long templateId,
                                        @RequestParam(required = false) Long printerConfigId) {
        try {
            printService.printOrder(orderId, templateId, printerConfigId);
            
            Map<String, String> result = new HashMap<>();
            result.put("message", "打印成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/printers")
    public ResponseEntity<List<String>> getAvailablePrinters() {
        List<String> printers = printService.getAvailablePrinters();
        return ResponseEntity.ok(printers);
    }
    
    @PostMapping("/test")
    public ResponseEntity<?> testPrint(@RequestParam(required = false) Long printerConfigId) {
        try {
            printService.testPrint(printerConfigId);
            Map<String, String> result = new HashMap<>();
            result.put("message", "测试打印成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
