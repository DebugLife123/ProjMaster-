package com.spm.dto;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Data
@Schema(description = "用户信息")
public class UserInfo {
    private Long id;
    private String username;
    private String realName;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
    private Long roleId;
    private String roleName;
    private String roleCode;
    private List<String> permissions;
}
