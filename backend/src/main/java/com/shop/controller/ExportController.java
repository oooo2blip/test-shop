package com.shop.controller;

import com.shop.service.ExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/export")
public class ExportController {
    
    private final ExportService exportService;
    
    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }
    
    private String generateFileName(String prefix, String extension) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        return prefix + "_" + timestamp + "." + extension;
    }
    
    @GetMapping("/products/excel")
    public ResponseEntity<byte[]> exportProductsToExcel() {
        try {
            byte[] data = exportService.exportProductsToExcel();
            String fileName = generateFileName("商品列表", "xlsx");
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);
        } catch (Exception e) {
            throw new RuntimeException("导出商品Excel失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/orders/excel")
    public ResponseEntity<byte[]> exportOrdersToExcel() {
        try {
            byte[] data = exportService.exportOrdersToExcel();
            String fileName = generateFileName("订单列表", "xlsx");
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);
        } catch (Exception e) {
            throw new RuntimeException("导出订单Excel失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/members/excel")
    public ResponseEntity<byte[]> exportMembersToExcel() {
        try {
            byte[] data = exportService.exportMembersToExcel();
            String fileName = generateFileName("会员列表", "xlsx");
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(data);
        } catch (Exception e) {
            throw new RuntimeException("导出会员Excel失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/products/pdf")
    public ResponseEntity<byte[]> exportProductsToPdf() {
        try {
            byte[] data = exportService.exportProductsToPdf();
            String fileName = generateFileName("商品列表", "pdf");
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(data);
        } catch (Exception e) {
            throw new RuntimeException("导出商品PDF失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/orders/pdf")
    public ResponseEntity<byte[]> exportOrdersToPdf() {
        try {
            byte[] data = exportService.exportOrdersToPdf();
            String fileName = generateFileName("订单列表", "pdf");
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(data);
        } catch (Exception e) {
            throw new RuntimeException("导出订单PDF失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/members/pdf")
    public ResponseEntity<byte[]> exportMembersToPdf() {
        try {
            byte[] data = exportService.exportMembersToPdf();
            String fileName = generateFileName("会员列表", "pdf");
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(data);
        } catch (Exception e) {
            throw new RuntimeException("导出会员PDF失败: " + e.getMessage());
        }
    }
}
