package com.lcs.bff;

import java.util.Map;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * The claims a logout token must carry (OpenID Connect Back-Channel Logout 1.0, 2.6): this app as audience, the
 * back-channel logout event, a {@code sub} or a {@code sid}, and no {@code nonce} (so an ID token is never one).
 */
final class LogoutTokenValidator implements OAuth2TokenValidator<Jwt> {

    static final String EVENT = "http://schemas.openid.net/event/backchannel-logout";

    private final String clientId;

    LogoutTokenValidator(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        boolean forThisApp = token.getAudience() != null && token.getAudience().contains(clientId);
        Object events = token.getClaims().get("events");
        boolean logoutEvent = events instanceof Map<?, ?> map && map.containsKey(EVENT);
        boolean names = token.getSubject() != null || token.getClaimAsString("sid") != null;
        boolean noNonce = !token.hasClaim("nonce");
        return forThisApp && logoutEvent && names && noNonce
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Not a logout token.", null));
    }
}
