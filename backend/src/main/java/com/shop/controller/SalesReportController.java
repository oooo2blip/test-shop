package com.shop.controller;

import com.shop.entity.Order;
import com.shop.service.SalesReportService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sales-report")
public class SalesReportController {
    
    private final SalesReportService salesReportService;
    
    public SalesReportController(SalesReportService salesReportService) {
        this.salesReportService = salesReportService;
    }
    
    @GetMapping("/stats")
    public Map<String, Object> getSalesStats(
            @RequestParam(required = false, defaultValue = "day") String period) {
        return salesReportService.getSalesStatsByPeriod(period);
    }
    
    @GetMapping("/top-products")
    public List<Map<String, Object>> getTopProducts(
            @RequestParam(required = false, defaultValue = "10") int limit) {
        return salesReportService.getTopProducts(limit);
    }
    
    @GetMapping("/trend")
    public Map<String, Object> getTrendData(
            @RequestParam(required = false, defaultValue = "week") String period) {
        return salesReportService.getTrendData(period);
    }
    
    @GetMapping("/export")
    public List<Order> getOrdersForExport(
            @RequestParam(required = false, defaultValue = "day") String period) {
        return salesReportService.getOrdersForExport(period);
    }
}
