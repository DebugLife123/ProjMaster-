package com.spm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.common.ApiResponse;
import com.spm.common.PageParam;
import com.spm.common.PageResult;
import com.spm.dto.UserCreateRequest;
import com.spm.dto.UserUpdateRequest;
import com.spm.entity.SysUser;
import com.spm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User", description = "用户管理")
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAuthority('system:user:list')")
    @Operation(summary = "分页查询用户列表")
    public ApiResponse<PageResult<SysUser>> list(PageParam pageParam,
                                                  @RequestParam(required = false) String username,
                                                  @RequestParam(required = false) String realName,
                                                  @RequestParam(required = false) Integer status) {
        IPage<SysUser> page = userService.listUsers(username, realName, status, pageParam.getPage(), pageParam.getPageSize());
        return ApiResponse.success(PageResult.of(page));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取用户")
    public ApiResponse<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getUserById(id);
        return ApiResponse.success(user);
    }

    @GetMapping("/all/simple")
    @Operation(summary = "获取所有用户（下拉框）")
    public ApiResponse<List<Map<String, Object>>> getAllSimple() {
        List<Map<String, Object>> users = userService.getAllUsersSimple();
        return ApiResponse.success(users);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:user:create')")
    @Operation(summary = "创建用户")
    public ApiResponse<Void> create(@Valid @RequestBody UserCreateRequest request) {
        userService.createUser(request);
        return ApiResponse.success();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @Operation(summary = "更新用户")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody UserUpdateRequest request) {
        userService.updateUser(id, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:delete')")
    @Operation(summary = "删除用户")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return ApiResponse.success();
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @Operation(summary = "重置用户密码")
    public ApiResponse<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return ApiResponse.success();
    }
}
