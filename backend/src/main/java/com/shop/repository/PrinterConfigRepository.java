package com.shop.repository;

import com.shop.entity.PrinterConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PrinterConfigRepository extends JpaRepository<PrinterConfig, Long> {
    List<PrinterConfig> findByEnabledTrue();
    Optional<PrinterConfig> findByIsDefaultTrue();
}
