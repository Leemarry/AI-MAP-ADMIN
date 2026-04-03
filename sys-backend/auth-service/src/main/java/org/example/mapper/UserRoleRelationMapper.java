package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.entity.UserRoleRelation;

/**
 * 用户角色关联表 Mapper 接口
 * 
 * 功能说明：
 * - 继承 MyBatis-Plus 的 BaseMapper，获得基础 CRUD 能力
 * - 提供 user_role_relation 表的数据访问层
 * - 实现用户与角色的多对多关系管理
 * 
 * 使用场景：
 * - 为用户分配角色
 * - 移除用户的角色
 * - 查询用户的角色关联关系
 */
@Mapper
public interface UserRoleRelationMapper extends BaseMapper<UserRoleRelation> {
}
