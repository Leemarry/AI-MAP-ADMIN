package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.dto.RoleCreateRequest;
import org.example.dto.RolePageRequest;
import org.example.dto.RoleUpdateRequest;
import org.example.entity.Company;
import org.example.entity.Role;
import org.example.mapper.CompanyMapper;
import org.example.entity.UserRoleRelation;
import org.example.mapper.RoleMapper;
import org.example.mapper.RoleMenuMapper;
import org.example.mapper.UserRoleRelationMapper;
import org.example.service.RoleService;
import org.example.utils.LogUtils;
import org.example.vo.RoleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色服务实现
 */
@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private CompanyMapper companyMapper;

    @Autowired
    private RoleMenuMapper roleMenuMapper;

    @Autowired
    private UserRoleRelationMapper userRoleRelationMapper;

    @Override
    public Page<RoleVO> pageRoles(RolePageRequest request) {
        Page<Role> page = new Page<>(request.getPage(), request.getSize());
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(request.getRoleName())) {
            wrapper.like(Role::getRoleName, request.getRoleName());
        }
        if (StringUtils.hasText(request.getRoleCode())) {
            wrapper.like(Role::getRoleCode, request.getRoleCode());
        }
        if (request.getCompanyId() != null) {
            wrapper.and(w -> w.eq(Role::getCompanyId, request.getCompanyId())
                    .or().isNull(Role::getCompanyId));
        }
        wrapper.orderByAsc(Role::getSort);
        Page<Role> rolePage = roleMapper.selectPage(page, wrapper);
        Page<RoleVO> resultPage = new Page<>(rolePage.getCurrent(), rolePage.getSize(), rolePage.getTotal());
        List<RoleVO> vos = rolePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        resultPage.setRecords(vos);
        return resultPage;
    }

    @Override
    public List<RoleVO> listRoles(Long companyId) {
        List<Role> roles;
        if (companyId != null) {
            roles = roleMapper.selectRolesByCompanyId(companyId);
        } else {
            roles = roleMapper.selectAllRoles();
        }
        return roles.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public RoleVO getRoleById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            return null;
        }
        RoleVO vo = convertToVO(role);
        vo.setMenuIds(roleMenuMapper.selectMenuIdsByRoleId(id));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Role createRole(RoleCreateRequest request) {
        checkRoleCodeUnique(request.getRoleCode(), null);
        Role role = new Role();
        BeanUtils.copyProperties(request, role);
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        if (role.getSort() == null) {
            role.setSort(100);
        }
        roleMapper.insert(role);
        return role;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long id, RoleUpdateRequest request) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        if (request.getRoleCode() != null && !request.getRoleCode().equals(role.getRoleCode())) {
            checkRoleCodeUnique(request.getRoleCode(), id);
        }
        if (request.getRoleCode() != null) {
            role.setRoleCode(request.getRoleCode());
        }
        if (request.getRoleName() != null) {
            role.setRoleName(request.getRoleName());
        }
        if (request.getRoleDesc() != null) {
            role.setRoleDesc(request.getRoleDesc());
        }
        if (request.getStatus() != null) {
            role.setStatus(request.getStatus());
        }
        if (request.getSort() != null) {
            role.setSort(request.getSort());
        }
        if (request.getCompanyId() != null) {
            role.setCompanyId(request.getCompanyId());
        }
        roleMapper.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new RuntimeException("角色不存在");
        }
        roleMenuMapper.deleteByRoleId(id);
        LambdaQueryWrapper<UserRoleRelation> urWrapper = new LambdaQueryWrapper<>();
        urWrapper.eq(UserRoleRelation::getRoleId, id);
        userRoleRelationMapper.delete(urWrapper);
        roleMapper.deleteById(id);
    }

    private void checkRoleCodeUnique(String roleCode, Long excludeId) {
        if (!StringUtils.hasText(roleCode)) {
            return;
        }
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Role::getRoleCode, roleCode);
        if (excludeId != null) {
            wrapper.ne(Role::getId, excludeId);
        }
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("角色编码已存在");
        }
    }

    private RoleVO convertToVO(Role role) {
        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(role, vo);
        if (role.getCompanyId() != null) {
            Company company = companyMapper.selectById(role.getCompanyId());
            if (company != null) {
                vo.setCompanyName(company.getCompanyName());
            }
        } else {
            vo.setCompanyName("全局");
        }
        return vo;
    }
}
