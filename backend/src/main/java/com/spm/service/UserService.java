package com.spm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spm.dto.UserCreateRequest;
import com.spm.dto.UserUpdateRequest;
import com.spm.entity.SysUser;

import java.util.List;
import java.util.Map;

public interface UserService {

    IPage<SysUser> listUsers(String username, String realName, Integer status, long page, long pageSize);

    SysUser getUserById(Long id);

    void createUser(UserCreateRequest request);

    void updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);

    void resetPassword(Long id);

    List<Map<String, Object>> getAllUsersSimple();
}
