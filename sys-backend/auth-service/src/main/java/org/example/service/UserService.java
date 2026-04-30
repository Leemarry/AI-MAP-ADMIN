package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.dto.UserCreateRequest;
import org.example.dto.UserPageRequest;
import org.example.dto.UserUpdateRequest;
import org.example.entity.Department;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.vo.UserDetailVO;
import org.example.vo.UserInfoVO;
import org.example.vo.UserSimpleVO;

import java.util.List;

/**
 * 用户服务接口
 * 
 * 功能说明：
 * - 提供用户信息查询功能
 * - 供其他微服务远程调用使用
 * - 所有查询结果不包含密码等敏感信息
 * 
 * 安全特性：
 * - 查询时不返回 password、salt 等敏感字段
 * - 使用 VO 对象封装返回结果
 * - 支持多种信息粒度（完整信息/简单信息）
 * 
 * 使用场景：
 * - 其他微服务获取用户信息
 * - 文件服务查询上传用户信息
 * - 批量查询用户基础信息
 */
public interface UserService {
    
    /**
     * 查询所有用户（不含密码）
     * 
     * 功能说明：
     * - 查询系统中所有正常用户
     * - 返回用户完整信息（不含密码）
     * - 按创建时间排序
     * 
     * 安全控制：
     * - 明确指定查询字段，不查询 password、salt
     * - 返回 UserInfoVO，不直接返回 User 实体
     * 
     * @return 用户信息列表
     */
    List<UserInfoVO> getAllUsers();
    
    /**
     * 根据用户 ID 查询用户信息
     * 
     * 功能说明：
     * - 根据主键 ID 查询单个用户
     * - 返回用户完整信息（不含密码）
     * 
     * @param userId 用户 ID
     * @return 用户信息，用户不存在时返回 null
     */
    UserInfoVO getUserById(Long userId);
    
    /**
     * 批量根据用户 ID 集合查询用户信息
     * 
     * 功能说明：
     * - 一次性查询多个用户
     * - 仅返回 id + username 两个字段
     * - 供其他微服务批量获取用户基础信息
     * 
     * 性能优化：
     * - 单次 SQL 批量查询，避免 N+1 查询
     * - 仅查询必要字段，减少数据传输
     * 
     * @param userIds 用户 ID 列表
     * @return 用户简单信息列表
     */
    List<UserSimpleVO> getUsersByIds(List<Long> userIds);
    
    /**
     * 获取用户的角色列表
     * 
     * 功能说明：
     * - 通过 user_role_relation 关联表查询
     * - 返回该用户拥有的所有角色
     * - 自动过滤已删除的角色
     * 
     * @param userId 用户 ID
     * @return 角色列表
     */
    List<Role> getUserRoles(Long userId);
    
    /**
     * 获取用户的部门列表
     * 
     * 功能说明：
     * - 通过 user_department_relation 关联表查询
     * - 返回该用户所属的所有部门
     * - 支持一个用户属于多个部门
     * - 自动过滤已删除的部门
     * 
     * @param userId 用户 ID
     * @return 部门列表
     */
    List<Department> getUserDepartments(Long userId);
    
    /**
     * 分页查询用户列表
     */
    Page<UserDetailVO> pageUsers(UserPageRequest request);
    
    /**
     * 创建用户
     */
    User createUser(UserCreateRequest request);
    
    /**
     * 更新用户
     */
    void updateUser(Long userId, UserUpdateRequest request);
    
    /**
     * 删除用户
     */
    void deleteUser(Long userId);
    
    /**
     * 获取用户详情（包含头像URL）
     */
    UserDetailVO getUserDetailById(Long userId);

    /**
     * 为用户分配角色
     */
    void assignRoles(Long userId, List<Long> roleIds);
}
