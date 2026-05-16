package com.spm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.common.ApiResponse;
import com.spm.common.PageParam;
import com.spm.common.PageResult;
import com.spm.dto.RoleCreateRequest;
import com.spm.entity.SysPermission;
import com.spm.entity.SysRole;
import com.spm.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Role", description = "角色管理")
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @PreAuthorize("hasAuthority('system:role:list')")
    @Operation(summary = "分页查询角色列表")
    public ApiResponse<PageResult<SysRole>> list(PageParam pageParam,
                                                  @RequestParam(required = false) String roleName) {
        IPage<SysRole> page = roleService.listRoles(roleName, pageParam.getPage(), pageParam.getPageSize());
        return ApiResponse.success(PageResult.of(page));
    }

    @GetMapping("/all")
    @Operation(summary = "获取所有角色")
    public ApiResponse<List<SysRole>> getAll() {
        List<SysRole> roles = roleService.getAllRoles();
        return ApiResponse.success(roles);
    }

    @GetMapping("/permissions/tree")
    @Operation(summary = "获取权限树")
    public ApiResponse<List<SysPermission>> getPermissionTree() {
        List<SysPermission> tree = roleService.getPermissionTree();
        return ApiResponse.success(tree);
    }

    @GetMapping("/{id}/permissions")
    @Operation(summary = "获取角色权限")
    public ApiResponse<List<Long>> getRolePermissions(@PathVariable Long id) {
        List<Long> permissionIds = roleService.getRolePermissionIds(id);
        return ApiResponse.success(permissionIds);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:role:create')")
    @Operation(summary = "创建角色")
    public ApiResponse<Void> create(@RequestBody RoleCreateRequest request) {
        SysRole role = new SysRole();
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        role.setDescription(request.getDescription());
        role.setStatus(request.getStatus());
        roleService.createRole(role, request.getPermissionIds());
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @Operation(summary = "更新角色")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody RoleCreateRequest request) {
        SysRole role = new SysRole();
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        role.setDescription(request.getDescription());
        role.setStatus(request.getStatus());
        roleService.updateRole(id, role, request.getPermissionIds());
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:delete')")
    @Operation(summary = "删除角色")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        roleService.deleteRole(id);
        return ApiResponse.success();
    }
}
