package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.entity.User;

/**
 * 用户表 Mapper 接口
 * 
 * 功能说明：
 * - 继承 MyBatis-Plus 的 BaseMapper，获得基础 CRUD 能力
 * - 提供 users 表的数据访问层
 * 
 * 继承方法：
 * - insert(User entity) - 插入用户
 * - deleteById(Serializable id) - 根据 ID 删除
 * - updateById(User entity) - 根据 ID 更新
 * - selectById(Serializable id) - 根据 ID 查询
 * - selectList(Wrapper wrapper) - 条件查询列表
 * - 等等...
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
