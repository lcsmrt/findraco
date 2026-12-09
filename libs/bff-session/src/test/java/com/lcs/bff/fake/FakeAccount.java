package com.lcs.bff.fake;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * The account, faked at the HTTP boundary: one loopback server with its own signing key that publishes the key set,
 * answers the token endpoint (authorization codes the test issued, refreshes) and signs the tokens a test needs
 * (logout tokens, connector access tokens). The authorization endpoint is the test itself: it reads the app's redirect,
 * issues a code with {@link #issueCode} and calls the app's callback.
 */
public final class FakeAccount {

    /** How the token endpoint answers a refresh. */
    public enum RefreshMode {
        OK,
        INVALID_GRANT,
        SERVER_ERROR
    }

    private record Code(String subject, String sid, String nonce) {}

    private final HttpServer server;
    private final RSAKey key;
    private final String clientId;
    private final String clientSecret;
    private final Map<String, Code> codes = new ConcurrentHashMap<>();
    private final Map<String, Code> refreshTokens = new ConcurrentHashMap<>();
    private final AtomicInteger refreshes = new AtomicInteger();
    private volatile RefreshMode refreshMode = RefreshMode.OK;
    private volatile Duration refreshDelay = Duration.ZERO;
    private volatile boolean up = true;

    public FakeAccount(String clientId, String clientSecret) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        try {
            key = new RSAKeyGenerator(2048).keyID(UUID.randomUUID().toString()).generate();
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        } catch (JOSEException exception) {
            throw new IllegalStateException(exception);
        }
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/oauth2/jwks", this::jwks);
        server.createContext("/oauth2/token", this::token);
        server.start();
    }

    public String issuer() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    /** Back to answering everything, with no refresh recorded. */
    public void reset() {
        up = true;
        refreshMode = RefreshMode.OK;
        refreshDelay = Duration.ZERO;
        refreshes.set(0);
    }

    /** Every endpoint answers 503, as the account's proxy does when the account is down. */
    public void down() {
        up = false;
    }

    public void refreshMode(RefreshMode mode) {
        refreshMode = mode;
    }

    /** How long a refresh takes, so concurrent requests overlap it. */
    public void refreshDelay(Duration delay) {
        refreshDelay = delay;
    }

    public int refreshes() {
        return refreshes.get();
    }

    /** What the authorization endpoint would redirect with, for this user and account session. */
    public String issueCode(String subject, String sid, String nonce) {
        String code = UUID.randomUUID().toString();
        codes.put(code, new Code(subject, sid, nonce));
        return code;
    }

    /** A logout token for this app (OpenID Connect Back-Channel Logout), signed by the account's key. */
    public String logoutToken(String subject, String sid) {
        return logoutToken(subject, sid, clientId);
    }

    public String logoutToken(String subject, String sid, String audience) {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer())
                .audience(audience)
                .subject(subject)
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(120)))
                .jwtID(UUID.randomUUID().toString())
                .claim("sid", sid)
                .claim("events", Map.of("http://schemas.openid.net/event/backchannel-logout", Map.of()))
                .build();
        return sign(claims, new JOSEObjectType("logout+jwt"));
    }

    /** An access token the account would issue to a connector, for the resource {@code audience}. */
    public String accessToken(String subject, String audience, List<String> scopes) {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer())
                .audience(audience)
                .subject(subject)
                .issueTime(Date.from(now))
                .notBeforeTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(900)))
                .claim("scope", scopes)
                .claim("client_id", "https://claude.ai/oauth/mcp-oauth-client-metadata")
                .build();
        return sign(claims, JOSEObjectType.JWT);
    }

    private String idToken(Code code) {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuer())
                .audience(clientId)
                .subject(code.subject())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(1800)))
                .claim("azp", clientId)
                .claim("nonce", code.nonce())
                .claim("sid", code.sid())
                .claim("email", "user" + code.subject() + "@example.com")
                .claim("name", "User " + code.subject())
                .build();
        return sign(claims, JOSEObjectType.JWT);
    }

    private String sign(JWTClaimsSet claims, JOSEObjectType type) {
        SignedJWT jwt = new SignedJWT(
                new JWSHeader.Builder(JWSAlgorithm.RS256)
                        .keyID(key.getKeyID())
                        .type(type)
                        .build(),
                claims);
        try {
            jwt.sign(new RSASSASigner(key));
        } catch (JOSEException exception) {
            throw new IllegalStateException(exception);
        }
        return jwt.serialize();
    }

    private void jwks(HttpExchange exchange) throws IOException {
        if (!up) {
            respond(exchange, 503, "");
            return;
        }
        respond(exchange, 200, new JWKSet(key.toPublicJWK()).toString());
    }

    private void token(HttpExchange exchange) throws IOException {
        if (!up) {
            respond(exchange, 503, "");
            return;
        }
        String expected = "Basic "
                + Base64.getEncoder().encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));
        if (!expected.equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
            respond(exchange, 401, "{\"error\":\"invalid_client\"}");
            return;
        }
        Map<String, String> form = form(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        if ("authorization_code".equals(form.get("grant_type"))) {
            Code code = codes.remove(form.getOrDefault("code", ""));
            if (code == null || form.get("code_verifier") == null) {
                respond(exchange, 400, "{\"error\":\"invalid_grant\"}");
                return;
            }
            respond(exchange, 200, tokens(code));
            return;
        }
        if ("refresh_token".equals(form.get("grant_type"))) {
            refreshes.incrementAndGet();
            pause(refreshDelay);
            Code grant = refreshTokens.get(form.getOrDefault("refresh_token", ""));
            if (refreshMode == RefreshMode.SERVER_ERROR) {
                respond(exchange, 503, "");
            } else if (grant == null || refreshMode == RefreshMode.INVALID_GRANT) {
                respond(exchange, 400, "{\"error\":\"invalid_grant\"}");
            } else {
                respond(exchange, 200, tokens(grant));
            }
            return;
        }
        respond(exchange, 400, "{\"error\":\"unsupported_grant_type\"}");
    }

    private String tokens(Code grant) {
        String refreshToken = UUID.randomUUID().toString();
        refreshTokens.put(refreshToken, grant);
        return "{\"access_token\":\"" + UUID.randomUUID() + "\",\"token_type\":\"Bearer\",\"expires_in\":900,"
                + "\"scope\":\"openid profile email\",\"refresh_token\":\"" + refreshToken + "\",\"id_token\":\""
                + idToken(grant) + "\"}";
    }

    private static void pause(Duration delay) {
        try {
            Thread.sleep(delay);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static Map<String, String> form(String body) {
        return List.of(body.split("&")).stream()
                .filter(pair -> pair.contains("="))
                .collect(Collectors.toMap(
                        pair -> URLDecoder.decode(pair.substring(0, pair.indexOf('=')), StandardCharsets.UTF_8),
                        pair -> URLDecoder.decode(pair.substring(pair.indexOf('=') + 1), StandardCharsets.UTF_8),
                        (first, second) -> first));
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            exchange.getResponseBody().write(bytes);
        }
        exchange.close();
    }
}
