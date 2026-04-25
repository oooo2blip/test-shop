package com.shop.repository;

import com.shop.entity.OperationLog;
import com.shop.entity.OperationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long>, JpaSpecificationExecutor<OperationLog> {
    List<OperationLog> findByUserId(Long userId);
    List<OperationLog> findByOperationType(OperationType operationType);
    List<OperationLog> findByModule(String module);
    List<OperationLog> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
}
