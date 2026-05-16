package com.spm.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class PasswordChangeRequest {
    @NotBlank(message = "old password required")
    private String oldPassword;
    @NotBlank(message = "new password required")
    private String newPassword;
}
