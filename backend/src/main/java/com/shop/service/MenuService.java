package com.shop.service;

import com.shop.dto.MenuRequest;
import com.shop.entity.Menu;
import com.shop.repository.MenuRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MenuService {
    
    private final MenuRepository menuRepository;
    
    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }
    
    public List<Menu> getAllMenus() {
        return menuRepository.findByEnabledTrueOrderBySortAsc();
    }
    
    public List<Menu> getVisibleMenus() {
        return menuRepository.findByVisibleTrueOrderBySortAsc();
    }
    
    public Menu getMenuById(Long id) {
        return menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("菜单不存在"));
    }
    
    @Transactional
    public Menu createMenu(MenuRequest request) {
        Menu menu = new Menu();
        menu.setName(request.getName());
        menu.setPath(request.getPath());
        menu.setComponent(request.getComponent());
        menu.setIcon(request.getIcon());
        menu.setSort(request.getSort() != null ? request.getSort() : 0);
        menu.setPermission(request.getPermission());
        menu.setVisible(request.getVisible() != null ? request.getVisible() : true);
        menu.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        
        if (request.getParentId() != null) {
            Menu parent = menuRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("父菜单不存在"));
            menu.setParent(parent);
        }
        
        return menuRepository.save(menu);
    }
    
    @Transactional
    public Menu updateMenu(Long id, MenuRequest request) {
        Menu menu = getMenuById(id);
        
        if (request.getName() != null) {
            menu.setName(request.getName());
        }
        if (request.getPath() != null) {
            menu.setPath(request.getPath());
        }
        if (request.getComponent() != null) {
            menu.setComponent(request.getComponent());
        }
        if (request.getIcon() != null) {
            menu.setIcon(request.getIcon());
        }
        if (request.getSort() != null) {
            menu.setSort(request.getSort());
        }
        if (request.getPermission() != null) {
            menu.setPermission(request.getPermission());
        }
        if (request.getVisible() != null) {
            menu.setVisible(request.getVisible());
        }
        if (request.getEnabled() != null) {
            menu.setEnabled(request.getEnabled());
        }
        
        if (request.getParentId() != null) {
            if (request.getParentId().equals(id)) {
                throw new RuntimeException("不能将自己设为父菜单");
            }
            Menu parent = menuRepository.findById(request.getParentId())
                    .orElseThrow(() -> new RuntimeException("父菜单不存在"));
            menu.setParent(parent);
        } else if (request.getParentId() == null && menu.getParent() != null) {
            menu.setParent(null);
        }
        
        return menuRepository.save(menu);
    }
    
    @Transactional
    public void deleteMenu(Long id) {
        Menu menu = getMenuById(id);
        
        if (!menu.getChildren().isEmpty()) {
            throw new RuntimeException("存在子菜单，无法删除");
        }
        
        menuRepository.delete(menu);
    }
}
