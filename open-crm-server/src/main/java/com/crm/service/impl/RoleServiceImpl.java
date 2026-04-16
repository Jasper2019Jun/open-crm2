package com.crm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crm.entity.Role;
import com.crm.entity.RoleMenu;
import com.crm.mapper.RoleMapper;
import com.crm.mapper.RoleMenuMapper;
import com.crm.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {
    
    private final RoleMapper roleMapper;
    private final RoleMenuMapper roleMenuMapper;

    @Override
    public Page<Role> getRolePage(int page, int size, Map<String, Object> params) {
        Page<Role> rolePage = new Page<>(page, size);
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        
        if (params != null) {
            if (params.containsKey("roleName")) {
                String roleName = (String) params.get("roleName");
                if (roleName != null && !roleName.isEmpty()) {
                    wrapper.like(Role::getRoleName, roleName);
                }
            }
            if (params.containsKey("roleCode")) {
                String roleCode = (String) params.get("roleCode");
                if (roleCode != null && !roleCode.isEmpty()) {
                    wrapper.like(Role::getRoleCode, roleCode);
                }
            }
            if (params.containsKey("status")) {
                Integer status = (Integer) params.get("status");
                if (status != null) {
                    wrapper.eq(Role::getStatus, status);
                }
            }
        }
        
        wrapper.eq(Role::getDeleted, 0);
        wrapper.orderByDesc(Role::getCreateTime);
        
        return roleMapper.selectPage(rolePage, wrapper);
    }

    @Override
    public boolean saveRole(Role role) {
        return this.save(role);
    }

    @Override
    public boolean updateRole(Role role) {
        return this.updateById(role);
    }

    @Override
    @Transactional
    public boolean deleteRole(Long id) {
        // 软删除角色
        boolean deleted = this.removeById(id);
        if (deleted) {
            // 删除角色菜单关联
            LambdaQueryWrapper<RoleMenu> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RoleMenu::getRoleId, id);
            roleMenuMapper.delete(wrapper);
        }
        return deleted;
    }

    @Override
    public Role getRoleById(Long id) {
        return this.getById(id);
    }

    @Override
    @Transactional
    public boolean updateRoleMenus(Long roleId, List<Long> menuIds) {
        // 先删除原有关联
        LambdaQueryWrapper<RoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleMenu::getRoleId, roleId);
        roleMenuMapper.delete(wrapper);
        
        // 新增关联
        if (menuIds != null && !menuIds.isEmpty()) {
            // 去重处理，避免重复插入
            List<Long> uniqueMenuIds = menuIds.stream().distinct().collect(Collectors.toList());
            
            List<RoleMenu> roleMenus = uniqueMenuIds.stream()
                .map(menuId -> {
                    RoleMenu roleMenu = new RoleMenu();
                    roleMenu.setRoleId(roleId);
                    roleMenu.setMenuId(menuId);
                    return roleMenu;
                })
                .collect(Collectors.toList());
            for (RoleMenu roleMenu : roleMenus) {
                roleMenuMapper.insert(roleMenu);
            }
        }
        return true;
    }

    @Override
    public List<Long> getRoleMenuIds(Long roleId) {
        LambdaQueryWrapper<RoleMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RoleMenu::getRoleId, roleId);
        List<RoleMenu> roleMenus = roleMenuMapper.selectList(wrapper);
        return roleMenus.stream()
            .map(RoleMenu::getMenuId)
            .collect(Collectors.toList());
    }

    @Override
    public List<Role> getRolesByUserId(Long userId) {
        return roleMapper.selectRolesByUserId(userId);
    }
}
