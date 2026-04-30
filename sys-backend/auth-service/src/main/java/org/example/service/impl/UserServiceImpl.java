package org.example.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.common.Result;
import org.example.dto.UserCreateRequest;
import org.example.dto.UserPageRequest;
import org.example.dto.UserUpdateRequest;
import org.example.entity.Department;
import org.example.entity.Company;
import org.example.entity.File;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.entity.UserRoleRelation;
import org.example.feign.FileServiceClient;
import org.example.mapper.CompanyMapper;
import org.example.mapper.DepartmentMapper;
import org.example.mapper.RoleMapper;
import org.example.mapper.UserMapper;
import org.example.mapper.UserRoleRelationMapper;
import org.example.service.UserService;
import org.example.utils.LogUtils;
import org.example.vo.UserDetailVO;
import org.example.vo.UserInfoVO;
import org.example.vo.UserSimpleVO;
import org.springframework.beans.BeanUtils;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private DepartmentMapper departmentMapper;

    @Autowired
    private CompanyMapper companyMapper;

    @Autowired
    private UserRoleRelationMapper userRoleRelationMapper;

    @Autowired
    private FileServiceClient fileServiceClient;

    @Override
    public List<UserInfoVO> getAllUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(User::getId, User::getUsername, User::getNickname,
                      User::getEmail, User::getPhone, User::getAvatar,
                      User::getGender, User::getUserType);
        List<User> users = userMapper.selectList(wrapper);
        return users.stream().map(this::convertToUserInfoVO).collect(Collectors.toList());
    }

    @Override
    public UserInfoVO getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        return convertToUserInfoVO(user);
    }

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

    @Override
    public List<Role> getUserRoles(Long userId) {
        return roleMapper.selectRolesByUserId(userId);
    }

    @Override
    public List<Department> getUserDepartments(Long userId) {
        return departmentMapper.selectDepartmentsByUserId(userId);
    }

    @Override
    public Page<UserDetailVO> pageUsers(UserPageRequest request) {
        Page<User> page = new Page<>(request.getPage(), request.getSize());
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(request.getUsername())) {
            wrapper.like(User::getUsername, request.getUsername());
        }
        if (StringUtils.hasText(request.getNickname())) {
            wrapper.like(User::getNickname, request.getNickname());
        }
        if (request.getStatus() != null) {
            wrapper.eq(User::getStatus, request.getStatus());
        }
        if (request.getGender() != null) {
            wrapper.eq(User::getGender, request.getGender());
        }
        if (request.getUserType() != null) {
            wrapper.eq(User::getUserType, request.getUserType());
        }
        if (request.getCompanyId() != null) {
            wrapper.eq(User::getCompanyId, request.getCompanyId());
        }
        wrapper.orderByDesc(User::getCreatedAt);
        
        Page<User> userPage = userMapper.selectPage(page, wrapper);
        
        Page<UserDetailVO> resultPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        
        List<UserDetailVO> detailVOs = userPage.getRecords().stream()
                .map(this::convertToUserDetailVO)
                .collect(Collectors.toList());
        
        List<Long> avatarIds = detailVOs.stream()
                .map(UserDetailVO::getAvatar)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (!CollectionUtils.isEmpty(avatarIds)) {
            try {
                Map<Long, String> previewUrlMap = new HashMap<>();
                try {
                    Result<Map<Long, String>> previewResult = fileServiceClient.getPreviewUrls(avatarIds);
                    if (previewResult != null && previewResult.isSuccess() && previewResult.getData() != null) {
                        previewUrlMap = previewResult.getData();
                    }
                } catch (Exception e) {
                    LogUtils.error(UserServiceImpl.class, "批量获取头像URL失败: " + e.getMessage());
                }

                for (UserDetailVO vo : detailVOs) {
                    if (vo.getAvatar() != null) {
                        String avatarUrl = previewUrlMap.get(vo.getAvatar());
                        if (avatarUrl != null) {
                            vo.setAvatarUrl(avatarUrl);
                        }
                    }
                }
            } catch (Exception e) {
                LogUtils.error(UserServiceImpl.class, "批量查询文件失败: " + e.getMessage());
            }
        }

        for (UserDetailVO vo : detailVOs) {
            if (vo.getCompanyId() != null) {
                Company company = companyMapper.selectById(vo.getCompanyId());
                if (company != null) {
                    vo.setCompanyName(company.getCompanyName());
                }
            }
            List<Role> roles = roleMapper.selectRolesByUserId(vo.getId());
            if (roles != null && !roles.isEmpty()) {
                vo.setRoleNames(roles.stream().map(Role::getRoleName).collect(Collectors.toList()));
            }
        }
        
        resultPage.setRecords(detailVOs);
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User createUser(UserCreateRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        if (request.getCompanyId() != null) {
            wrapper.eq(User::getCompanyId, request.getCompanyId());
        }
        if (userMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("该公司下用户名已存在");
        }

        if (request.getEmail() != null && !request.getEmail().isEmpty()) {
            wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getEmail, request.getEmail());
            if (userMapper.selectCount(wrapper) > 0) {
                throw new RuntimeException("该邮箱已被注册，请更换邮箱！");
            }
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setGender(request.getGender());
        user.setUserType(request.getUserType() != null ? request.getUserType() : 2);
        user.setStatus(1);
        user.setAvatar(request.getAvatar());
        user.setCompanyId(request.getCompanyId());
        
        String salt = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        user.setSalt(salt);
        user.setPassword(DigestUtil.md5Hex(request.getPassword() + salt));
        
        userMapper.insert(user);

        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            for (Long roleId : request.getRoleIds()) {
                UserRoleRelation relation = new UserRoleRelation();
                relation.setUserId(user.getId());
                relation.setRoleId(roleId);
                relation.setCreatedAt(now);
                relation.setUpdatedAt(now);
                userRoleRelationMapper.insert(relation);
            }
        }

        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long userId, UserUpdateRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getEmail, request.getEmail());
            if (userMapper.selectCount(wrapper) > 0) {
                throw new RuntimeException("该邮箱已被注册，请更换邮箱！");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getUserType() != null) {
            user.setUserType(request.getUserType());
        }
        if (request.getStatus() != null) {
            user.setStatus(request.getStatus());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getCompanyId() != null) {
            user.setCompanyId(request.getCompanyId());
        }

        userMapper.updateById(user);

        if (request.getRoleIds() != null) {
            LambdaQueryWrapper<UserRoleRelation> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(UserRoleRelation::getUserId, userId);
            userRoleRelationMapper.delete(deleteWrapper);
            if (!request.getRoleIds().isEmpty()) {
                LocalDateTime now = LocalDateTime.now();
                for (Long roleId : request.getRoleIds()) {
                    UserRoleRelation relation = new UserRoleRelation();
                    relation.setUserId(userId);
                    relation.setRoleId(roleId);
                    relation.setCreatedAt(now);
                    relation.setUpdatedAt(now);
                    userRoleRelationMapper.insert(relation);
                }
            }
        }
    }

    @Override
    @GlobalTransactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (user.getAvatar() != null) {
            try {
                fileServiceClient.deleteFilesByIds(Collections.singletonList(user.getAvatar()));
            } catch (Exception e) {
                LogUtils.error(UserServiceImpl.class, "删除用户头像失败: " + e.getMessage());
                throw new RuntimeException("删除用户头像失败");
            }
        }

        LambdaQueryWrapper<UserRoleRelation> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRoleRelation::getUserId, userId);
        userRoleRelationMapper.delete(urWrapper);

        userMapper.deleteById(userId);
    }

    @Override
    public UserDetailVO getUserDetailById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        
        UserDetailVO vo = convertToUserDetailVO(user);

        if (user.getCompanyId() != null) {
            Company company = companyMapper.selectById(user.getCompanyId());
            if (company != null) {
                vo.setCompanyName(company.getCompanyName());
            }
        }
        List<Role> roles = roleMapper.selectRolesByUserId(userId);
        if (roles != null && !roles.isEmpty()) {
            vo.setRoleNames(roles.stream().map(Role::getRoleName).collect(Collectors.toList()));
        }
        
        if (user.getAvatar() != null) {
            try {
                Result<String> previewResult = fileServiceClient.getPreviewUrl(user.getAvatar());
                if (previewResult != null && previewResult.isSuccess()) {
                    vo.setAvatarUrl(previewResult.getData());
                }
            } catch (Exception e) {
                LogUtils.error(UserServiceImpl.class, "获取头像URL失败: " + e.getMessage());
            }
        }
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        LambdaQueryWrapper<UserRoleRelation> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(UserRoleRelation::getUserId, userId);
        userRoleRelationMapper.delete(deleteWrapper);
        if (roleIds != null && !roleIds.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            for (Long roleId : roleIds) {
                UserRoleRelation relation = new UserRoleRelation();
                relation.setUserId(userId);
                relation.setRoleId(roleId);
                relation.setCreatedAt(now);
                relation.setUpdatedAt(now);
                userRoleRelationMapper.insert(relation);
            }
        }
    }

    private UserInfoVO convertToUserInfoVO(User user) {
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    private UserSimpleVO convertToUserSimpleVO(User user) {
        UserSimpleVO vo = new UserSimpleVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        return vo;
    }

    private UserDetailVO convertToUserDetailVO(User user) {
        UserDetailVO vo = new UserDetailVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
