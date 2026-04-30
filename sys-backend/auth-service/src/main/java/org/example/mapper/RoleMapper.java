package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.Role;

import java.util.List;

/**
 * 角色表 Mapper 接口
 * 
 * 功能说明：
 * - 继承 MyBatis-Plus 的 BaseMapper，获得基础 CRUD 能力
 * - 提供 roles 表的数据访问层
 * - 自定义查询：根据用户 ID 查询角色列表
 * 
 * 自定义方法说明：
 * - selectRolesByUserId() - 通过 user_role_relation 关联表查询用户的所有角色
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * 根据用户 ID 查询该用户拥有的所有角色
     * 
     * 功能说明：
     * - 通过 user_role_relation 关联表进行多对多查询
     * - 自动过滤已逻辑删除的角色（deleted_at IS NULL）
     * 
     * @param userId 用户 ID
     * @return 角色列表，如果用户没有角色则返回空列表
     * 
     * SQL 查询逻辑：
     * SELECT r.* FROM roles r 
     * INNER JOIN user_role_relation ur ON r.id = ur.role_id 
     * WHERE ur.user_id = #{userId} AND r.status = 1 AND r.deleted_at IS NULL
     */
    @Select("SELECT r.* FROM roles r " +
            "INNER JOIN user_role_relation ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.status = 1 AND r.deleted_at IS NULL")
    List<Role> selectRolesByUserId(@Param("userId") Long userId);

    /**
     * 根据公司ID查询角色列表
     */
    @Select("SELECT * FROM roles WHERE company_id = #{companyId} AND status = 1 AND deleted_at IS NULL ORDER BY sort ASC")
    List<Role> selectRolesByCompanyId(@Param("companyId") Long companyId);

    /**
     * 查询所有角色（含全局角色和指定公司角色）
     */
    @Select("SELECT * FROM roles WHERE status = 1 AND deleted_at IS NULL ORDER BY sort ASC")
    List<Role> selectAllRoles();
}
