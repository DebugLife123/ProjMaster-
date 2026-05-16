package com.spm.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.spm.common.BusinessException;
import com.spm.dto.UserCreateRequest;
import com.spm.dto.UserUpdateRequest;
import com.spm.entity.SysRole;
import com.spm.entity.SysUser;
import com.spm.mapper.SysRoleMapper;
import com.spm.mapper.SysUserMapper;
import com.spm.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public IPage<SysUser> listUsers(String username, String realName, Integer status, long page, long pageSize) {
        Page<SysUser> pageParam = new Page<>(page, pageSize);
        IPage<SysUser> result = userMapper.selectPageWithRole(pageParam, username, realName, status);
        for (SysUser user : result.getRecords()) {
            if (user.getRole() != null) {
                user.setRoleName(user.getRole().getRoleName());
            }
        }
        return result;
    }

    @Override
    public SysUser getUserById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("user not found");
        }
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(UserCreateRequest request) {
        // 检查用户名唯一性
        SysUser existing = userMapper.selectByUsername(request.getUsername());
        if (existing != null) {
            throw new BusinessException("username already exists");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRoleId(request.getRoleId());
        user.setStatus(request.getStatus() != null ? request.getStatus() : 0);

        userMapper.insert(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UserUpdateRequest request) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("user not found");
        }

        user.setRealName(request.getRealName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRoleId(request.getRoleId());
        user.setStatus(request.getStatus());

        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("user not found");
        }
        userMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("user not found");
        }
        // 默认密码：123456
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
    }

    @Override
    public List<Map<String, Object>> getAllUsersSimple() {
        List<SysUser> users = userMapper.selectList(null);
        return users.stream().map(u -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId());
            map.put("realName", u.getRealName());
            map.put("username", u.getUsername());
            map.put("avatar", u.getAvatar());
            SysRole role = roleMapper.selectById(u.getRoleId());
            map.put("roleName", role != null ? role.getRoleName() : "");
            return map;
        }).collect(Collectors.toList());
    }
}
