package com.lcs.daruma.support;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.time.Instant;
import java.util.List;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * Access tokens as the authorization server signs them. A Daruma player is only an issuer and a subject, so a test
 * needs no findraco user to be one.
 */
public final class DarumaTokens {

    public static final String ISSUER = "http://localhost";
    public static final String API_AUDIENCE = "http://daruma.localhost/api";
    public static final String MCP_AUDIENCE = "http://daruma.localhost/mcp";
    public static final List<String> READ_WRITE = List.of("daruma.read", "daruma.write");

    private DarumaTokens() {}

    public static String token(
            JWKSource<SecurityContext> jwkSource, String subject, String audience, List<String> scopes) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(subject)
                .audience(List.of(audience))
                .claim("scope", scopes)
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .build();
        return new NimbusJwtEncoder(jwkSource)
                .encode(JwtEncoderParameters.from(
                        JwsHeader.with(SignatureAlgorithm.RS256).build(), claims))
                .getTokenValue();
    }

    /** A token for the Daruma REST API with read and write scope. */
    public static String api(JWKSource<SecurityContext> jwkSource, String subject) {
        return token(jwkSource, subject, API_AUDIENCE, READ_WRITE);
    }
}
