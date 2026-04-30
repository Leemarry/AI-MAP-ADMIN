package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.CompanyMenu;

import java.util.List;

/**
 * 公司菜单授权Mapper接口
 */
@Mapper
public interface CompanyMenuMapper extends BaseMapper<CompanyMenu> {

    /**
     * 根据公司ID查询菜单ID列表
     */
    @Select("SELECT menu_id FROM sys_company_menu WHERE company_id = #{companyId}")
    List<Long> selectMenuIdsByCompanyId(@Param("companyId") Long companyId);

    /**
     * 根据公司ID删除关联（物理删除，用于重新分配）
     */
    @Delete("DELETE FROM sys_company_menu WHERE company_id = #{companyId}")
    int deleteByCompanyId(@Param("companyId") Long companyId);
}
