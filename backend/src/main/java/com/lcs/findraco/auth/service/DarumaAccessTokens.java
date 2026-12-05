package com.lcs.findraco.auth.service;

import com.lcs.findraco.auth.config.JwtProperties;
import com.lcs.findraco.shared.config.OAuthProperties;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

/**
 * The access token of a Daruma session: an RS256 JWT signed with the authorization server's key, issued by the same
 * issuer, for Daruma's API audience and its two scopes. Daruma verifies it as it verifies any token of the issuer,
 * which is what lets the issuer be swapped later.
 */
@Component
public class DarumaAccessTokens {

    static final List<String> SCOPES = List.of("daruma.read", "daruma.write");

    private final JwtEncoder encoder;
    private final String issuer;
    private final String audience;
    private final Duration lifetime;
    private final Clock clock;

    public DarumaAccessTokens(
            JWKSource<SecurityContext> jwkSource, OAuthProperties oauth, JwtProperties jwt, Clock clock) {
        this.encoder = new NimbusJwtEncoder(jwkSource);
        this.issuer = oauth.issuer().toString();
        this.audience = oauth.darumaApiAudience().toString();
        this.lifetime = jwt.expiration();
        this.clock = clock;
    }

    public String issue(long userId) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(String.valueOf(userId))
                .audience(List.of(audience))
                .issuedAt(now)
                .expiresAt(now.plus(lifetime))
                .id(UUID.randomUUID().toString())
                .claim("scope", SCOPES)
                .build();

        return encoder.encode(JwtEncoderParameters.from(
                        JwsHeader.with(SignatureAlgorithm.RS256).build(), claims))
                .getTokenValue();
    }
}
