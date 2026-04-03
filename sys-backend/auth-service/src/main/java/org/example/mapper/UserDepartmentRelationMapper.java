package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.entity.UserDepartmentRelation;

/**
 * 用户部门关联表 Mapper 接口
 * 
 * 功能说明：
 * - 继承 MyBatis-Plus 的 BaseMapper，获得基础 CRUD 能力
 * - 提供 user_department_relation 表的数据访问层
 * - 实现用户与部门的多对多关系管理
 * - 支持主部门标记（is_primary 字段）
 * 
 * 使用场景：
 * - 为用户分配部门
 * - 移除用户的部门
 * - 设置用户的主部门
 * - 查询用户的部门关联关系
 */
@Mapper
public interface UserDepartmentRelationMapper extends BaseMapper<UserDepartmentRelation> {
}
