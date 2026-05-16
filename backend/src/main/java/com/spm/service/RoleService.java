package com.spm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.entity.SysPermission;
import com.spm.entity.SysRole;

import java.util.List;

public interface RoleService {

    IPage<SysRole> listRoles(String roleName, long page, long pageSize);

    List<SysRole> getAllRoles();

    void createRole(SysRole role, List<Long> permissionIds);

    void updateRole(Long id, SysRole role, List<Long> permissionIds);

    void deleteRole(Long id);

    List<SysPermission> getPermissionTree();

    List<Long> getRolePermissionIds(Long roleId);
}
