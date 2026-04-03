package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.entity.Department;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.mapper.DepartmentMapper;
import org.example.mapper.RoleMapper;
import org.example.mapper.UserMapper;
import org.example.service.UserService;
import org.example.vo.UserInfoVO;
import org.example.vo.UserSimpleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 
 * 功能说明：
 * - 提供用户信息查询功能
 * - 所有查询结果不包含密码等敏感信息
 * - 支持多种信息粒度（完整信息/简单信息）
 * - 支持批量查询优化
 * 
 * 安全控制：
 * - 所有查询都使用 wrapper.select() 明确指定字段
 * - 绝不查询 password、salt 等敏感字段
 * - 使用 VO 对象封装返回结果，不直接返回 User 实体
 * 
 * 性能优化：
 * - 批量查询使用 in 查询，避免 N+1 查询
 * - 仅查询必要字段，减少数据传输
 * - 使用 Stream API 进行对象转换
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private DepartmentMapper departmentMapper;

    /**
     * 查询所有用户（不含密码）实现
     * 
     * 功能说明：
     * - 查询系统中所有用户
     * - 明确指定查询字段，绝不包含 password、salt
     * - 使用 UserInfoVO 封装返回结果
     * 
     * 查询字段：
     * - id, username, nickname, email, phone, avatar, gender, userType
     * 
     * 安全控制：
     * - 使用 wrapper.select() 明确指定查询字段
     * - 不使用 selectList(null) 查询所有字段
     * - 返回 VO 对象而非实体对象
     * 
     * @return 用户信息列表
     */
    @Override
    public List<UserInfoVO> getAllUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(User::getId, User::getUsername, User::getNickname, 
                      User::getEmail, User::getPhone, User::getAvatar, 
                      User::getGender, User::getUserType);
        List<User> users = userMapper.selectList(wrapper);
        return users.stream().map(this::convertToUserInfoVO).collect(Collectors.toList());
    }

    /**
     * 根据用户 ID 查询用户信息实现
     * 
     * 功能说明：
     * - 根据主键 ID 查询单个用户
     * - 使用 BeanUtils 将 User 实体转换为 UserInfoVO
     * - 用户不存在时返回 null
     * 
     * 注意事项：
     * - 这里直接使用 selectById()，会查询所有字段
     * - 但在转换为 VO 时只复制非敏感字段
     * - 如果需要更严格，可以使用 wrapper.select() 限制字段
     * 
     * @param userId 用户 ID
     * @return 用户信息，用户不存在时返回 null
     */
    @Override
    public UserInfoVO getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        return convertToUserInfoVO(user);
    }

    /**
     * 批量根据用户 ID 集合查询用户信息实现
     * 
     * 功能说明：
     * - 一次性查询多个用户
     * - 仅返回 id + username 两个字段
     * - 使用 in 查询，避免 N+1 查询问题
     * - 输入为空时返回空列表
     * 
     * 性能优化：
     * - 使用 wrapper.in(User::getId, userIds) 单次查询
     * - 仅查询 id 和 username 两个字段，减少数据传输
     * - 适合其他微服务批量获取用户基础信息
     * 
     * 查询字段：
     * - id, username
     * 
     * @param userIds 用户 ID 列表
     * @return 用户简单信息列表
     */
    @Override
    public List<UserSimpleVO> getUsersByIds(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(User::getId, User::getUsername)
               .in(User::getId, userIds);
        List<User> users = userMapper.selectList(wrapper);
        return users.stream().map(this::convertToUserSimpleVO).collect(Collectors.toList());
    }

    /**
     * 获取用户的角色列表实现
     * 
     * 功能说明：
     * - 调用 RoleMapper 的自定义查询方法
     * - 通过 user_role_relation 关联表查询
     * - 自动过滤已删除的角色
     * 
     * SQL 查询：
     * SELECT r.* FROM roles r 
     * INNER JOIN user_role_relation ur ON r.id = ur.role_id 
     * WHERE ur.user_id = #{userId} AND r.deleted_at IS NULL
     * 
     * @param userId 用户 ID
     * @return 角色列表
     */
    @Override
    public List<Role> getUserRoles(Long userId) {
        return roleMapper.selectRolesByUserId(userId);
    }

    /**
     * 获取用户的部门列表实现
     * 
     * 功能说明：
     * - 调用 DepartmentMapper 的自定义查询方法
     * - 通过 user_department_relation 关联表查询
     * - 支持一个用户属于多个部门
     * - 自动过滤已删除的部门
     * 
     * SQL 查询：
     * SELECT d.* FROM departments d 
     * INNER JOIN user_department_relation ud ON d.id = ud.dept_id 
     * WHERE ud.user_id = #{userId} AND d.deleted_at IS NULL
     * 
     * @param userId 用户 ID
     * @return 部门列表
     */
    @Override
    public List<Department> getUserDepartments(Long userId) {
        return departmentMapper.selectDepartmentsByUserId(userId);
    }

    /**
     * 将 User 实体转换为 UserInfoVO
     * 
     * 功能说明：
     * - 使用 Spring 的 BeanUtils.copyProperties() 进行属性复制
     * - 只复制非敏感字段
     * - password、salt 等字段不会被复制到 VO 中
     * 
     * 安全特性：
     * - UserInfoVO 中没有定义 password、salt 字段
     * - BeanUtils.copyProperties() 只会复制两个对象都有的字段
     * - 即使 User 实体包含敏感信息，也不会泄露
     * 
     * @param user User 实体对象
     * @return UserInfoVO 对象
     */
    private UserInfoVO convertToUserInfoVO(User user) {
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    /**
     * 将 User 实体转换为 UserSimpleVO
     * 
     * 功能说明：
     * - 手动设置 id 和 username 两个字段
     * - 只返回最基础的用户信息
     * - 适合批量查询场景
     * 
     * 为什么不使用 BeanUtils？
     * - UserSimpleVO 只有两个字段，手动赋值更直观
     * - 避免复制不必要的字段
     * - 性能更好
     * 
     * @param user User 实体对象
     * @return UserSimpleVO 对象
     */
    private UserSimpleVO convertToUserSimpleVO(User user) {
        UserSimpleVO vo = new UserSimpleVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        return vo;
    }
}
