package com.spm.controller;

import com.spm.common.ApiResponse;
import com.spm.dto.LoginRequest;
import com.spm.dto.LoginResponse;
import com.spm.dto.PasswordChangeRequest;
import com.spm.dto.UserInfo;
import com.spm.security.JwtUserDetails;
import com.spm.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "认证管理")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ApiResponse.success(authService.login(loginRequest));
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新令牌")
    public ApiResponse<LoginResponse> refresh(@RequestParam String refreshToken) {
        return ApiResponse.success(authService.refreshToken(refreshToken));
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息")
    public ApiResponse<UserInfo> me() {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return ApiResponse.success(authService.getCurrentUser(user.getId()));
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.success();
    }

    @PostMapping("/change-password")
    @Operation(summary = "修改密码")
    public ApiResponse<Void> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        JwtUserDetails user = (JwtUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        authService.changePassword(user.getId(), request);
        return ApiResponse.success();
    }
}
