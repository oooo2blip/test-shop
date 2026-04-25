package com.shop.repository;

import com.shop.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoleEntityRepository extends JpaRepository<RoleEntity, Long> {
    List<RoleEntity> findByEnabledTrue();
    Optional<RoleEntity> findByCode(String code);
    boolean existsByCode(String code);
}
