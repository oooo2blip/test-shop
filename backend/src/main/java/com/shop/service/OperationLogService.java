package com.shop.service;

import com.shop.entity.OperationLog;
import com.shop.entity.OperationType;
import com.shop.entity.User;
import com.shop.repository.OperationLogRepository;
import com.shop.repository.UserRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OperationLogService {
    
    private final OperationLogRepository operationLogRepository;
    private final UserRepository userRepository;
    
    public OperationLogService(OperationLogRepository operationLogRepository,
                              UserRepository userRepository) {
        this.operationLogRepository = operationLogRepository;
        this.userRepository = userRepository;
    }
    
    public List<OperationLog> getAllLogs(String keyword, OperationType operationType, 
                                         String module, LocalDateTime startTime, LocalDateTime endTime) {
        Specification<OperationLog> spec = Specification.where(null);
        
        if (StringUtils.hasText(keyword)) {
            spec = spec.and((root, query, cb) ->
                    cb.or(
                            cb.like(root.get("username"), "%" + keyword + "%"),
                            cb.like(root.get("realName"), "%" + keyword + "%"),
                            cb.like(root.get("description"), "%" + keyword + "%"),
                            cb.like(root.get("module"), "%" + keyword + "%")
                    )
            );
        }
        
        if (operationType != null) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("operationType"), operationType)
            );
        }
        
        if (StringUtils.hasText(module)) {
            spec = spec.and((root, query, cb) ->
                    cb.equal(root.get("module"), module)
            );
        }
        
        if (startTime != null) {
            spec = spec.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("createdAt"), startTime)
            );
        }
        
        if (endTime != null) {
            spec = spec.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("createdAt"), endTime)
            );
        }
        
        return operationLogRepository.findAll(spec, (root, query, cb) -> {
            query.orderBy(cb.desc(root.get("createdAt")));
            return query.getRestriction();
        });
    }
    
    public OperationLog getLogById(Long id) {
        return operationLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("操作日志不存在"));
    }
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logOperation(OperationType operationType, String module, String description,
                            String requestParams, String responseResult, String requestMethod,
                            String requestUrl, String clientIp, String userAgent,
                            Long executionTime, Boolean success, String errorMessage) {
        OperationLog log = new OperationLog();
        
        try {
            User currentUser = getCurrentUser();
            log.setUser(currentUser);
            log.setUsername(currentUser.getUsername());
            log.setRealName(currentUser.getRealName());
        } catch (Exception e) {
            log.setUsername("system");
            log.setRealName("系统");
        }
        
        log.setOperationType(operationType);
        log.setModule(module);
        log.setDescription(description);
        log.setRequestParams(requestParams);
        log.setResponseResult(responseResult);
        log.setRequestMethod(requestMethod);
        log.setRequestUrl(requestUrl);
        log.setClientIp(clientIp);
        log.setUserAgent(userAgent);
        log.setExecutionTime(executionTime);
        log.setSuccess(success);
        log.setErrorMessage(errorMessage);
        
        operationLogRepository.save(log);
    }
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSimpleOperation(OperationType operationType, String module, String description) {
        logOperation(operationType, module, description, null, null, null, null, null, null, null, true, null);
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
