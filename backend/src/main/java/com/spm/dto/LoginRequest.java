package com.spm.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "登录请求")
public class LoginRequest {
    @NotBlank(message = "username required")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "password required")
    @Schema(description = "密码")
    private String password;
}
