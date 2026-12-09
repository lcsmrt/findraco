package com.lcs.bff;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizedClientRepository;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Keeps a session's account tokens current, which is how the app learns that the account ended the grant: when the
 * access token is about to expire, it refreshes it (once per session, see {@link AccountTokenRefresher}). On {@code
 * invalid_grant} the session ends and the request goes on signed out, so an API call gets 401; when the account cannot
 * be asked, the session goes on.
 */
class TokenRefreshFilter extends OncePerRequestFilter {

    static final Duration EARLY = Duration.ofSeconds(30);

    private final OAuth2AuthorizedClientRepository clients;
    private final AccountTokenRefresher refresher;
    private final Clock clock;
    private final SecurityContextHolderStrategy contexts = SecurityContextHolder.getContextHolderStrategy();

    TokenRefreshFilter(OAuth2AuthorizedClientRepository clients, AccountTokenRefresher refresher, Clock clock) {
        this.clients = clients;
        this.refresher = refresher;
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = contexts.getContext().getAuthentication();
        HttpSession session = request.getSession(false);
        if (authentication instanceof OAuth2AuthenticationToken && session != null) {
            OAuth2AuthorizedClient client =
                    clients.loadAuthorizedClient(BffRoutes.REGISTRATION_ID, authentication, request);
            if (client != null && expiring(client)) {
                AccountTokenRefresher.Result result = refresher.refresh(client);
                switch (result.outcome()) {
                    case REFRESHED -> {
                        clients.saveAuthorizedClient(result.client(), authentication, request, response);
                        if (result.idToken() != null) {
                            AccountSessions.rememberIdToken(session, result.idToken());
                        }
                    }
                    case ENDED -> {
                        session.invalidate();
                        contexts.clearContext();
                    }
                    case KEPT -> {
                        // The account could not be asked: the session goes on, and a later request asks again.
                    }
                }
            }
        }
        chain.doFilter(request, response);
    }

    private boolean expiring(OAuth2AuthorizedClient client) {
        Instant expiresAt = client.getAccessToken().getExpiresAt();
        return expiresAt != null && !clock.instant().isBefore(expiresAt.minus(EARLY));
    }
}
