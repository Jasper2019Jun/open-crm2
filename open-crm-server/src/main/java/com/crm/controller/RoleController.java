package com.crm.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.entity.Role;
import com.crm.service.RoleService;
import com.crm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/role")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping("/page")
    public Result<Page<Role>> getRolePage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) String roleCode,
            @RequestParam(required = false) Integer status) {
        
        Map<String, Object> params = new java.util.HashMap<>();
        if (roleName != null) params.put("roleName", roleName);
        if (roleCode != null) params.put("roleCode", roleCode);
        if (status != null) params.put("status", status);
        
        Page<Role> rolePage = roleService.getRolePage(page, size, params);
        return Result.success(rolePage);
    }

    @GetMapping("/list")
    public Result<List<Role>> getRoleList() {
        List<Role> roles = roleService.list();
        return Result.success(roles);
    }

    @GetMapping("/info/{id}")
    public Result<Role> getRoleInfo(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        return Result.success(role);
    }

    @PostMapping("/save")
    public Result<Void> saveRole(@RequestBody Role role) {
        boolean saved = roleService.saveRole(role);
        if (saved) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    @PutMapping("/update")
    public Result<Void> updateRole(@RequestBody Role role) {
        boolean updated = roleService.updateRole(role);
        if (updated) {
            return Result.success();
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        boolean deleted = roleService.deleteRole(id);
        if (deleted) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    @GetMapping("/menu/{roleId}")
    public Result<List<Long>> getRoleMenuIds(@PathVariable Long roleId) {
        List<Long> menuIds = roleService.getRoleMenuIds(roleId);
        return Result.success(menuIds);
    }

    @PostMapping("/menu")
    public Result<Void> updateRoleMenus(@RequestBody Map<String, Object> params) {
        try {
            // 处理roleId的类型转换
            Object roleIdObj = params.get("roleId");
            Long roleId = null;
            if (roleIdObj instanceof Integer) {
                roleId = ((Integer) roleIdObj).longValue();
            } else if (roleIdObj instanceof Long) {
                roleId = (Long) roleIdObj;
            }
            
            // 处理menuIds的类型转换
            List<Long> menuIds = new java.util.ArrayList<>();
            Object menuIdsObj = params.get("menuIds");
            if (menuIdsObj instanceof List) {
                for (Object item : (List<?>) menuIdsObj) {
                    if (item instanceof Integer) {
                        menuIds.add(((Integer) item).longValue());
                    } else if (item instanceof Long) {
                        menuIds.add((Long) item);
                    } else if (item instanceof String) {
                        try {
                            menuIds.add(Long.parseLong((String) item));
                        } catch (NumberFormatException e) {
                            // 忽略无效的ID
                        }
                    }
                }
            }
            
            boolean updated = roleService.updateRoleMenus(roleId, menuIds);
            if (updated) {
                return Result.success();
            }
            return Result.error("更新权限失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新权限失败: " + e.getMessage());
        }
    }
}
