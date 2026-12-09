package com.lcs.bff;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.session.autoconfigure.SessionAutoConfiguration;
import org.springframework.boot.session.autoconfigure.SessionTimeout;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.oauth2.client.endpoint.RestClientRefreshTokenTokenResponseClient;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwtTypeValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;
import org.springframework.session.web.http.SessionRepositoryFilter;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * The BFF's beans: the account as the one client registration (static endpoints, keys fetched on first use), the
 * account tokens kept in the session, the session itself (Spring Session JDBC behind {@code __Host-<APP>SESSION},
 * sliding over {@link #SESSION_TTL}), and {@link BffSession}, which the app applies to its chain.
 */
@AutoConfiguration(before = SessionAutoConfiguration.class)
@EnableConfigurationProperties(BffProperties.class)
public class BffAutoConfiguration {

    /** A session expires after this long without a request; each request restarts it. */
    public static final Duration SESSION_TTL = Duration.ofDays(30);

    @Bean
    public ClientRegistrationRepository accountRegistration(BffProperties properties) {
        AccountClientProperties account = properties.account();
        ClientRegistration registration = ClientRegistration.withRegistrationId(BffRoutes.REGISTRATION_ID)
                .clientName(BffRoutes.REGISTRATION_ID)
                .clientId(account.clientId())
                .clientSecret(account.clientSecret())
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri(properties.originUrl(BffRoutes.CALLBACK))
                .scope(OidcScopes.OPENID, OidcScopes.PROFILE, OidcScopes.EMAIL)
                .issuerUri(account.issuer().toString())
                .authorizationUri(account.endpoint(AccountEndpoints.AUTHORIZE).toString())
                .tokenUri(account.endpoint(AccountEndpoints.TOKEN).toString())
                .jwkSetUri(account.endpoint(AccountEndpoints.JWKS).toString())
                .userNameAttributeName(IdTokenClaimNames.SUB)
                .providerConfigurationMetadata(Map.of(
                        "end_session_endpoint",
                        account.endpoint(AccountEndpoints.LOGOUT).toString()))
                .build();
        return new InMemoryClientRegistrationRepository(registration);
    }

    /** The account's tokens stay on the server, in the session: none ever reaches the browser. */
    @Bean
    public OAuth2AuthorizedClientRepository accountTokens() {
        return new HttpSessionOAuth2AuthorizedClientRepository();
    }

    @Bean
    @ConditionalOnMissingBean
    public LocalUserProvisioner localUserProvisioner() {
        return identity -> {};
    }

    @Bean
    public BffSession bffSession(
            BffProperties properties,
            ClientRegistrationRepository accountRegistration,
            OAuth2AuthorizedClientRepository accountTokens,
            FindByIndexNameSessionRepository<? extends Session> sessions,
            LocalUserProvisioner provisioner,
            ObjectProvider<Clock> clocks) {
        Clock clock = clocks.getIfAvailable(Clock::systemUTC);
        AccountClientProperties account = properties.account();
        return new BffSession(
                properties,
                accountRegistration,
                accountTokens,
                new AccountHealth(account.endpoint(AccountEndpoints.JWKS), clock),
                new AccountTokenRefresher(new RestClientRefreshTokenTokenResponseClient()),
                logoutTokens(account),
                sessions,
                provisioner,
                clock);
    }

    private static JwtDecoder logoutTokens(AccountClientProperties account) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(
                        account.endpoint(AccountEndpoints.JWKS).toString())
                .validateType(false)
                .build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(),
                new JwtIssuerValidator(account.issuer().toString()),
                new JwtTypeValidator("logout+jwt"),
                new LogoutTokenValidator(account.clientId())));
        return decoder;
    }

    @Bean
    public SessionTimeout sessionTimeout() {
        return () -> SESSION_TTL;
    }

    @Bean
    public DefaultCookieSerializer cookieSerializer(BffProperties properties) {
        DefaultCookieSerializer serializer = new DefaultCookieSerializer();
        serializer.setCookieName(new BffRoutes(properties.app()).cookie());
        serializer.setCookiePath("/");
        serializer.setUseHttpOnlyCookie(true);
        serializer.setUseSecureCookie(true);
        serializer.setSameSite("Lax");
        serializer.setCookieMaxAge((int) SESSION_TTL.toSeconds());
        return serializer;
    }

    /**
     * Spring Session writes the cookie only when a session starts or changes id, so its expiry would count from the
     * sign-in; this writes it again on every request of a live session, so the cookie slides with the session.
     */
    @Bean
    public FilterRegistrationBean<OncePerRequestFilter> slidingSessionCookie(CookieSerializer serializer) {
        FilterRegistrationBean<OncePerRequestFilter> registration =
                new FilterRegistrationBean<>(new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(
                            HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                            throws ServletException, IOException {
                        String sessionId = request.getRequestedSessionId();
                        if (sessionId != null && request.isRequestedSessionIdValid()) {
                            serializer.writeCookieValue(new CookieSerializer.CookieValue(request, response, sessionId));
                        }
                        chain.doFilter(request, response);
                    }
                });
        registration.setOrder(SessionRepositoryFilter.DEFAULT_ORDER + 1);
        return registration;
    }
}
