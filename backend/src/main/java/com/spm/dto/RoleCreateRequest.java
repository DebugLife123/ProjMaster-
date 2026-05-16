package com.spm.dto;

import lombok.Data;
import java.util.List;

@Data
public class RoleCreateRequest {
    private String roleName;
    private String roleCode;
    private String description;
    private Integer status;
    private List<Long> permissionIds;
}
