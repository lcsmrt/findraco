package com.lcs.daruma.shared.security;

import java.net.URI;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * The decoder of a Daruma resource: RS256 signature from the account's keys (fetched on the first token, so the
 * application starts while the account is down), the account as issuer, and the exact audience of the resource. A
 * token for another audience (findraco's MCP) is refused here, so the 401 never depends on a scope.
 */
public final class DarumaJwtDecoders {

    private DarumaJwtDecoders() {}

    public static NimbusJwtDecoder forAudience(URI issuer, URI audience) {
        String origin = issuer.toString().replaceAll("/+$", "");
        NimbusJwtDecoder decoder =
                NimbusJwtDecoder.withJwkSetUri(origin + "/oauth2/jwks").build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer.toString()), audience(audience.toString())));
        return decoder;
    }

    private static OAuth2TokenValidator<Jwt> audience(String expected) {
        return jwt -> jwt.getAudience() != null && jwt.getAudience().contains(expected)
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "The token is not for this resource.", null));
    }
}
