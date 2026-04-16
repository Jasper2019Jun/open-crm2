package com.crm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crm.dto.MenuDTO;
import com.crm.entity.Menu;
import com.crm.mapper.MenuMapper;
import com.crm.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {
    
    private final MenuMapper menuMapper;

    @Override
    public List<MenuDTO> getUserMenus(Long userId) {
        List<Menu> menus = menuMapper.selectMenusByUserId(userId);
        return buildMenuTree(menus);
    }

    @Override
    public List<MenuDTO> buildMenuTree(List<Menu> menus) {
        if (menus == null || menus.isEmpty()) {
            return new ArrayList<>();
        }
        
        List<MenuDTO> menuDTOs = menus.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        Map<Long, List<MenuDTO>> parentMap = new HashMap<>();
        List<MenuDTO> rootMenus = new ArrayList<>();
        
        for (MenuDTO menu : menuDTOs) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                rootMenus.add(menu);
            } else {
                parentMap.computeIfAbsent(menu.getParentId(), k -> new ArrayList<>()).add(menu);
            }
        }
        
        for (MenuDTO menu : rootMenus) {
            setChildren(menu, parentMap);
        }
        
        rootMenus.sort(Comparator.comparing(MenuDTO::getSort, Comparator.nullsLast(Comparator.naturalOrder())));
        
        return rootMenus;
    }
    
    private void setChildren(MenuDTO parent, Map<Long, List<MenuDTO>> parentMap) {
        List<MenuDTO> children = parentMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            children.sort(Comparator.comparing(MenuDTO::getSort, Comparator.nullsLast(Comparator.naturalOrder())));
            parent.setChildren(children);
            for (MenuDTO child : children) {
                setChildren(child, parentMap);
            }
        }
    }
    
    @Override
    public List<Menu> getMenuTree() {
        List<Menu> menus = this.list();
        return buildMenuList(menus);
    }

    @Override
    public boolean saveMenu(Menu menu) {
        return this.save(menu);
    }

    @Override
    public boolean updateMenu(Menu menu) {
        return this.updateById(menu);
    }

    @Override
    public boolean deleteMenu(Long id) {
        return this.removeById(id);
    }

    @Override
    public Menu getMenuById(Long id) {
        return this.getById(id);
    }

    private List<Menu> buildMenuList(List<Menu> menus) {
        if (menus == null || menus.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, List<Menu>> parentMap = new HashMap<>();
        List<Menu> rootMenus = new ArrayList<>();

        for (Menu menu : menus) {
            if (menu.getParentId() == null || menu.getParentId() == 0) {
                rootMenus.add(menu);
            } else {
                parentMap.computeIfAbsent(menu.getParentId(), k -> new ArrayList<>()).add(menu);
            }
        }

        for (Menu menu : rootMenus) {
            setMenuChildren(menu, parentMap);
        }

        rootMenus.sort(Comparator.comparing(Menu::getSort, Comparator.nullsLast(Comparator.naturalOrder())));

        return rootMenus;
    }

    private void setMenuChildren(Menu parent, Map<Long, List<Menu>> parentMap) {
        List<Menu> children = parentMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            children.sort(Comparator.comparing(Menu::getSort, Comparator.nullsLast(Comparator.naturalOrder())));
            parent.setChildren(children);
            for (Menu child : children) {
                setMenuChildren(child, parentMap);
            }
        }
    }

    private MenuDTO convertToDTO(Menu menu) {
        MenuDTO dto = new MenuDTO();
        BeanUtils.copyProperties(menu, dto);
        return dto;
    }
}
