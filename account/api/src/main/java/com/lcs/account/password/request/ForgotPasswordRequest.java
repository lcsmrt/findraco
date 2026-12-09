package com.lcs.account.password.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * {@code language} is the language of the page that asked, which the e-mail is written in; {@code clientId} the app the
 * user came from, so the reset page can send them back to it (an unknown one is ignored).
 */
public record ForgotPasswordRequest(
        @NotBlank(message = "User email cannot be blank.")
        @Email(message = "Invalid email format.")
        @Size(max = 255, message = "User email cannot exceed 255 characters.")
        String email,

        @Size(max = 35, message = "Language cannot exceed 35 characters.")
        String language,

        @Size(max = 100, message = "Client id cannot exceed 100 characters.")
        String clientId) {}
