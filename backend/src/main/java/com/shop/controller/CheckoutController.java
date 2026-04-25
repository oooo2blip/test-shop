package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.dto.CheckoutRequest;
import com.shop.entity.Order;
import com.shop.entity.Product;
import com.shop.service.CheckoutService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
public class CheckoutController {
    
    private final CheckoutService checkoutService;
    
    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }
    
    @PostMapping
    public ApiResponse<Order> checkout(@Valid @RequestBody CheckoutRequest request) {
        Order order = checkoutService.checkout(request);
        return ApiResponse.success(order);
    }
    
    @GetMapping("/product/{barcode}")
    public ApiResponse<Product> getProductByBarcode(@PathVariable String barcode) {
        Product product = checkoutService.getProductByBarcode(barcode);
        return ApiResponse.success(product);
    }
}
