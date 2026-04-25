package com.shop.controller;

import com.shop.common.ApiResponse;
import com.shop.common.PageResult;
import com.shop.dto.MemberRegisterRequest;
import com.shop.dto.PointsAdjustmentRequest;
import com.shop.entity.Member;
import com.shop.entity.Order;
import com.shop.entity.PointsAdjustment;
import com.shop.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    
    private final MemberService memberService;
    
    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }
    
    @GetMapping
    public ApiResponse<PageResult<Member>> getMembers(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String direction) {
        
        Sort sortOrder = direction.equalsIgnoreCase("asc") 
            ? Sort.by(sort).ascending() 
            : Sort.by(sort).descending();
        
        Pageable pageable = PageRequest.of(page, size, sortOrder);
        
        Page<Member> memberPage = memberService.getAllMembersPageable(keyword, pageable);
        
        return ApiResponse.success(PageResult.of(memberPage));
    }
    
    @GetMapping("/all")
    public ApiResponse<List<Member>> getMembersWithoutPagination(
            @RequestParam(required = false) String keyword) {
        
        List<Member> members = memberService.getAllMembers(keyword);
        return ApiResponse.success(members);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Member> getMemberById(@PathVariable Long id) {
        Member member = memberService.getMemberById(id);
        return ApiResponse.success(member);
    }
    
    @GetMapping("/phone/{phone}")
    public ApiResponse<Member> getMemberByPhone(@PathVariable String phone) {
        Member member = memberService.getMemberByPhone(phone);
        return ApiResponse.success(member);
    }
    
    @PostMapping
    public ApiResponse<Member> registerMember(@Valid @RequestBody MemberRegisterRequest request) {
        Member member = memberService.registerMember(request);
        return ApiResponse.success("会员注册成功", member);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Member> updateMember(@PathVariable Long id, @RequestBody Member memberDetails) {
        Member updated = memberService.updateMember(id, memberDetails);
        return ApiResponse.success("会员信息更新成功", updated);
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteMember(@PathVariable Long id) {
        memberService.deleteMember(id);
        return ApiResponse.success("会员删除成功", null);
    }
    
    @GetMapping("/{id}/orders")
    public ApiResponse<List<Order>> getMemberOrders(@PathVariable Long id) {
        List<Order> orders = memberService.getMemberOrders(id);
        return ApiResponse.success(orders);
    }
    
    @GetMapping("/{id}/points-history")
    public ApiResponse<List<PointsAdjustment>> getPointsHistory(@PathVariable Long id) {
        List<PointsAdjustment> history = memberService.getPointsHistory(id);
        return ApiResponse.success(history);
    }
    
    @PostMapping("/adjust-points")
    public ApiResponse<PointsAdjustment> adjustPoints(@Valid @RequestBody PointsAdjustmentRequest request) {
        PointsAdjustment adjustment = memberService.adjustPoints(request);
        return ApiResponse.success("积分调整成功", adjustment);
    }
}
