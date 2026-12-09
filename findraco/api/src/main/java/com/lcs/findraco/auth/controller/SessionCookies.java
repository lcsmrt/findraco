package com.lcs.findraco.auth.controller;

import com.lcs.findraco.auth.config.SessionProperties;
import java.time.Duration;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Builds the Daruma PWA's session cookie, until Daruma signs in through the account. It is {@code HttpOnly} (no page
 * script can read it), {@code SameSite=Strict} and scoped to the session endpoints, so it never rides along with a
 * data request.
 */
@Component
public class SessionCookies {

    public static final String DARUMA_NAME = "daruma_session";

    private final Duration ttl;
    private final boolean secure;

    public SessionCookies(SessionProperties properties) {
        this.ttl = properties.ttl();
        this.secure = properties.cookieSecure();
    }

    public ResponseCookie issueDaruma(String sessionToken) {
        return build(DARUMA_NAME, AccountRoutes.DARUMA_SESSION, sessionToken, ttl);
    }

    public ResponseCookie clearDaruma() {
        return build(DARUMA_NAME, AccountRoutes.DARUMA_SESSION, "", Duration.ZERO);
    }

    private ResponseCookie build(String name, String path, String value, Duration maxAge) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path(path)
                .maxAge(maxAge)
                .build();
    }
}
