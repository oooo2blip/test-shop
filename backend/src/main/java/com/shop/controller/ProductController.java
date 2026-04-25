package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.common.PageResult;
import com.shop.entity.Product;
import com.shop.entity.ProductStatus;
import com.shop.service.ProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private final ProductService productService;
    
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public ApiResponse<PageResult<Product>> getAllProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        ProductStatus productStatus = status != null ? ProductStatus.valueOf(status.toUpperCase()) : null;
        
        Sort sortOrder = direction.equalsIgnoreCase("asc") 
            ? Sort.by(sort).ascending() 
            : Sort.by(sort).descending();
        
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        
        Page<Product> productPage = productService.getAllProductsPageable(keyword, categoryId, productStatus, pageable);
        
        return ApiResponse.success(PageResult.of(productPage));
    }
    
    @GetMapping("/all")
    public ApiResponse<List<Product>> getAllProductsWithoutPagination(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status) {
        
        ProductStatus productStatus = status != null ? ProductStatus.valueOf(status.toUpperCase()) : null;
        List<Product> products = productService.getAllProducts(keyword, categoryId, productStatus);
        return ApiResponse.success(products);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Product> getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        return ApiResponse.success(product);
    }
    
    @PostMapping
    public ApiResponse<Product> createProduct(@RequestBody Product product) {
        Product created = productService.createProduct(product);
        return ApiResponse.success("商品创建成功", created);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Product> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        Product updated = productService.updateProduct(id, productDetails);
        return ApiResponse.success("商品更新成功", updated);
    }
    
    @PutMapping("/{id}/deactivate")
    public ApiResponse<Product> deactivateProduct(@PathVariable Long id) {
        Product updated = productService.deactivateProduct(id);
        return ApiResponse.success("商品已下架", updated);
    }
    
    @PutMapping("/{id}/activate")
    public ApiResponse<Product> activateProduct(@PathVariable Long id) {
        Product updated = productService.activateProduct(id);
        return ApiResponse.success("商品已上架", updated);
    }
}
