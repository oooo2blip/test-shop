package com.shop.repository;

import com.shop.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {
    List<Menu> findByParentIsNullOrderBySortAsc();
    List<Menu> findByEnabledTrueOrderBySortAsc();
    List<Menu> findByVisibleTrueOrderBySortAsc();
}
