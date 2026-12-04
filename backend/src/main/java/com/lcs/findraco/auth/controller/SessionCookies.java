package com.lcs.findraco.auth.controller;

import com.lcs.findraco.auth.config.SessionProperties;
import java.time.Duration;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Builds the session cookies, findraco's and Daruma's. Each is {@code HttpOnly} (no page script can read it), {@code SameSite=Strict}
 * and scoped to the auth endpoints, so it never rides along with a data request.
 */
@Component
public class SessionCookies {

    public static final String NAME = "findraco_session";

    /** Daruma's own cookie: another name, host-only like this one, and a path of its own. */
    public static final String DARUMA_NAME = "daruma_session";

    private final Duration ttl;
    private final boolean secure;

    public SessionCookies(SessionProperties properties) {
        this.ttl = properties.ttl();
        this.secure = properties.cookieSecure();
    }

    public ResponseCookie issue(String sessionToken) {
        return build(NAME, AuthRoutes.AUTH, sessionToken, ttl);
    }

    public ResponseCookie clear() {
        return build(NAME, AuthRoutes.AUTH, "", Duration.ZERO);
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
