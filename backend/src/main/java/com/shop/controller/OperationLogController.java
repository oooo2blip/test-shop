package com.shop.controller;

import com.shop.entity.OperationLog;
import com.shop.entity.OperationType;
import com.shop.service.OperationLogService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/operation-logs")
public class OperationLogController {
    
    private final OperationLogService operationLogService;
    
    public OperationLogController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }
    
    @GetMapping
    public ResponseEntity<List<OperationLog>> getAllLogs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) OperationType operationType,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<OperationLog> logs = operationLogService.getAllLogs(keyword, operationType, module, startTime, endTime);
        return ResponseEntity.ok(logs);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getLogById(@PathVariable Long id) {
        try {
            OperationLog log = operationLogService.getLogById(id);
            return ResponseEntity.ok(log);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
