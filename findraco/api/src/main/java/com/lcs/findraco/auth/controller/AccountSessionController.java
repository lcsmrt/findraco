package com.lcs.findraco.auth.controller;

import com.lcs.findraco.auth.request.LoginRequest;
import com.lcs.findraco.auth.response.AuthenticationResponse;
import com.lcs.findraco.auth.service.AuthenticationService;
import com.lcs.findraco.auth.service.DarumaSessionService;
import com.lcs.findraco.auth.service.SessionService.IssuedSession;
import com.lcs.findraco.shared.web.ClientIp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Sign-in for the Daruma PWA, on Daruma's own host: the same account check and limits as findraco's login, a session
 * of the {@code daruma} audience and an access token that only Daruma accepts.
 */
@Tag(name = "Account sessions")
@RestController
@RequestMapping(AccountRoutes.DARUMA_SESSION)
public class AccountSessionController {

    private final AuthenticationService authenticationService;
    private final DarumaSessionService darumaSessionService;
    private final SessionCookies sessionCookies;

    public AccountSessionController(
            AuthenticationService authenticationService,
            DarumaSessionService darumaSessionService,
            SessionCookies sessionCookies) {
        this.authenticationService = authenticationService;
        this.darumaSessionService = darumaSessionService;
        this.sessionCookies = sessionCookies;
    }

    @Operation(summary = "Signs in to Daruma; returns an access token and sets the Daruma session cookie")
    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody @Valid LoginRequest dto, @ClientIp String ip) {
        IssuedSession session = authenticationService.authenticateForDaruma(dto, ip);

        return withSession(session);
    }

    @Operation(summary = "Renews the Daruma session from its cookie; returns a new access token and rotates the cookie")
    @SecurityRequirements
    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh(
            @CookieValue(name = SessionCookies.DARUMA_NAME, required = false) String sessionToken) {
        return withSession(darumaSessionService.rotate(sessionToken));
    }

    @Operation(summary = "Signs out of Daruma on this device and clears its cookie")
    @SecurityRequirements
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = SessionCookies.DARUMA_NAME, required = false) String sessionToken) {
        darumaSessionService.revoke(sessionToken);

        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, sessionCookies.clearDaruma().toString())
                .build();
    }

    private ResponseEntity<AuthenticationResponse> withSession(IssuedSession session) {
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        sessionCookies.issueDaruma(session.sessionToken()).toString())
                .body(new AuthenticationResponse(session.accessToken()));
    }
}
