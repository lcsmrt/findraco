package com.lcs.account.shared.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.boot.session.autoconfigure.SessionTimeout;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;
import org.springframework.session.web.http.SessionRepositoryFilter;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * The account session: Spring Session JDBC behind a {@code __Host-} cookie (Secure, no Domain, path {@code /}, so a
 * sibling subdomain can neither plant nor overwrite it), HttpOnly, SameSite=Lax, sliding over {@code app.session.ttl}.
 * Declared here rather than through {@code server.servlet.session.*}, which Spring Boot applies only on an embedded
 * server, so the tests run with the cookie production sends.
 */
@Configuration
public class SessionConfig {

    public static final String COOKIE = "__Host-ASESSION";

    @Bean
    public SessionTimeout sessionTimeout(SessionProperties properties) {
        return properties::ttl;
    }

    @Bean
    public DefaultCookieSerializer cookieSerializer(SessionProperties properties) {
        DefaultCookieSerializer serializer = new DefaultCookieSerializer();
        serializer.setCookieName(COOKIE);
        serializer.setCookiePath("/");
        serializer.setUseHttpOnlyCookie(true);
        serializer.setUseSecureCookie(true);
        serializer.setSameSite("Lax");
        serializer.setCookieMaxAge((int) properties.ttl().toSeconds());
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
