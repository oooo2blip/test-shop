package com.shop.service;

import com.shop.dto.MemberRegisterRequest;
import com.shop.dto.PointsAdjustmentRequest;
import com.shop.entity.*;
import com.shop.repository.MemberRepository;
import com.shop.repository.OrderRepository;
import com.shop.repository.PointsAdjustmentRepository;
import com.shop.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.util.List;

@Service
public class MemberService {
    
    private final MemberRepository memberRepository;
    private final PointsAdjustmentRepository pointsAdjustmentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    
    public MemberService(MemberRepository memberRepository,
                         PointsAdjustmentRepository pointsAdjustmentRepository,
                         OrderRepository orderRepository,
                         UserRepository userRepository) {
        this.memberRepository = memberRepository;
        this.pointsAdjustmentRepository = pointsAdjustmentRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }
    
    public List<Member> getAllMembers(String keyword) {
        if (StringUtils.hasText(keyword)) {
            return memberRepository.findAll((root, query, cb) ->
                    cb.or(
                            cb.like(root.get("name"), "%" + keyword + "%"),
                            cb.like(root.get("phone"), "%" + keyword + "%")
                    )
            );
        }
        return memberRepository.findAll();
    }
    
    public Page<Member> getAllMembersPageable(String keyword, Pageable pageable) {
        Specification<Member> spec = Specification.where(null);
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(root.get("name"), "%" + keyword + "%"),
                            cb.like(root.get("phone"), "%" + keyword + "%")
                    )
            );
        }
        
        return memberRepository.findAll(spec, pageable);
    }
    
    public Member getMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("会员不存在"));
    }
    
    public Member getMemberByPhone(String phone) {
        return memberRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("会员不存在"));
    }
    
    @Transactional
    public Member registerMember(MemberRegisterRequest request) {
        if (memberRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("该手机号已注册会员");
        }
        
        Member member = new Member();
        member.setName(request.getName());
        member.setPhone(request.getPhone());
        return memberRepository.save(member);
    }
    
    @Transactional
    public Member updateMember(Long id, Member memberDetails) {
        Member member = getMemberById(id);
        member.setName(memberDetails.getName());
        if (memberDetails.getPhone() != null && !member.getPhone().equals(memberDetails.getPhone())) {
            if (memberRepository.existsByPhone(memberDetails.getPhone())) {
                throw new RuntimeException("该手机号已被使用");
            }
            member.setPhone(memberDetails.getPhone());
        }
        if (memberDetails.getLevel() != null) {
            member.setLevel(memberDetails.getLevel());
        }
        return memberRepository.save(member);
    }
    
    @Transactional
    public void deleteMember(Long id) {
        Member member = getMemberById(id);
        memberRepository.delete(member);
    }
    
    @Transactional
    public PointsAdjustment adjustPoints(PointsAdjustmentRequest request) {
        User currentUser = getCurrentUser();
        Member member = getMemberById(request.getMemberId());
        
        int newPoints = member.getPoints() + request.getPoints();
        if (newPoints < 0) {
            throw new RuntimeException("积分不足");
        }
        
        member.setPoints(newPoints);
        memberRepository.save(member);
        
        PointsAdjustment adjustment = new PointsAdjustment();
        adjustment.setMember(member);
        adjustment.setUser(currentUser);
        adjustment.setPoints(request.getPoints());
        adjustment.setReason(request.getReason());
        
        return pointsAdjustmentRepository.save(adjustment);
    }
    
    public List<PointsAdjustment> getPointsHistory(Long memberId) {
        return pointsAdjustmentRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
    }
    
    public List<Order> getMemberOrders(Long memberId) {
        Member member = getMemberById(memberId);
        return orderRepository.findAll((root, query, cb) ->
                query.orderBy(cb.desc(root.get("createdAt")))
                        .where(cb.equal(root.get("member"), member))
                        .getRestriction()
        );
    }
    
    private User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            String username = ((UserDetails) principal).getUsername();
            return userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
        }
        throw new RuntimeException("无法获取当前用户");
    }
}
