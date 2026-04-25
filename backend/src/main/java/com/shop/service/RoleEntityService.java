package com.shop.service;

import com.shop.dto.RoleEntityRequest;
import com.shop.entity.Menu;
import com.shop.entity.RoleEntity;
import com.shop.repository.MenuRepository;
import com.shop.repository.RoleEntityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class RoleEntityService {
    
    private final RoleEntityRepository roleEntityRepository;
    private final MenuRepository menuRepository;
    
    public RoleEntityService(RoleEntityRepository roleEntityRepository,
                            MenuRepository menuRepository) {
        this.roleEntityRepository = roleEntityRepository;
        this.menuRepository = menuRepository;
    }
    
    public List<RoleEntity> getAllRoles() {
        return roleEntityRepository.findByEnabledTrue();
    }
    
    public RoleEntity getRoleById(Long id) {
        return roleEntityRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("角色不存在"));
    }
    
    public RoleEntity getRoleByCode(String code) {
        return roleEntityRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("角色不存在"));
    }
    
    @Transactional
    public RoleEntity createRole(RoleEntityRequest request) {
        if (roleEntityRepository.existsByCode(request.getCode())) {
            throw new RuntimeException("角色代码已存在");
        }
        
        RoleEntity role = new RoleEntity();
        role.setCode(request.getCode());
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        role.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        
        if (request.getMenuIds() != null && !request.getMenuIds().isEmpty()) {
            List<Menu> menus = menuRepository.findAllById(request.getMenuIds());
            role.setMenus(menus);
        }
        
        return roleEntityRepository.save(role);
    }
    
    @Transactional
    public RoleEntity updateRole(Long id, RoleEntityRequest request) {
        RoleEntity role = getRoleById(id);
        
        if (request.getName() != null) {
            role.setName(request.getName());
        }
        if (request.getDescription() != null) {
            role.setDescription(request.getDescription());
        }
        if (request.getEnabled() != null) {
            role.setEnabled(request.getEnabled());
        }
        
        if (request.getMenuIds() != null) {
            List<Menu> menus = menuRepository.findAllById(request.getMenuIds());
            role.setMenus(menus);
        }
        
        return roleEntityRepository.save(role);
    }
    
    @Transactional
    public void deleteRole(Long id) {
        RoleEntity role = getRoleById(id);
        roleEntityRepository.delete(role);
    }
    
    @Transactional
    public RoleEntity assignMenusToRole(Long roleId, List<Long> menuIds) {
        RoleEntity role = getRoleById(roleId);
        List<Menu> menus = menuRepository.findAllById(menuIds);
        role.setMenus(menus);
        return roleEntityRepository.save(role);
    }
}
