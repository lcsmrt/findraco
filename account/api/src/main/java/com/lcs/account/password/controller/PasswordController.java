package com.lcs.account.password.controller;

import com.lcs.account.password.request.ChangePasswordRequest;
import com.lcs.account.password.request.ForgotPasswordRequest;
import com.lcs.account.password.request.ResetPasswordRequest;
import com.lcs.account.password.response.PasswordResetTokenValidationResponse;
import com.lcs.account.password.service.PasswordResetService;
import com.lcs.account.password.service.PasswordService;
import com.lcs.account.shared.security.AuthenticatedUser;
import com.lcs.account.shared.security.BrowserSessions;
import com.lcs.account.shared.security.CurrentUser;
import com.lcs.account.shared.web.ClientIp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Password")
@RestController
@Validated
public class PasswordController {

    private final PasswordResetService passwordResetService;
    private final PasswordService passwordService;
    private final BrowserSessions browserSessions;

    public PasswordController(
            PasswordResetService passwordResetService,
            PasswordService passwordService,
            BrowserSessions browserSessions) {
        this.passwordResetService = passwordResetService;
        this.passwordService = passwordService;
        this.browserSessions = browserSessions;
    }

    @Operation(summary = "E-mails a password reset link; answers the same whether or not the account exists")
    @SecurityRequirements
    @PostMapping(PasswordRoutes.FORGOT)
    public ResponseEntity<Void> forgotPassword(@RequestBody @Valid ForgotPasswordRequest dto, @ClientIp String ip) {
        passwordResetService.requestReset(dto.email(), dto.language(), dto.clientId(), ip);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Checks whether a password reset link is still valid, without consuming it")
    @SecurityRequirements
    @GetMapping(PasswordRoutes.RESET_VALIDATE)
    public ResponseEntity<PasswordResetTokenValidationResponse> validateResetToken(
            @RequestParam @Size(max = 255) String token) {
        return ResponseEntity.ok(new PasswordResetTokenValidationResponse(passwordResetService.isTokenValid(token)));
    }

    @Operation(
            summary = "Sets a new password from a reset link, signs the user out everywhere and signs this browser in")
    @SecurityRequirements
    @PostMapping(PasswordRoutes.RESET)
    public ResponseEntity<Void> resetPassword(
            @RequestBody @Valid ResetPasswordRequest dto, HttpServletRequest request, HttpServletResponse response) {
        Authentication signedIn = passwordResetService.resetPassword(dto);
        browserSessions.open(signedIn, request, response);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary =
                    "Changes the password; this browser stays signed in, every other session, app and connector of the user ends")
    @PostMapping(PasswordRoutes.PASSWORD)
    public ResponseEntity<Void> changePassword(
            @RequestBody @Valid ChangePasswordRequest dto,
            @CurrentUser AuthenticatedUser user,
            HttpServletRequest request) {
        String sessionId = browserSessions
                .currentSessionId(request)
                .orElseThrow(() -> new IllegalStateException("A signed-in request has a session."));
        passwordService.change(user, dto, sessionId);
        return ResponseEntity.noContent().build();
    }
}
