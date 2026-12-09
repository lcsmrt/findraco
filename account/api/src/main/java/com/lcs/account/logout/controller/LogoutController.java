package com.lcs.account.logout.controller;

import com.lcs.account.logout.service.LogoutService;
import com.lcs.account.shared.security.BrowserSessions;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Session")
@RestController
public class LogoutController {

    private final LogoutService logoutService;
    private final BrowserSessions browserSessions;

    public LogoutController(LogoutService logoutService, BrowserSessions browserSessions) {
        this.logoutService = logoutService;
        this.browserSessions = browserSessions;
    }

    @Operation(summary = "Signs this browser out of the account and of every app signed in from this session")
    @SecurityRequirements
    @PostMapping(LogoutRoutes.SIGN_OUT)
    public ResponseEntity<Void> signOut(HttpServletRequest request) {
        Authentication current = SecurityContextHolder.getContext().getAuthentication();
        if (current != null && !(current instanceof AnonymousAuthenticationToken)) {
            browserSessions
                    .currentSessionId(request)
                    .ifPresent(sessionId ->
                            logoutService.endAppsOfSession(current.getName(), LogoutService.sidOf(sessionId)));
        }
        browserSessions.close(request);
        return ResponseEntity.noContent().build();
    }
}
