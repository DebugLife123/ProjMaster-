package com.spm.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class UserCreateRequest {
    @NotBlank
    private String username;
    @NotBlank
    private String password;
    @NotBlank
    private String realName;
    private String email;
    private String phone;
    private Long roleId;
    private Integer status;
}
