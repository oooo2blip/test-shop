package com.shop.controller;

import com.shop.dto.RoleEntityRequest;
import com.shop.entity.RoleEntity;
import com.shop.service.RoleEntityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/roles")
public class RoleController {
    
    private final RoleEntityService roleEntityService;
    
    public RoleController(RoleEntityService roleEntityService) {
        this.roleEntityService = roleEntityService;
    }
    
    @GetMapping
    public ResponseEntity<List<RoleEntity>> getAllRoles() {
        List<RoleEntity> roles = roleEntityService.getAllRoles();
        return ResponseEntity.ok(roles);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getRoleById(@PathVariable Long id) {
        try {
            RoleEntity role = roleEntityService.getRoleById(id);
            return ResponseEntity.ok(role);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/code/{code}")
    public ResponseEntity<?> getRoleByCode(@PathVariable String code) {
        try {
            RoleEntity role = roleEntityService.getRoleByCode(code);
            return ResponseEntity.ok(role);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createRole(@Valid @RequestBody RoleEntityRequest request) {
        try {
            RoleEntity role = roleEntityService.createRole(request);
            return ResponseEntity.ok(role);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRole(@PathVariable Long id, @Valid @RequestBody RoleEntityRequest request) {
        try {
            RoleEntity role = roleEntityService.updateRole(id, request);
            return ResponseEntity.ok(role);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable Long id) {
        try {
            roleEntityService.deleteRole(id);
            Map<String, String> result = new HashMap<>();
            result.put("message", "删除成功");
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}/menus")
    public ResponseEntity<?> assignMenusToRole(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        try {
            List<Long> menuIds = body.get("menuIds");
            RoleEntity role = roleEntityService.assignMenusToRole(id, menuIds);
            return ResponseEntity.ok(role);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
