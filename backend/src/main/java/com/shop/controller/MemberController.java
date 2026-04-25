package com.shop.controller;

import com.shop.dto.MemberRegisterRequest;
import com.shop.dto.PointsAdjustmentRequest;
import com.shop.entity.Member;
import com.shop.entity.Order;
import com.shop.entity.PointsAdjustment;
import com.shop.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    
    private final MemberService memberService;
    
    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }
    
    @GetMapping
    public List<Member> getMembers(@RequestParam(required = false) String keyword) {
        return memberService.getAllMembers(keyword);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Member> getMemberById(@PathVariable Long id) {
        Member member = memberService.getMemberById(id);
        return ResponseEntity.ok(member);
    }
    
    @GetMapping("/phone/{phone}")
    public ResponseEntity<Member> getMemberByPhone(@PathVariable String phone) {
        Member member = memberService.getMemberByPhone(phone);
        return ResponseEntity.ok(member);
    }
    
    @PostMapping
    public ResponseEntity<?> registerMember(@Valid @RequestBody MemberRegisterRequest request) {
        try {
            Member member = memberService.registerMember(request);
            return ResponseEntity.ok(member);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateMember(@PathVariable Long id, @RequestBody Member memberDetails) {
        try {
            Member updated = memberService.updateMember(id, memberDetails);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMember(@PathVariable Long id) {
        try {
            memberService.deleteMember(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @GetMapping("/{id}/orders")
    public List<Order> getMemberOrders(@PathVariable Long id) {
        return memberService.getMemberOrders(id);
    }
    
    @GetMapping("/{id}/points-history")
    public List<PointsAdjustment> getPointsHistory(@PathVariable Long id) {
        return memberService.getPointsHistory(id);
    }
    
    @PostMapping("/adjust-points")
    public ResponseEntity<?> adjustPoints(@Valid @RequestBody PointsAdjustmentRequest request) {
        try {
            PointsAdjustment adjustment = memberService.adjustPoints(request);
            return ResponseEntity.ok(adjustment);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
