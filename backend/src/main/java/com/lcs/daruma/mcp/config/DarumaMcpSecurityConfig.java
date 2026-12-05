package com.lcs.daruma.mcp.config;

import com.lcs.daruma.mcp.controller.DarumaMcpRoutes;
import com.lcs.daruma.shared.config.DarumaAuthProperties;
import com.lcs.daruma.shared.security.DarumaJwtDecoders;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import tools.jackson.databind.ObjectMapper;

/**
 * The chain of Daruma's MCP endpoint: a resource server that accepts only the access tokens the authorization server
 * issued for Daruma's MCP resource (signature, issuer, audience = the {@code /mcp} URL on Daruma's host), stateless.
 * Without a valid token it answers 401 and points to the protected-resource metadata, with the scopes to ask for,
 * which is where Claude starts the OAuth flow. Scopes are enforced per tool by {@link DarumaToolScopeFilter}. Ordered
 * before findraco's catch-all chain, after its own {@code /mcp} chain, which never matches these paths.
 */
@Configuration
public class DarumaMcpSecurityConfig {

    @Bean
    @Order(4)
    public SecurityFilterChain darumaMcpChain(
            HttpSecurity http,
            JWKSource<SecurityContext> jwkSource,
            DarumaAuthProperties properties,
            DarumaToolScopes scopes,
            ObjectMapper objectMapper)
            throws Exception {
        String metadataUrl = properties
                .mcpResource()
                .resolve(DarumaMcpRoutes.PUBLIC_METADATA_FOR_MCP)
                .toString();

        return http.securityMatcher(new OrRequestMatcher(
                        PathPatternRequestMatcher.withDefaults().matcher(DarumaMcpRoutes.MCP),
                        PathPatternRequestMatcher.withDefaults().matcher(DarumaMcpRoutes.MCP + "/**"),
                        PathPatternRequestMatcher.withDefaults().matcher(DarumaMcpRoutes.PROTECTED_RESOURCE_METADATA)))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.GET, DarumaMcpRoutes.PROTECTED_RESOURCE_METADATA)
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.decoder(DarumaJwtDecoders.forAudience(
                                jwkSource, properties.issuer(), properties.mcpResource())))
                        .authenticationEntryPoint(challenge(metadataUrl)))
                .addFilterAfter(
                        new DarumaToolScopeFilter(scopes, objectMapper, metadataUrl),
                        BearerTokenAuthenticationFilter.class)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .build();
    }

    /** The 401 that tells an MCP client where to learn how to sign in (RFC 9728) and which scopes to request. */
    private static AuthenticationEntryPoint challenge(String metadataUrl) {
        return (request, response, exception) -> {
            response.setHeader(
                    HttpHeaders.WWW_AUTHENTICATE,
                    "Bearer resource_metadata=\"" + metadataUrl + "\", scope=\"" + DarumaToolScopes.ALL + "\"");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
        };
    }
}
