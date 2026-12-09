package com.lcs.bff;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * OpenID Connect Back-Channel Logout, received: the account posts a signed logout token naming the user ({@code sub})
 * and the account session ({@code sid}) that ended, and every app session of that user opened from it is deleted.
 * Spring Security's own receiver keeps its sid index in memory and logs out by calling the app back over HTTP with
 * the session cookie; the sessions here live in the database, indexed by principal (the {@code sub}), so they are
 * found and deleted directly, and a restart loses nothing.
 */
class BackChannelLogoutFilter extends OncePerRequestFilter {

    private final RequestMatcher matcher =
            PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, BffRoutes.BACK_CHANNEL_LOGOUT);
    private final JwtDecoder logoutTokens;
    private final FindByIndexNameSessionRepository<? extends Session> sessions;

    BackChannelLogoutFilter(JwtDecoder logoutTokens, FindByIndexNameSessionRepository<? extends Session> sessions) {
        this.logoutTokens = logoutTokens;
        this.sessions = sessions;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!matcher.matches(request)) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader("Cache-Control", "no-store");
        String value = request.getParameter("logout_token");
        Jwt token;
        try {
            token = logoutTokens.decode(Objects.requireNonNullElse(value, ""));
        } catch (JwtException invalid) {
            reject(response);
            return;
        }
        String subject = token.getSubject();
        if (subject == null) {
            reject(response);
            return;
        }
        end(subject, token.getClaimAsString("sid"));
        response.setStatus(HttpServletResponse.SC_OK);
    }

    /** Every session of the user, or only those opened from the account session {@code sid} when it is named. */
    private void end(String subject, String sid) {
        Map<String, ? extends Session> ofUser = sessions.findByPrincipalName(subject);
        ofUser.forEach((id, session) -> {
            if (sid == null || sid.equals(session.getAttribute(AccountSessions.SID))) {
                sessions.deleteById(id);
            }
        });
    }

    private static void reject(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"invalid_request\"}");
    }
}
