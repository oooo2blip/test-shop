package com.shop.repository;

import com.shop.entity.ReceiptTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReceiptTemplateRepository extends JpaRepository<ReceiptTemplate, Long> {
    List<ReceiptTemplate> findByEnabledTrue();
    Optional<ReceiptTemplate> findByIsDefaultTrue();
    List<ReceiptTemplate> findByType(String type);
}
