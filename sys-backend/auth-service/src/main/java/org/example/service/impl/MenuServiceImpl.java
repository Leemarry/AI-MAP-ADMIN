package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.dto.MenuCreateRequest;
import org.example.dto.MenuUpdateRequest;
import org.example.entity.Menu;
import org.example.mapper.MenuMapper;
import org.example.mapper.RoleMenuMapper;
import org.example.service.MenuService;
import org.example.utils.LogUtils;
import org.example.vo.MenuTreeVO;
import org.example.vo.MenuVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务实现
 */
@Service
public class MenuServiceImpl implements MenuService {

    @Autowired
    private MenuMapper menuMapper;

    @Autowired
    private RoleMenuMapper roleMenuMapper;

    @Override
    public List<MenuVO> getMenuTree() {
        List<Menu> allMenus = menuMapper.selectAllEnabledMenus();
        return buildMenuTree(allMenus);
    }

    @Override
    public MenuVO getMenuById(Long id) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) {
            return null;
        }
        return convertToVO(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Menu createMenu(MenuCreateRequest request) {
        checkMenuCodeUnique(request.getMenuCode(), null);
        Menu menu = new Menu();
        BeanUtils.copyProperties(request, menu);
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        if (menu.getSort() == null) {
            menu.setSort(100);
        }
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        menuMapper.insert(menu);
        return menu;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMenu(Long id, MenuUpdateRequest request) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new RuntimeException("菜单不存在");
        }
        if (request.getMenuCode() != null && !request.getMenuCode().equals(menu.getMenuCode())) {
            checkMenuCodeUnique(request.getMenuCode(), id);
        }
        if (request.getParentId() != null) {
            if (request.getParentId().equals(id)) {
                throw new RuntimeException("父菜单不能是自己");
            }
            menu.setParentId(request.getParentId());
        }
        if (request.getMenuName() != null) {
            menu.setMenuName(request.getMenuName());
        }
        if (request.getMenuCode() != null) {
            menu.setMenuCode(request.getMenuCode());
        }
        if (request.getMenuType() != null) {
            menu.setMenuType(request.getMenuType());
        }
        if (request.getPath() != null) {
            menu.setPath(request.getPath());
        }
        if (request.getIcon() != null) {
            menu.setIcon(request.getIcon());
        }
        if (request.getSort() != null) {
            menu.setSort(request.getSort());
        }
        if (request.getStatus() != null) {
            menu.setStatus(request.getStatus());
        }
        menuMapper.updateById(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMenu(Long id) {
        Menu menu = menuMapper.selectById(id);
        if (menu == null) {
            throw new RuntimeException("菜单不存在");
        }
        roleMenuMapper.deleteByMenuId(id);
        cascadeDeleteChildren(id);
        menuMapper.deleteById(id);
    }

    @Override
    public List<MenuTreeVO> getMenuTreeForAssign() {
        List<Menu> allMenus = menuMapper.selectAllEnabledMenus();
        return buildMenuTreeVO(allMenus);
    }

    @Override
    public List<MenuVO> getUserMenuTree(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Menu> menus = menuMapper.selectMenusByRoleIds(roleIds);
        return buildMenuTree(menus);
    }

    private void cascadeDeleteChildren(Long parentId) {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Menu::getParentId, parentId);
        List<Menu> children = menuMapper.selectList(wrapper);
        for (Menu child : children) {
            roleMenuMapper.deleteByMenuId(child.getId());
            cascadeDeleteChildren(child.getId());
            menuMapper.deleteById(child.getId());
        }
    }

    private void checkMenuCodeUnique(String menuCode, Long excludeId) {
        if (!StringUtils.hasText(menuCode)) {
            return;
        }
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Menu::getMenuCode, menuCode);
        if (excludeId != null) {
            wrapper.ne(Menu::getId, excludeId);
        }
        if (menuMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("菜单编码已存在");
        }
    }

    private List<MenuVO> buildMenuTree(List<Menu> menus) {
        List<MenuVO> vos = menus.stream().map(this::convertToVO).collect(Collectors.toList());
        List<MenuVO> tree = new ArrayList<>();
        for (MenuVO vo : vos) {
            if (vo.getParentId() == null || vo.getParentId() == 0) {
                tree.add(vo);
            }
        }
        for (MenuVO vo : tree) {
            vo.setChildren(findChildren(vo.getId(), vos));
        }
        return tree;
    }

    private List<MenuVO> findChildren(Long parentId, List<MenuVO> allMenus) {
        List<MenuVO> children = new ArrayList<>();
        for (MenuVO menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                children.add(menu);
                menu.setChildren(findChildren(menu.getId(), allMenus));
            }
        }
        return children;
    }

    private List<MenuTreeVO> buildMenuTreeVO(List<Menu> menus) {
        List<MenuTreeVO> vos = menus.stream().map(m -> {
            MenuTreeVO vo = new MenuTreeVO();
            vo.setId(m.getId());
            vo.setParentId(m.getParentId());
            vo.setMenuName(m.getMenuName());
            vo.setMenuCode(m.getMenuCode());
            vo.setMenuType(m.getMenuType());
            return vo;
        }).collect(Collectors.toList());
        List<MenuTreeVO> tree = new ArrayList<>();
        for (MenuTreeVO vo : vos) {
            if (vo.getParentId() == null || vo.getParentId() == 0) {
                tree.add(vo);
            }
        }
        for (MenuTreeVO vo : tree) {
            vo.setChildren(findTreeChildren(vo.getId(), vos));
        }
        return tree;
    }

    private List<MenuTreeVO> findTreeChildren(Long parentId, List<MenuTreeVO> allMenus) {
        List<MenuTreeVO> children = new ArrayList<>();
        for (MenuTreeVO menu : allMenus) {
            if (parentId.equals(menu.getParentId())) {
                children.add(menu);
                menu.setChildren(findTreeChildren(menu.getId(), allMenus));
            }
        }
        return children;
    }

    private MenuVO convertToVO(Menu menu) {
        MenuVO vo = new MenuVO();
        BeanUtils.copyProperties(menu, vo);
        return vo;
    }
}
