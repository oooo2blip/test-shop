package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.common.PageResult;
import com.shop.dto.SupplierRequest;
import com.shop.entity.Supplier;
import com.shop.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {
    
    private final SupplierService supplierService;
    
    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }
    
    @GetMapping
    public ApiResponse<PageResult<Supplier>> getAllSuppliers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sortOrder = direction.equalsIgnoreCase("asc") 
            ? Sort.by(sort).ascending() 
            : Sort.by(sort).descending();
        
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        
        Page<Supplier> supplierPage = supplierService.getAllSuppliersPageable(keyword, active, pageable);
        
        return ApiResponse.success(PageResult.of(supplierPage));
    }
    
    @GetMapping("/all")
    public ApiResponse<List<Supplier>> getAllSuppliersWithoutPagination(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean active) {
        List<Supplier> suppliers = supplierService.getAllSuppliers(keyword, active);
        return ApiResponse.success(suppliers);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Supplier> getSupplierById(@PathVariable Long id) {
        Supplier supplier = supplierService.getSupplierById(id);
        return ApiResponse.success(supplier);
    }
    
    @PostMapping
    public ApiResponse<Supplier> createSupplier(@Valid @RequestBody SupplierRequest request) {
        Supplier supplier = supplierService.createSupplier(request);
        return ApiResponse.success("供应商创建成功", supplier);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Supplier> updateSupplier(@PathVariable Long id, @Valid @RequestBody SupplierRequest request) {
        Supplier supplier = supplierService.updateSupplier(id, request);
        return ApiResponse.success("供应商更新成功", supplier);
    }
    
    @PutMapping("/{id}/deactivate")
    public ApiResponse<Supplier> deactivateSupplier(@PathVariable Long id) {
        Supplier supplier = supplierService.deactivateSupplier(id);
        return ApiResponse.success("供应商已停用", supplier);
    }
    
    @PutMapping("/{id}/activate")
    public ApiResponse<Supplier> activateSupplier(@PathVariable Long id) {
        Supplier supplier = supplierService.activateSupplier(id);
        return ApiResponse.success("供应商已激活", supplier);
    }
}
