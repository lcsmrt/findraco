package com.lcs.daruma.support;

import com.lcs.findraco.support.AbstractIntegrationTest;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * What the Daruma ITs share: access tokens as the authorization server signs them (a Daruma player is only an issuer
 * and a subject, so no findraco user is involved), and direct access to schema {@code daruma} for seeding and
 * counting rows.
 */
public abstract class AbstractDarumaIT extends AbstractIntegrationTest {

    public static final String ISSUER = "http://localhost";
    public static final String API_AUDIENCE = "http://daruma.localhost/api";
    public static final String MCP_AUDIENCE = "http://daruma.localhost/mcp";
    public static final List<String> READ_WRITE = List.of("daruma.read", "daruma.write");

    @Autowired
    private JWKSource<SecurityContext> jwkSource;

    @Autowired
    @Qualifier("daruma")
    protected JdbcClient darumaJdbc;

    /** A bearer token for the Daruma API of {@code subject}, with the given scopes. */
    protected String apiToken(String subject, List<String> scopes) {
        return token(subject, API_AUDIENCE, scopes);
    }

    protected String token(String subject, String audience, List<String> scopes) {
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

    /** Signs a request in as the Daruma player {@code subject}, with read and write scope. */
    protected RequestPostProcessor asPlayer(String subject) {
        return request -> {
            request.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiToken(subject, READ_WRITE));
            return request;
        };
    }

    /** The player row of (ISSUER, subject), created when missing, and its id. */
    protected long player(String subject) {
        darumaJdbc
                .sql("INSERT INTO players (issuer, subject, created_at) VALUES (:issuer, :subject, now()) "
                        + "ON CONFLICT DO NOTHING")
                .param("issuer", ISSUER)
                .param("subject", subject)
                .update();
        return darumaJdbc
                .sql("SELECT id FROM players WHERE issuer = :issuer AND subject = :subject")
                .param("issuer", ISSUER)
                .param("subject", subject)
                .query(Long.class)
                .single();
    }

    /** Stores a fact as the app would have, with the instant and zone it was recorded in. */
    protected void fact(long playerId, LocalDate night, String result, Instant recordedAt, String zone) {
        darumaJdbc
                .sql("INSERT INTO night_facts (player_id, habit, night, result, recorded_at, time_zone, "
                        + "schema_version, rules_version, source) "
                        + "VALUES (:player, 'sleep', :night, :result, :at, :zone, 1, 1, 'pwa')")
                .param("player", playerId)
                .param("night", night)
                .param("result", result)
                .param("at", recordedAt.atOffset(ZoneOffset.UTC))
                .param("zone", zone)
                .update();
    }

    protected void pause(long playerId, LocalDate first, LocalDate last) {
        darumaJdbc
                .sql("INSERT INTO pauses (player_id, first_night, last_night, created_at) "
                        + "VALUES (:player, :first, :last, now())")
                .param("player", playerId)
                .param("first", first)
                .param("last", last)
                .update();
    }

    protected long count(String table) {
        return darumaJdbc.sql("SELECT count(*) FROM " + table).query(Long.class).single();
    }
}
