package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.Department;

import java.util.List;

/**
 * 部门表 Mapper 接口
 * 
 * 功能说明：
 * - 继承 MyBatis-Plus 的 BaseMapper，获得基础 CRUD 能力
 * - 提供 departments 表的数据访问层
 * - 自定义查询：根据用户 ID 查询部门列表
 * 
 * 自定义方法说明：
 * - selectDepartmentsByUserId() - 通过 user_department_relation 关联表查询用户的所有部门
 */
@Mapper
public interface DepartmentMapper extends BaseMapper<Department> {

    /**
     * 根据用户 ID 查询该用户所属的所有部门
     * 
     * 功能说明：
     * - 通过 user_department_relation 关联表进行多对多查询
     * - 自动过滤已逻辑删除的部门（deleted_at IS NULL）
     * - 支持一个用户属于多个部门的场景
     * 
     * @param userId 用户 ID
     * @return 部门列表，如果用户没有部门则返回空列表
     * 
     * SQL 查询逻辑：
     * SELECT d.* FROM departments d 
     * INNER JOIN user_department_relation ud ON d.id = ud.dept_id 
     * WHERE ud.user_id = #{userId} AND d.deleted_at IS NULL
     */
    @Select("SELECT d.* FROM departments d " +
            "INNER JOIN user_department_relation ud ON d.id = ud.dept_id " +
            "WHERE ud.user_id = #{userId} AND d.deleted_at IS NULL")
    List<Department> selectDepartmentsByUserId(@Param("userId") Long userId);
}
