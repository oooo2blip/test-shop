package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.common.PageResult;
import com.shop.dto.CouponRequest;
import com.shop.entity.Coupon;
import com.shop.entity.CouponStatus;
import com.shop.service.CouponService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {
    
    private final CouponService couponService;
    
    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }
    
    @GetMapping
    public ApiResponse<PageResult<Coupon>> getAllCoupons(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) CouponStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sortOrder = direction.equalsIgnoreCase("asc") 
            ? Sort.by(sort).ascending() 
            : Sort.by(sort).descending();
        
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        
        Page<Coupon> couponPage = couponService.getAllCouponsPageable(keyword, status, pageable);
        
        return ApiResponse.success(PageResult.of(couponPage));
    }
    
    @GetMapping("/all")
    public ApiResponse<List<Coupon>> getAllCouponsWithoutPagination(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) CouponStatus status) {
        List<Coupon> coupons = couponService.getAllCoupons(keyword, status);
        return ApiResponse.success(coupons);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Coupon> getCouponById(@PathVariable Long id) {
        Coupon coupon = couponService.getCouponById(id);
        return ApiResponse.success(coupon);
    }
    
    @GetMapping("/code/{code}")
    public ApiResponse<Coupon> getCouponByCode(@PathVariable String code) {
        Coupon coupon = couponService.getCouponByCode(code);
        return ApiResponse.success(coupon);
    }
    
    @PostMapping
    public ApiResponse<Coupon> createCoupon(@Valid @RequestBody CouponRequest request) {
        Coupon coupon = couponService.createCoupon(request);
        return ApiResponse.success("优惠券创建成功", coupon);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Coupon> updateCoupon(@PathVariable Long id, @Valid @RequestBody CouponRequest request) {
        Coupon coupon = couponService.updateCoupon(id, request);
        return ApiResponse.success("优惠券更新成功", coupon);
    }
    
    @PutMapping("/{id}/deactivate")
    public ApiResponse<Coupon> deactivateCoupon(@PathVariable Long id) {
        Coupon coupon = couponService.deactivateCoupon(id);
        return ApiResponse.success("优惠券已停用", coupon);
    }
}
