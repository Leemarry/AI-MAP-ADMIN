package org.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.dto.RoleCreateRequest;
import org.example.dto.RolePageRequest;
import org.example.dto.RoleUpdateRequest;
import org.example.entity.Role;
import org.example.vo.RoleVO;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService {
    /** 分页查询角色 */
    Page<RoleVO> pageRoles(RolePageRequest request);
    /** 查询角色列表（下拉选择用） */
    List<RoleVO> listRoles(Long companyId);
    /** 根据ID查询角色 */
    RoleVO getRoleById(Long id);
    /** 创建角色 */
    Role createRole(RoleCreateRequest request);
    /** 更新角色 */
    void updateRole(Long id, RoleUpdateRequest request);
    /** 删除角色（软删除） */
    void deleteRole(Long id);
}
