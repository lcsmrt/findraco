package com.lcs.account.logout.service;

import com.lcs.account.oauth.model.Grant;
import com.lcs.account.oauth.service.OAuthClientService;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.net.URI;
import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

/**
 * OpenID Connect Back-Channel Logout: tells a first-party app that a grant of one of its sessions ended, with a logout
 * token signed by the provider's key, naming the user and the account session ({@code sid}). A failed POST is only
 * logged: the grant is already gone, so the app's next refresh gets {@code invalid_grant} and ends the session anyway.
 */
@Component
public class BackChannelLogoutSender {

    static final String EVENT = "http://schemas.openid.net/event/backchannel-logout";
    static final Duration TIMEOUT = Duration.ofSeconds(3);
    private static final Duration TOKEN_TTL = Duration.ofMinutes(2);
    private static final Logger log = LoggerFactory.getLogger(BackChannelLogoutSender.class);

    private final JwtEncoder encoder;
    private final OAuthClientService clients;
    private final Clock clock;
    private final RestClient restClient;

    public BackChannelLogoutSender(JWKSource<SecurityContext> jwkSource, OAuthClientService clients, Clock clock) {
        this.encoder = new NimbusJwtEncoder(jwkSource);
        this.clients = clients;
        this.clock = clock;
        HttpClient httpClient = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(TIMEOUT)
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(TIMEOUT);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    /** One logout token per ended grant of a first-party app; a connector's grant has nobody to tell. */
    public void notify(List<Grant> ended) {
        for (Grant grant : ended) {
            clients.backChannelLogoutUri(grant.clientId()).ifPresent(uri -> send(uri, grant));
        }
    }

    private void send(URI uri, Grant grant) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("logout_token", logoutToken(grant));
        try {
            restClient
                    .post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RuntimeException failure) {
            log.warn(
                    "Back-channel logout to {} failed: {}",
                    grant.clientId(),
                    failure.getClass().getSimpleName());
        }
    }

    private String logoutToken(Grant grant) {
        Instant now = clock.instant();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(clients.issuer().toString())
                .audience(List.of(grant.clientId()))
                .subject(grant.subject())
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_TTL))
                .id(UUID.randomUUID().toString())
                .claim("events", Map.of(EVENT, Map.of()));
        if (grant.sid() != null) {
            claims.claim("sid", grant.sid());
        }
        JwsHeader header =
                JwsHeader.with(SignatureAlgorithm.RS256).type("logout+jwt").build();
        return encoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
    }
}
