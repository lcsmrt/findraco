package com.lcs.account.oauth.config;

import com.lcs.account.logout.service.RpInitiatedLogout;
import com.lcs.account.oauth.service.CimdRegisteredClientRepository;
import com.lcs.account.oauth.service.RegisteredClients;
import com.lcs.account.oauth.service.ReplayRevokingAuthorizationService;
import com.lcs.account.user.model.User;
import com.lcs.account.user.service.UserService;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.oauth2.server.authorization.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2Token;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.core.oidc.endpoint.OidcParameterNames;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.JdbcOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationConsentService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationServerMetadataClaimNames;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationContext;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationException;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationCodeRequestAuthenticationValidator;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationConsentAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AuthorizationGrantAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.JwtGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.web.authentication.OAuth2AuthorizationConsentAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationConverter;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.security.SpringSessionBackedSessionRegistry;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

/**
 * The OpenID Provider. First-party apps ({@code app.oauth.clients}) are confidential clients that sign their users in
 * with the authorization code and PKCE, with no consent screen, and keep one refresh token for the life of the grant;
 * the ID token names the account session ({@code sid}) so a sign-out can reach every app it opened. Claude's
 * connectors are public clients from the CIMD allowlist, asked for consent, with rotated refresh tokens whose replay
 * revokes the grant, and access tokens whose audience is the MCP resource they asked for. The sign-in and consent pages
 * are account-web routes on the issuer's origin; the account session is the only way to be signed in here.
 */
@Configuration
public class AuthorizationServerConfig {

    public static final String SIGN_IN_PAGE = "/sign-in";
    public static final String CONSENT_PAGE = "/consent";

    static final Duration ACCESS_TOKEN_TTL = Duration.ofMinutes(15);
    static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(30);
    static final Duration AUTHORIZATION_CODE_TTL = Duration.ofSeconds(60);

    /** RFC 8707: the resource an authorization or token request asks a token for. */
    private static final String RESOURCE = "resource";

    /** The consent form's decision; {@code deny} grants nothing whatever scopes the form carries. */
    static final String CONSENT_ACTION = "consent_action";

