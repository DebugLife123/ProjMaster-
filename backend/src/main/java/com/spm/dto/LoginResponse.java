package com.spm.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "登录响应")
public class LoginResponse {
    @Schema(description = "访问令牌")
    private String token;
    @Schema(description = "刷新令牌")
    private String refreshToken;
    @Schema(description = "用户信息")
    private UserInfo userInfo;
}
