package com.spm.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String realName;
    private String email;
    private String phone;
    private Long roleId;
    private Integer status;
}
