package com.spm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spm.common.BusinessException;
import com.spm.entity.SysPermission;
import com.spm.entity.SysRole;
import com.spm.entity.SysRolePermission;
import com.spm.entity.SysUser;
import com.spm.mapper.SysPermissionMapper;
import com.spm.mapper.SysRoleMapper;
import com.spm.mapper.SysRolePermissionMapper;
import com.spm.mapper.SysUserMapper;
import com.spm.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysUserMapper userMapper;

    @Override
    public IPage<SysRole> listRoles(String roleName, long page, long pageSize) {
        Page<SysRole> pageParam = new Page<>(page, pageSize);
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(roleName)) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        wrapper.orderByAsc(SysRole::getCreateTime);
        IPage<SysRole> result = roleMapper.selectPage(pageParam, wrapper);
        // 为每个角色填充用户数
        for (SysRole role : result.getRecords()) {
            LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(SysUser::getRoleId, role.getId());
            role.setUserCount(userMapper.selectCount(userWrapper).intValue());
        }
        return result;
    }

    @Override
    public List<SysRole> getAllRoles() {
        return roleMapper.selectList(null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRole(SysRole role, List<Long> permissionIds) {
        // 检查角色名称唯一性
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleName, role.getRoleName());
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("role name already exists");
        }

        role.setStatus(0);
        roleMapper.insert(role);

        if (permissionIds != null && !permissionIds.isEmpty()) {
            batchInsertRolePermissions(role.getId(), permissionIds);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long id, SysRole role, List<Long> permissionIds) {
        SysRole existing = roleMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("role not found");
        }

        // 检查角色名称是否变更且重复
        if (StrUtil.isNotBlank(role.getRoleName())
                && !role.getRoleName().equals(existing.getRoleName())) {
            LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysRole::getRoleName, role.getRoleName());
            wrapper.ne(SysRole::getId, id);
            if (roleMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("role name already exists");
            }
        }

        role.setId(id);
        roleMapper.updateById(role);

        // 重新绑定权限
        LambdaQueryWrapper<SysRolePermission> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(SysRolePermission::getRoleId, id);
        rolePermissionMapper.delete(deleteWrapper);

        if (permissionIds != null && !permissionIds.isEmpty()) {
            batchInsertRolePermissions(id, permissionIds);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("role not found");
        }

        // 检查是否有用户拥有此角色
        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SysUser::getRoleId, id);
        if (userMapper.selectCount(userWrapper) > 0) {
            throw new BusinessException("role is assigned to users, cannot delete");
        }

        roleMapper.deleteById(id);
    }

    @Override
    public List<SysPermission> getPermissionTree() {
        List<SysPermission> allPermissions = permissionMapper.selectMenuTree();
        return buildTree(allPermissions);
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        return roleMapper.selectPermissionIdsByRoleId(roleId);
    }

    /**
     * 批量插入角色-权限关联记录。
     */
    private void batchInsertRolePermissions(Long roleId, List<Long> permissionIds) {
        List<SysRolePermission> list = permissionIds.stream()
                .map(permId -> {
                    SysRolePermission rp = new SysRolePermission();
                    rp.setRoleId(roleId);
                    rp.setPermissionId(permId);
                    return rp;
                })
                .collect(Collectors.toList());
        list.forEach(rolePermissionMapper::insert);
    }

    /**
     * 从扁平列表中递归构建权限树。
     */
    private List<SysPermission> buildTree(List<SysPermission> permissions) {
        List<SysPermission> tree = new ArrayList<>();
        for (SysPermission perm : permissions) {
            if (perm.getParentId() == null || perm.getParentId() == 0) {
                tree.add(findChildren(perm, permissions));
            }
        }
        tree.sort(Comparator.nullsLast(Comparator.comparingInt(SysPermission::getSort)));
        return tree;
    }

    private SysPermission findChildren(SysPermission parent, List<SysPermission> all) {
        List<SysPermission> children = new ArrayList<>();
        for (SysPermission perm : all) {
            if (parent.getId().equals(perm.getParentId())) {
                children.add(findChildren(perm, all));
            }
        }
        children.sort(Comparator.nullsLast(Comparator.comparingInt(SysPermission::getSort)));
        parent.setChildren(children);
        return parent;
    }
}
