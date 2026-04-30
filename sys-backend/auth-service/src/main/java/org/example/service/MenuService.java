package org.example.service;

import org.example.dto.MenuCreateRequest;
import org.example.dto.MenuUpdateRequest;
import org.example.entity.Menu;
import org.example.vo.MenuTreeVO;
import org.example.vo.MenuVO;

import java.util.List;

/**
 * 菜单服务接口
 */
public interface MenuService {
    /** 查询菜单树 */
    List<MenuVO> getMenuTree();
    /** 根据ID查询菜单 */
    MenuVO getMenuById(Long id);
    /** 创建菜单 */
    Menu createMenu(MenuCreateRequest request);
    /** 更新菜单 */
    void updateMenu(Long id, MenuUpdateRequest request);
    /** 删除菜单（软删除，级联子菜单） */
    void deleteMenu(Long id);
    /** 查询菜单树（用于角色权限分配） */
    List<MenuTreeVO> getMenuTreeForAssign();
    /** 根据角色ID列表查询用户菜单树 */
    List<MenuVO> getUserMenuTree(List<Long> roleIds);
}
