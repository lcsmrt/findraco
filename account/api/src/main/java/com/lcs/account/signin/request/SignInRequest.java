package com.lcs.account.signin.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** No password policy here: existing accounts keep signing in with the password they have. */
public record SignInRequest(
        @NotBlank(message = "User email cannot be blank.")
        @Size(max = 255, message = "User email cannot exceed 255 characters.")
        String email,

        @NotBlank(message = "User password cannot be blank.")
        @Size(max = 1024, message = "User password cannot exceed 1024 characters.")
        String password) {}
