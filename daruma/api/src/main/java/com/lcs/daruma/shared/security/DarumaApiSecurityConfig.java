package com.lcs.daruma.shared.security;

import com.lcs.bff.BffSession;
import com.lcs.daruma.shared.error.DarumaProblemType;
import com.lcs.daruma.shared.error.DarumaProblems;
import com.lcs.daruma.shared.web.RequestLogFilter;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import tools.jackson.databind.ObjectMapper;

/**
 * The web's chain, and the catch-all: the MCP endpoint's chain claims its own paths first, and every other path is
 * the web's. The web is signed in by the account's session ({@link BffSession}): every API route needs it, every
 * state change also its CSRF token, and without it the answer is the {@code unauthenticated} problem (401), never a
 * redirect. A bearer token opens nothing here.
 */
@Configuration
public class DarumaApiSecurityConfig {

    public static final String API = "/api/daruma";

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    public SecurityFilterChain darumaApiChain(HttpSecurity http, BffSession bffSession, ObjectMapper objectMapper)
            throws Exception {
        DarumaAuthenticationEntryPoint unauthenticated = new DarumaAuthenticationEntryPoint(objectMapper);
        return bffSession
                .configure(http)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/error")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(unauthenticated)
                        .accessDeniedHandler(signedOutIsUnauthenticated(unauthenticated, objectMapper)))
                // The request log names the session's player; the context is cleared before the log line is written.
                .addFilterBefore(
                        (request, response, chain) -> {
                            if (SecurityContextHolder.getContext().getAuthentication()
                                    instanceof OAuth2AuthenticationToken session) {
                                request.setAttribute(RequestLogFilter.USER_ID_ATTRIBUTE, session.getName());
                            }
                            chain.doFilter(request, response);
                        },
                        AuthorizationFilter.class)
                .build();
    }

    /**
     * A state change without a session also lacks the session's CSRF token, which the CSRF filter refuses before the
     * session is asked for: that answers 401 like any call without a session, so the web goes to sign in again (a
     * session that ended between two requests). With a session, a missing or wrong token stays 403.
     */
    private static AccessDeniedHandler signedOutIsUnauthenticated(
            DarumaAuthenticationEntryPoint unauthenticated, ObjectMapper objectMapper) {
        return (request, response, denied) -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                unauthenticated.commence(
                        request, response, new InsufficientAuthenticationException("No session.", denied));
            } else {
                response.setStatus(HttpStatus.FORBIDDEN.value());
                response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                objectMapper.writeValue(
                        response.getOutputStream(),
                        DarumaProblems.of(HttpStatus.FORBIDDEN, DarumaProblemType.FORBIDDEN, "Access denied."));
            }
        };
    }
}
