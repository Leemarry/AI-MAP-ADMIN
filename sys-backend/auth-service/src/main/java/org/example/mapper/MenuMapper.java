package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.Menu;

import java.util.List;

/**
 * 菜单Mapper接口
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {

    /**
     * 根据角色ID列表查询菜单
     */
    @Select("<script>" +
            "SELECT DISTINCT m.* FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "WHERE rm.role_id IN " +
            "<foreach item='id' collection='roleIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND m.deleted_at IS NULL AND m.status = 1 " +
            "ORDER BY m.sort ASC" +
            "</script>")
    List<Menu> selectMenusByRoleIds(@Param("roleIds") List<Long> roleIds);

    /**
     * 查询所有启用的菜单（排序）
     */
    @Select("SELECT * FROM sys_menu WHERE deleted_at IS NULL AND status = 1 ORDER BY sort ASC")
    List<Menu> selectAllEnabledMenus();
}
