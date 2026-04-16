package com.crm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.crm.entity.Role;
import com.crm.entity.RoleMenu;
import java.util.List;
import java.util.Map;

public interface RoleService extends IService<Role> {
    
    Page<Role> getRolePage(int page, int size, Map<String, Object> params);
    
    boolean saveRole(Role role);
    
    boolean updateRole(Role role);
    
    boolean deleteRole(Long id);
    
    Role getRoleById(Long id);
    
    boolean updateRoleMenus(Long roleId, List<Long> menuIds);
    
    List<Long> getRoleMenuIds(Long roleId);
    
    List<Role> getRolesByUserId(Long userId);
}
