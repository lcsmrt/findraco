package com.lcs.daruma.shared.security;

import com.lcs.daruma.shared.config.DarumaAuthProperties;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import tools.jackson.databind.ObjectMapper;

/**
 * The chain of Daruma's REST API: a stateless resource server that accepts only the RS256 access tokens of a Daruma
 * sign-in (the issuer's key, the issuer, audience = Daruma's API). A read needs scope {@code daruma.read}, anything
 * else {@code daruma.write}. findraco's own tokens (HMAC session tokens, MCP tokens for another audience) fail here
 * with a 401, and these tokens fail findraco's chain, so neither product opens the other's routes. Ordered before
 * findraco's catch-all chain.
 */
@Configuration
public class DarumaApiSecurityConfig {

    public static final String API = "/api/daruma";
    public static final String READ = "SCOPE_daruma.read";
    public static final String WRITE = "SCOPE_daruma.write";

    @Bean
    @Order(3)
    public SecurityFilterChain darumaApiChain(
            HttpSecurity http,
            JWKSource<SecurityContext> jwkSource,
            DarumaAuthProperties properties,
            ObjectMapper objectMapper)
            throws Exception {
        return http.securityMatcher(PathPatternRequestMatcher.withDefaults().matcher(API + "/**"))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, API + "/**")
                        .hasAuthority(READ)
                        .anyRequest()
                        .hasAuthority(WRITE))
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.decoder(DarumaJwtDecoders.forAudience(
                                jwkSource, properties.issuer(), properties.darumaApiAudience())))
                        .authenticationEntryPoint(new DarumaAuthenticationEntryPoint(objectMapper)))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }
}