    private static final List<String> FIRST_PARTY_SCOPES =
            List.of(OidcScopes.OPENID, OidcScopes.PROFILE, OidcScopes.EMAIL);

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerChain(
            HttpSecurity http,
            RegisteredClients clients,
            OAuth2AuthorizationService authorizationService,
            OAuth2AuthorizationConsentService consentService,
            OAuth2TokenGenerator<OAuth2Token> tokenGenerator,
            RpInitiatedLogout rpInitiatedLogout,
            OAuthProperties properties) {
        // Every redirect this chain issues lands on the issuer's origin, never one rebuilt from the request: behind
        // a TLS-terminating proxy the request's own scheme and host are the proxy's hop, not the user's.
        URI issuer = properties.issuer();
        Consumer<Map<String, Object>> metadata = advertisedMetadata(properties);

        return http.securityMatcher(new OrRequestMatcher(
                        PathPatternRequestMatcher.withDefaults().matcher("/oauth2/**"),
                        PathPatternRequestMatcher.withDefaults().matcher("/.well-known/**"),
                        PathPatternRequestMatcher.withDefaults().matcher("/connect/**"),
                        PathPatternRequestMatcher.withDefaults().matcher("/userinfo")))
                .oauth2AuthorizationServer(server -> server.registeredClientRepository(clients)
                        .authorizationService(authorizationService)
                        .authorizationConsentService(consentService)
                        .tokenGenerator(tokenGenerator)
                        .clientAuthentication(clientAuthentication -> clientAuthentication
                                .authenticationConverters(converters ->
                                        converters.addFirst(new PublicClientRefreshAuthenticationConverter()))
                                .authenticationProviders(providers ->
                                        providers.addFirst(new PublicClientRefreshAuthenticationProvider(clients))))
                        .authorizationServerMetadataEndpoint(endpoint ->
                                endpoint.authorizationServerMetadataCustomizer(builder -> builder.claims(metadata)))
                        .oidc(oidc -> oidc.providerConfigurationEndpoint(endpoint ->
                                        endpoint.providerConfigurationCustomizer(builder -> builder.claims(metadata)))
                                .logoutEndpoint(logout -> logout.logoutResponseHandler(rpInitiatedLogout)))
                        .authorizationEndpoint(authorization -> authorization
                                .consentPage(issuerUrl(issuer, CONSENT_PAGE, null))
                                .errorResponseHandler(authorizationErrors(clients))
                                .authorizationRequestConverters(converters -> converters.replaceAll(converter ->
                                        converter instanceof OAuth2AuthorizationConsentAuthenticationConverter
                                                ? denyAware(converter)
                                                : converter))
                                .authorizationCodeRequestAuthenticationValidator(
                                        authorizationRequestValidator(properties, clients))))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(http.getConfigurer(OAuth2AuthorizationServerConfigurer.class)
                                .getEndpointsMatcher())
                        .authenticated()
                        // Nothing else lives under these paths: an unknown one answers 404, not a sign-in redirect.
                        .anyRequest()
                        .permitAll())
                // Anything unsigned goes to the account's sign-in page, which names the app that asked.
                .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint((request, response, failure) -> {
                    String clientId = request.getParameter(OAuth2ParameterNames.CLIENT_ID);
                    response.sendRedirect(UriComponentsBuilder.fromUri(issuer)
                            .replacePath(SIGN_IN_PAGE)
                            .replaceQuery(null)
                            .queryParamIfPresent(
                                    OAuth2ParameterNames.CLIENT_ID,
                                    Optional.ofNullable(clientId)
                                            .map(id -> UriUtils.encodeQueryParam(id, StandardCharsets.UTF_8)))
                            .build(true)
                            .toUriString());
                }))
                // Every state change here is an OAuth endpoint, protected by its own parameters (client
                // authentication, PKCE, the consent state, the ID token hint); Spring exempts those from CSRF anyway,
                // and nothing else here changes state. (The configurer re-adds CSRF, so it cannot be disabled.)
                .csrf(csrf -> csrf.ignoringRequestMatchers(AnyRequestMatcher.INSTANCE))
                .headers(
                        headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives("frame-ancestors 'none'")))
                .build();
    }

    /** An absolute URL on the issuer's origin; {@code query} may be null. */
    private static String issuerUrl(URI issuer, String path, String query) {
        return UriComponentsBuilder.fromUri(issuer)
                .replacePath(path)
                .replaceQuery(query)
                .build()
                .toUriString();
    }

    /** What both metadata documents (OAuth and OpenID) advertise beyond Spring's defaults. */
    private static Consumer<Map<String, Object>> advertisedMetadata(OAuthProperties properties) {
        List<String> scopes = new ArrayList<>(FIRST_PARTY_SCOPES);
        scopes.addAll(properties.allScopes());
        return claims -> {
            claims.put(
                    OAuth2AuthorizationServerMetadataClaimNames.TOKEN_ENDPOINT_AUTH_METHODS_SUPPORTED,
                    List.of(
                            ClientAuthenticationMethod.CLIENT_SECRET_BASIC.getValue(),
                            ClientAuthenticationMethod.NONE.getValue()));
            claims.put(
                    OAuth2AuthorizationServerMetadataClaimNames.GRANT_TYPES_SUPPORTED,
                    List.of(
                            AuthorizationGrantType.AUTHORIZATION_CODE.getValue(),
                            AuthorizationGrantType.REFRESH_TOKEN.getValue()));
            claims.put(OAuth2AuthorizationServerMetadataClaimNames.SCOPES_SUPPORTED, List.copyOf(scopes));
            claims.put("client_id_metadata_document_supported", true);
            // No client of ours introspects; resource servers validate the JWTs themselves.
            claims.remove(OAuth2AuthorizationServerMetadataClaimNames.INTROSPECTION_ENDPOINT);
            claims.remove(OAuth2AuthorizationServerMetadataClaimNames.INTROSPECTION_ENDPOINT_AUTH_METHODS_SUPPORTED);
        };
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings(OAuthProperties properties) {
        return AuthorizationServerSettings.builder()
                .issuer(properties.issuer().toString())
                .build();
    }

    /** The connectors' tokens: rotated refresh tokens, whose replay revokes the grant. */
    @Bean
    public TokenSettings tokenSettings() {
        return TokenSettings.builder()
                .accessTokenTimeToLive(ACCESS_TOKEN_TTL)
                .refreshTokenTimeToLive(REFRESH_TOKEN_TTL)
                .reuseRefreshTokens(false)
                .authorizationCodeTimeToLive(AUTHORIZATION_CODE_TTL)
                .build();
    }

    /**
     * The first-party apps' tokens: one refresh token for the life of the grant. Rotation buys nothing for a
     * confidential client (RFC 9700 4.14.2) and would read two concurrent refreshes of one session as a replay.
     */
    static TokenSettings firstPartyTokenSettings() {
        return TokenSettings.builder()
                .accessTokenTimeToLive(ACCESS_TOKEN_TTL)
                .refreshTokenTimeToLive(REFRESH_TOKEN_TTL)
                .reuseRefreshTokens(true)
                .authorizationCodeTimeToLive(AUTHORIZATION_CODE_TTL)
                .idTokenSignatureAlgorithm(SignatureAlgorithm.RS256)
                .build();
    }

    @Bean
    public RegisteredClients registeredClientRepository(
            OAuthProperties properties, TokenSettings tokenSettings, Clock clock, PasswordEncoder passwordEncoder) {
        Map<String, RegisteredClient> firstParty = new LinkedHashMap<>();
        properties
                .clients()
                .forEach((clientId, app) -> firstParty.put(clientId, firstPartyClient(clientId, app, passwordEncoder)));
        CimdRegisteredClientRepository connectors = new CimdRegisteredClientRepository(
                properties.cimd(),
                properties.allScopes(),
                tokenSettings,
                clock,
                CimdRegisteredClientRepository.pinnedDocuments());
        return new RegisteredClients(firstParty, connectors);
    }

    private static RegisteredClient firstPartyClient(String clientId, FirstPartyClient app, PasswordEncoder encoder) {
        return RegisteredClient.withId(clientId)
                .clientId(clientId)
                .clientName(app.displayName())
                // The secret is checked with the application's encoder, so it is stored as that encoder's hash.
                .clientSecret(encoder.encode(app.secret()))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri(app.redirectUri().toString())
                .postLogoutRedirectUri(app.postLogoutRedirectUri().toString())
                .scopes(scopes -> scopes.addAll(FIRST_PARTY_SCOPES))
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)
                        .requireAuthorizationConsent(false)
                        .build())
                .tokenSettings(firstPartyTokenSettings())
                .build();
    }

    @Bean
    public OAuth2AuthorizationService authorizationService(JdbcOperations jdbc, RegisteredClientRepository clients) {
        return new ReplayRevokingAuthorizationService(new JdbcOAuth2AuthorizationService(jdbc, clients), jdbc);
    }

    @Bean
    public OAuth2AuthorizationConsentService authorizationConsentService(
            JdbcOperations jdbc, RegisteredClientRepository clients) {
        return new JdbcOAuth2AuthorizationConsentService(jdbc, clients);
    }

    /**
     * The account sessions, as Spring Security's registry: the authorization server reads it to name the session in
     * the ID token's {@code sid}, and to check it on an RP-initiated logout.
     */
    @Bean
    public SessionRegistry sessionRegistry(FindByIndexNameSessionRepository<? extends Session> sessions) {
        return new SpringSessionBackedSessionRegistry<>(sessions);
    }

    @Bean
    public OAuth2TokenGenerator<OAuth2Token> tokenGenerator(
            JWKSource<SecurityContext> jwkSource,
            OAuthProperties properties,
            RegisteredClients clients,
            UserService users,
            Clock clock) {
        JwtGenerator jwts = new JwtGenerator(new NimbusJwtEncoder(jwkSource));
        OAuth2TokenCustomizer<JwtEncodingContext> audience = audience(properties, clients);
        OAuth2TokenCustomizer<JwtEncodingContext> identity = identity(users);
        jwts.setJwtCustomizer(context -> {
            audience.customize(context);
            identity.customize(context);
        });
        return new DelegatingOAuth2TokenGenerator(jwts, new PublicClientRefreshTokenGenerator(clock));
    }

    /** The ID token carries the account's e-mail and name, which each app copies into its local profile. */
    private static OAuth2TokenCustomizer<JwtEncodingContext> identity(UserService users) {
        return context -> {
            if (!OidcParameterNames.ID_TOKEN.equals(context.getTokenType().getValue())) {
                return;
            }
            User user = users.findById(Long.parseLong(context.getPrincipal().getName()))
                    .orElseThrow(() -> new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_GRANT));
            context.getClaims().claim("email", user.email()).claim("name", user.name());
        };
    }

    /**
     * A connector's access token is for the resource its grant was authorized for, read from the authorization request
     * stored with the grant, so a refresh keeps the audience (RFC 8707); a token request naming another resource gets
     * none. A first-party app's token keeps Spring's audience, the app's own client id, so no MCP endpoint takes it.
     */
    private static OAuth2TokenCustomizer<JwtEncodingContext> audience(
            OAuthProperties properties, RegisteredClients clients) {
        return context -> {
            if (!OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())
                    || clients.firstParty(context.getRegisteredClient().getClientId())
                            .isPresent()) {
                return;
            }
            OAuthResource resource = grantedResource(context.getAuthorization(), properties);
            Authentication grant = context.getAuthorizationGrant();
            Object requested = grant instanceof OAuth2AuthorizationGrantAuthenticationToken request
                    ? request.getAdditionalParameters().get(RESOURCE)
                    : null;
            if (requested != null && !resource.uri().toString().equals(requested)) {
                throw new OAuth2AuthenticationException(new OAuth2Error("invalid_target"));
            }
            // A singleton list, as Spring's own audience: the claims are stored with the grant, and Spring's JSON
            // allowlist reads back that list type but not List.of's.
            context.getClaims()
                    .audience(Collections.singletonList(resource.uri().toString()));
        };
    }

    /** The resource the grant's authorization request named; a request that named none is for the default one. */
    private static OAuthResource grantedResource(OAuth2Authorization authorization, OAuthProperties properties) {
        OAuth2AuthorizationRequest stored =
                authorization == null ? null : authorization.getAttribute(OAuth2AuthorizationRequest.class.getName());
        Object named = stored == null ? null : stored.getAdditionalParameters().get(RESOURCE);
        if (named == null) {
            return properties.defaultResourceEntry();
        }
        return properties
                .resourceByUri(named)
                .orElseThrow(() -> new OAuth2AuthenticationException(new OAuth2Error("invalid_target")));
    }

    /**
     * Spring's redirect and scope checks; for a connector, a loopback redirect on {@code localhost} matched on any port
     * as on 127.0.0.1 (RFC 8252; Claude Code registers both), and the RFC 8707 resource: it must be one of ours (none
     * means the default) and the requested scopes must all belong to it. A first-party app's redirect URI is exact.
     */
    private static Consumer<OAuth2AuthorizationCodeRequestAuthenticationContext> authorizationRequestValidator(
            OAuthProperties properties, RegisteredClients clients) {
        Consumer<OAuth2AuthorizationCodeRequestAuthenticationContext> redirectUri = context -> {
            OAuth2AuthorizationCodeRequestAuthenticationToken request = context.getAuthentication();
            UriComponents requested = request.getRedirectUri() == null
                    ? null
                    : UriComponentsBuilder.fromUriString(request.getRedirectUri())
                            .build();
            if (requested == null || !"localhost".equals(requested.getHost()) || isFirstParty(context, clients)) {
                OAuth2AuthorizationCodeRequestAuthenticationValidator.DEFAULT_REDIRECT_URI_VALIDATOR.accept(context);
                return;
            }
            boolean registered = context.getRegisteredClient().getRedirectUris().stream()
                    .map(uri -> UriComponentsBuilder.fromUriString(uri)
                            .port(requested.getPort())
                            .build()
                            .toUriString())
                    .anyMatch(requested.toUriString()::equals);
            if (!registered) {
                throw withoutRedirect(OAuth2ErrorCodes.INVALID_REQUEST, request);
            }
        };
        Consumer<OAuth2AuthorizationCodeRequestAuthenticationContext> resource = context -> {
            if (isFirstParty(context, clients)) {
                return;
            }
            OAuth2AuthorizationCodeRequestAuthenticationToken request = context.getAuthentication();
            Object requested = request.getAdditionalParameters().get(RESOURCE);
            OAuthResource named = requested == null
                    ? properties.defaultResourceEntry()
                    : properties.resourceByUri(requested).orElse(null);
            if (named == null) {
                throw new OAuth2AuthorizationCodeRequestAuthenticationException(
                        new OAuth2Error("invalid_target", "The resource is not served here.", null), request);
            }
            if (!named.scopes().containsAll(request.getScopes())) {
                throw new OAuth2AuthorizationCodeRequestAuthenticationException(
                        new OAuth2Error(
                                OAuth2ErrorCodes.INVALID_SCOPE, "A scope does not belong to the resource.", null),
                        request);
            }
        };
        return redirectUri
                .andThen(OAuth2AuthorizationCodeRequestAuthenticationValidator.DEFAULT_SCOPE_VALIDATOR)
                .andThen(resource);
    }

    private static boolean isFirstParty(
            OAuth2AuthorizationCodeRequestAuthenticationContext context, RegisteredClients clients) {
        return clients.firstParty(context.getRegisteredClient().getClientId()).isPresent();
    }

    /** An error answered with a 400 page, never a redirect: the redirect URI itself was not accepted. */
    private static OAuth2AuthorizationCodeRequestAuthenticationException withoutRedirect(
            String errorCode, OAuth2AuthorizationCodeRequestAuthenticationToken request) {
        OAuth2AuthorizationCodeRequestAuthenticationToken withoutRedirectUri =
                new OAuth2AuthorizationCodeRequestAuthenticationToken(
                        request.getAuthorizationUri(),
                        request.getClientId(),
                        (Authentication) request.getPrincipal(),
                        null,
                        request.getState(),
                        request.getScopes(),
                        request.getAdditionalParameters());
        return new OAuth2AuthorizationCodeRequestAuthenticationException(
                new OAuth2Error(errorCode, "The redirect URI is not registered for this client.", null),
                withoutRedirectUri);
    }

    /** The consent form posts its scope with either button; "deny" turns it into a consent to nothing. */
    private static AuthenticationConverter denyAware(AuthenticationConverter consent) {
        return request -> {
            Authentication converted = consent.convert(request);
            if (!"deny".equals(request.getParameter(CONSENT_ACTION))
                    || !(converted instanceof OAuth2AuthorizationConsentAuthenticationToken decision)) {
                return converted;
            }
            return new OAuth2AuthorizationConsentAuthenticationToken(
                    decision.getAuthorizationUri(),
                    decision.getClientId(),
                    (Authentication) decision.getPrincipal(),
                    decision.getState(),
                    Set.of(),
                    decision.getAdditionalParameters());
        };
    }

    /**
     * Spring's answers to a bad authorization request, except that a client outside the allowlist is {@code
     * invalid_client} (Spring says {@code invalid_request}): a 400 page when no redirect URI was accepted, otherwise a
     * redirect to the client carrying the error and its state.
     */
    private static AuthenticationFailureHandler authorizationErrors(RegisteredClientRepository clients) {
        return (request, response, exception) -> {
            OAuth2AuthorizationCodeRequestAuthenticationException failure =
                    (OAuth2AuthorizationCodeRequestAuthenticationException) exception;
            OAuth2AuthorizationCodeRequestAuthenticationToken authorization =
                    failure.getAuthorizationCodeRequestAuthentication();
            if (authorization == null || clients.findByClientId(authorization.getClientId()) == null) {
                response.sendError(
                        HttpStatus.BAD_REQUEST.value(),
                        new OAuth2Error(OAuth2ErrorCodes.INVALID_CLIENT, "Unknown client.", null).toString());
                return;
            }
            OAuth2Error error = failure.getError();
            if (!StringUtils.hasText(authorization.getRedirectUri())) {
                response.sendError(HttpStatus.BAD_REQUEST.value(), error.toString());
                return;
            }
            UriComponentsBuilder redirect = UriComponentsBuilder.fromUriString(authorization.getRedirectUri())
                    .queryParam(OAuth2ParameterNames.ERROR, error.getErrorCode());
            if (StringUtils.hasText(error.getDescription())) {
                redirect.queryParam(
                        OAuth2ParameterNames.ERROR_DESCRIPTION,
                        UriUtils.encode(error.getDescription(), StandardCharsets.UTF_8));
            }
            if (StringUtils.hasText(authorization.getState())) {
                redirect.queryParam(
                        OAuth2ParameterNames.STATE, UriUtils.encode(authorization.getState(), StandardCharsets.UTF_8));
            }
            response.sendRedirect(redirect.build(true).toUriString());
        };
    }
}
