package com.spm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.spm.common.BusinessException;
import com.spm.dto.*;
import com.spm.entity.SysPermission;
import com.spm.entity.SysRole;
import com.spm.entity.SysUser;
import com.spm.mapper.SysPermissionMapper;
import com.spm.mapper.SysRoleMapper;
import com.spm.mapper.SysUserMapper;
import com.spm.security.JwtTokenProvider;
import com.spm.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse login(LoginRequest request) {
        SysUser user = userMapper.selectByUsername(request.getUsername());
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("wrong username or password");
        }
        if (user.getStatus() == 1) {
            throw new BusinessException("account disabled");
        }

        SysRole role = roleMapper.selectById(user.getRoleId());
        String roleCode = role != null ? role.getRoleCode() : "";

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), roleCode);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getUsername());

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setUserInfo(buildUserInfo(user, role));
        return response;
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        if (StrUtil.isBlank(refreshToken)) {
            throw new BusinessException("refresh token is required");
        }
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException("refresh token invalid or expired");
        }

        if (!"refresh".equals(jwtTokenProvider.getTypeFromToken(refreshToken))) {
            throw new BusinessException("invalid refresh token type");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        String username = jwtTokenProvider.getUsernameFromToken(refreshToken);
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("user not found");
        }

        SysRole role = roleMapper.selectById(user.getRoleId());
        String roleCode = role != null ? role.getRoleCode() : "";

        String newToken = jwtTokenProvider.generateToken(user.getId(), user.getUsername(), roleCode);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user.getId(), user.getUsername());

        LoginResponse response = new LoginResponse();
        response.setToken(newToken);
        response.setRefreshToken(newRefreshToken);
        response.setUserInfo(buildUserInfo(user, role));
        return response;
    }

    @Override
    public UserInfo getCurrentUser(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("user not found");
        }
        SysRole role = roleMapper.selectById(user.getRoleId());
        return buildUserInfo(user, role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, PasswordChangeRequest request) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("user not found");
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new BusinessException("old password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
    }

    @Override
    public void logout() {
        // 令牌失效由客户端丢弃令牌处理。
        // 若需要令牌黑名单，应通过请求头传递令牌
        // 并将其存储在Redis中，以剩余TTL作为过期时间。
    }

    /**
     * 根据用户和角色实体构建UserInfo DTO，包含权限编码。
     */
    private UserInfo buildUserInfo(SysUser user, SysRole role) {
        UserInfo userInfo = new UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setRealName(user.getRealName());
        userInfo.setEmail(user.getEmail());
        userInfo.setPhone(user.getPhone());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setStatus(user.getStatus());
        userInfo.setRoleId(user.getRoleId());

        if (role != null) {
            userInfo.setRoleName(role.getRoleName());
            userInfo.setRoleCode(role.getRoleCode());
        }

        // 加载权限编码
        List<SysPermission> perms = permissionMapper.selectByUserId(user.getId());
        List<String> permCodes = perms.stream()
                .map(SysPermission::getPermission)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
        userInfo.setPermissions(permCodes);

        return userInfo;
    }
}
