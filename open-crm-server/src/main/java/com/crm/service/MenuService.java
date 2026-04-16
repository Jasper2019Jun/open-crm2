package com.crm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.crm.dto.MenuDTO;
import com.crm.entity.Menu;
import java.util.List;

public interface MenuService extends IService<Menu> {
    List<MenuDTO> getUserMenus(Long userId);
    List<MenuDTO> buildMenuTree(List<Menu> menus);
    List<Menu> getMenuTree();
    boolean saveMenu(Menu menu);
    boolean updateMenu(Menu menu);
    boolean deleteMenu(Long id);
    Menu getMenuById(Long id);
}
