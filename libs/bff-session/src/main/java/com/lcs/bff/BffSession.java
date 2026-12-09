package com.lcs.bff;

import java.time.Clock;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CsrfFilter;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;

/**
 * Makes an app's security chain a BFF of the account. The app keeps its own chain (its public routes, its 401 writer)
 * and calls {@link #configure(HttpSecurity)} on it. The BFF's routes are filters that answer before authorization, so
 * the app's {@code anyRequest().authenticated()} never reaches them:
 *
 * <ul>
 *   <li>{@code GET /api/<app>/sign-in?return=} - to the account with PKCE, or the "account unavailable" page;
 *   <li>{@code /login/oauth2/code/account} - the account's callback: provisions the local user, opens the session;
 *   <li>{@code GET /api/<app>/session} - 401, or the CSRF token of the session;
 *   <li>{@code POST /api/<app>/sign-out} - ends the session, then the account's sign-out;
 *   <li>{@code POST /logout/connect/back-channel/account} - the account's back-channel logout.
 * </ul>
 *
 * An unauthenticated call gets 401, never a redirect: the web sends the window to the sign-in route itself.
 */
public class BffSession {

    private final BffProperties properties;
    private final BffRoutes routes;
    private final ClientRegistrationRepository registrations;
    private final OAuth2AuthorizedClientRepository authorizedClients;
    private final AccountHealth health;
    private final AccountTokenRefresher refresher;
    private final JwtDecoder logoutTokens;
    private final FindByIndexNameSessionRepository<? extends Session> sessions;
    private final LocalUserProvisioner provisioner;
    private final Clock clock;

    BffSession(
            BffProperties properties,
            ClientRegistrationRepository registrations,
            OAuth2AuthorizedClientRepository authorizedClients,
            AccountHealth health,
            AccountTokenRefresher refresher,
            JwtDecoder logoutTokens,
            FindByIndexNameSessionRepository<? extends Session> sessions,
            LocalUserProvisioner provisioner,
            Clock clock) {
        this.properties = properties;
        this.routes = new BffRoutes(properties.app());
        this.registrations = registrations;
        this.authorizedClients = authorizedClients;
        this.health = health;
        this.refresher = refresher;
        this.logoutTokens = logoutTokens;
        this.sessions = sessions;
        this.provisioner = provisioner;
        this.clock = clock;
    }

    public BffRoutes routes() {
        return routes;
    }

    public HttpSecurity configure(HttpSecurity http) {
        AuthorizationRequestRepository<OAuth2AuthorizationRequest> requests =
                new HttpSessionOAuth2AuthorizationRequestRepository();
        DefaultOAuth2AuthorizationRequestResolver resolver =
                new DefaultOAuth2AuthorizationRequestResolver(registrations);
        resolver.setAuthorizationRequestCustomizer(OAuth2AuthorizationRequestCustomizers.withPkce());
        SignOutHandler signOut = new SignOutHandler(
                properties.account().endpoint(AccountEndpoints.LOGOUT).toString(),
                properties.account().clientId());

        return http.oauth2Login(login -> login.clientRegistrationRepository(registrations)
                        .authorizedClientRepository(authorizedClients)
                        // A custom page keeps Spring from generating its own; the sign-in route is a filter.
                        .loginPage(routes.signIn())
                        .authorizationEndpoint(endpoint -> endpoint.authorizationRequestRepository(requests)
                                .authorizationRequestResolver(resolver))
                        .userInfoEndpoint(userInfo -> userInfo.oidcUserService(provisioning()))
                        .successHandler(new SignInSuccessHandler())
                        .failureHandler((request, response, exception) -> BffPages.signInFailed(
                                request, response, SignInFilter.retryUrl(routes.signIn(), ReturnPath.HOME))))
                .csrf(csrf -> csrf.csrfTokenRepository(new HttpSessionCsrfTokenRepository())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .logout(logout -> logout.logoutRequestMatcher(
                                PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, routes.signOut()))
                        .addLogoutHandler(signOut.logoutHandler())
                        .logoutSuccessHandler(signOut)
                        .deleteCookies(routes.cookie()))
                .exceptionHandling(exceptions ->
                        exceptions.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(new BackChannelLogoutFilter(logoutTokens, sessions), CsrfFilter.class)
                .addFilterAfter(new SignInFilter(routes.signIn(), health, resolver, requests), CsrfFilter.class)
                .addFilterBefore(new TokenRefreshFilter(authorizedClients, refresher, clock), AuthorizationFilter.class)
                .addFilterBefore(
                        new SessionFilter(routes.session(), properties.account().issuer()), AuthorizationFilter.class);
    }

    /** The ID token's user, after the app has created or updated its local profile of them. */
    private OAuth2UserService<OidcUserRequest, OidcUser> provisioning() {
        OidcUserService delegate = new OidcUserService();
        return request -> {
            OidcUser user = delegate.loadUser(request);
            provisioner.provision(new AccountIdentity(
                    properties.account().issuer().toString(), user.getSubject(), user.getEmail(), user.getFullName()));
            return user;
        };
    }
}
