package com.crm.controller;

import com.crm.entity.Menu;
import com.crm.service.MenuService;
import com.crm.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuService menuService;

    @GetMapping("/list")
    public Result<List<Menu>> getMenuList() {
        List<Menu> menus = menuService.list();
        return Result.success(menus);
    }

    @GetMapping("/tree")
    public Result<List<Menu>> getMenuTree() {
        List<Menu> menuTree = menuService.getMenuTree();
        return Result.success(menuTree);
    }

    @PostMapping("/save")
    public Result<Void> saveMenu(@RequestBody Menu menu) {
        boolean saved = menuService.saveMenu(menu);
        if (saved) {
            return Result.success();
        }
        return Result.error("保存失败");
    }

    @PutMapping("/update")
    public Result<Void> updateMenu(@RequestBody Menu menu) {
        boolean updated = menuService.updateMenu(menu);
        if (updated) {
            return Result.success();
        }
        return Result.error("更新失败");
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteMenu(@PathVariable Long id) {
        boolean deleted = menuService.deleteMenu(id);
        if (deleted) {
            return Result.success();
        }
        return Result.error("删除失败");
    }

    @GetMapping("/info/{id}")
    public Result<Menu> getMenuInfo(@PathVariable Long id) {
        Menu menu = menuService.getMenuById(id);
        return Result.success(menu);
    }
}
