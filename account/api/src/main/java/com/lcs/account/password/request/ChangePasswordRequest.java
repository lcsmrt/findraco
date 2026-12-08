package com.lcs.account.password.request;

import com.lcs.account.shared.security.ValidPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        @NotBlank(message = "Current password cannot be blank.") @Size(max = 1024)
        String currentPassword,

        @NotBlank(message = "User password cannot be blank.") @Size(max = 1024) @ValidPassword
        String newPassword) {}
