package com.lcs.bff;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * {@code GET /api/<app>/session}: whether the browser has a session, the CSRF token its state-changing calls must send
 * in {@link #CSRF_HEADER}, and the account's origin, where the web links for what the account owns (the password).
 * The token lives in the session, never in a cookie a sibling subdomain could plant.
 */
class SessionFilter extends OncePerRequestFilter {

    static final String CSRF_HEADER = "X-CSRF-TOKEN";

    private final RequestMatcher matcher;
    private final String accountUrl;

    SessionFilter(String sessionPath, URI accountUrl) {
        this.matcher = PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, sessionPath);
        // A URI holds no quote or backslash, so it goes into the JSON as it is.
        this.accountUrl = accountUrl.toString().replaceAll("/+$", "");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!matcher.matches(request)) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        if (!(SecurityContextHolder.getContextHolderStrategy().getContext().getAuthentication()
                instanceof OAuth2AuthenticationToken)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            response.getWriter().write("{\"title\":\"Unauthorized\",\"status\":401}");
            return;
        }
        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrf == null) {
            throw new IllegalStateException("CSRF protection must run before the session route.");
        }
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        // A token is letters, digits and dashes (a UUID), so it needs no escaping.
        response.getWriter()
                .write("{\"csrfToken\":\"" + csrf.getToken() + "\",\"csrfHeader\":\"" + CSRF_HEADER
                        + "\",\"accountUrl\":\"" + accountUrl + "\"}");
    }
}
