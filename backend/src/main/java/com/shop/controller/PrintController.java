package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.service.PrintService;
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
    public ApiResponse<Map<String, String>> generateReceiptContent(@PathVariable Long orderId,
                                                          @RequestParam(required = false) Long templateId) {
        String content;
        if (templateId != null) {
            content = printService.generateReceiptContent(orderId, templateId);
        } else {
            content = printService.generateReceiptContent(orderId);
        }
        
        Map<String, String> result = new HashMap<>();
        result.put("content", content);
        return ApiResponse.success(result);
    }
    
    @PostMapping("/order/{orderId}")
    public ApiResponse<Void> printOrder(@PathVariable Long orderId,
                                   @RequestParam(required = false) Long templateId,
                                   @RequestParam(required = false) Long printerConfigId) {
        printService.printOrder(orderId, templateId, printerConfigId);
        return ApiResponse.success("打印成功", null);
    }
    
    @GetMapping("/printers")
    public ApiResponse<List<String>> getAvailablePrinters() {
        List<String> printers = printService.getAvailablePrinters();
        return ApiResponse.success(printers);
    }
    
    @PostMapping("/test")
    public ApiResponse<Void> testPrint(@RequestParam(required = false) Long printerConfigId) {
        printService.testPrint(printerConfigId);
        return ApiResponse.success("测试打印成功", null);
    }
}
