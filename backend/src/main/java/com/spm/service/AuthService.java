package com.spm.service;

import com.spm.dto.*;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    LoginResponse refreshToken(String refreshToken);

    UserInfo getCurrentUser(Long userId);

    void changePassword(Long userId, PasswordChangeRequest request);

    void logout();
}
