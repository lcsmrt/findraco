package com.lcs.bff;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.UriUtils;

/**
 * {@code GET /api/<app>/sign-in?return=<path>}: where the web sends a user with no session. It keeps the return path
 * (a relative one only) in the session and sends the browser to the account's authorization endpoint with PKCE - or,
 * when the account does not answer, shows the app's "account unavailable" page instead of a dead host.
 */
class SignInFilter extends OncePerRequestFilter {

    static final String RETURN_PATH = SignInFilter.class.getName() + ".RETURN_PATH";

    private final RequestMatcher matcher;
    private final String signInPath;
    private final AccountHealth health;
    private final OAuth2AuthorizationRequestResolver resolver;
    private final AuthorizationRequestRepository<OAuth2AuthorizationRequest> requests;

    SignInFilter(
            String signInPath,
            AccountHealth health,
            OAuth2AuthorizationRequestResolver resolver,
            AuthorizationRequestRepository<OAuth2AuthorizationRequest> requests) {
        this.matcher = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, signInPath);
        this.signInPath = signInPath;
        this.health = health;
        this.resolver = resolver;
        this.requests = requests;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!matcher.matches(request)) {
            chain.doFilter(request, response);
            return;
        }
        String returnPath = ReturnPath.of(request.getParameter("return"));
        if (!health.isUp()) {
            BffPages.accountUnavailable(request, response, retryUrl(signInPath, returnPath));
            return;
        }
        OAuth2AuthorizationRequest authorization = resolver.resolve(request, BffRoutes.REGISTRATION_ID);
        if (authorization == null) {
            throw new IllegalStateException("No authorization request for the account registration.");
        }
        request.getSession().setAttribute(RETURN_PATH, returnPath);
        requests.saveAuthorizationRequest(authorization, request, response);
        response.setHeader("Cache-Control", "no-store");
        response.sendRedirect(authorization.getAuthorizationRequestUri());
    }

    static String retryUrl(String signInPath, String returnPath) {
        return signInPath + "?return=" + UriUtils.encodeQueryParam(returnPath, StandardCharsets.UTF_8);
    }
}
