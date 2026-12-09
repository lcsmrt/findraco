package com.lcs.account.signin.controller;

import com.lcs.account.shared.security.AuthenticatedUser;
import com.lcs.account.shared.security.BrowserSessions;
import com.lcs.account.shared.security.CurrentUser;
import com.lcs.account.shared.web.ClientIp;
import com.lcs.account.signin.request.SignInRequest;
import com.lcs.account.signin.request.SignUpRequest;
import com.lcs.account.signin.response.SessionResponse;
import com.lcs.account.signin.response.SignInResponse;
import com.lcs.account.signin.response.UserResponse;
import com.lcs.account.signin.service.SignInService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Session")
@RestController
public class SignInController {

    private final SignInService signInService;
    private final BrowserSessions browserSessions;

    public SignInController(SignInService signInService, BrowserSessions browserSessions) {
        this.signInService = signInService;
        this.browserSessions = browserSessions;
    }

    @Operation(
            summary = "This browser's account session: the CSRF token to send, and who is signed in (null if nobody)")
    @SecurityRequirements
    @GetMapping(SignInRoutes.SESSION)
    public ResponseEntity<SessionResponse> session(HttpServletRequest request) {
        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        UserResponse user = current == null || !current.isAuthenticated() || isAnonymous(current)
                ? null
                : signInService.user(Long.parseLong(current.getName())).orElse(null);
        return ResponseEntity.ok(new SessionResponse(csrf.getToken(), user));
    }

    @Operation(
            summary =
                    "Signs this browser in; answers the authorization request it was on its way to, if any. Wrong e-mail and wrong password answer alike")
    @SecurityRequirements
    @PostMapping(SignInRoutes.SIGN_IN)
    public ResponseEntity<SignInResponse> signIn(
            @RequestBody @Valid SignInRequest dto,
            @ClientIp String ip,
            HttpServletRequest request,
            HttpServletResponse response) {
        Authentication signedIn = signInService.authenticate(dto, ip);
        return ResponseEntity.ok(new SignInResponse(
                browserSessions.open(signedIn, request, response).orElse(null)));
    }

    @Operation(
            summary = "Creates an account and signs this browser in; answers the pending authorization request, if any")
    @SecurityRequirements
    @PostMapping(SignInRoutes.SIGN_UP)
    public ResponseEntity<SignInResponse> signUp(
            @RequestBody @Valid SignUpRequest dto,
            @ClientIp String ip,
            HttpServletRequest request,
            HttpServletResponse response) {
        Authentication signedIn = signInService.register(dto, ip);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new SignInResponse(
                        browserSessions.open(signedIn, request, response).orElse(null)));
    }

    @Operation(summary = "The signed-in user")
    @GetMapping(SignInRoutes.ME)
    public ResponseEntity<UserResponse> me(@CurrentUser AuthenticatedUser user) {
        return ResponseEntity.ok(signInService
                .user(user.id())
                .orElseThrow(() -> new IllegalStateException("Signed-in user " + user.id() + " no longer exists.")));
    }

    private static boolean isAnonymous(Authentication authentication) {
        return authentication instanceof AnonymousAuthenticationToken;
    }
}
