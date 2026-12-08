package com.lcs.daruma.mcp.config;

import com.lcs.daruma.shared.error.DarumaProblems;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Enforces the scope of each tool before the MCP server sees the call: a {@code tools/call} whose tool needs a scope
 * the token lacks is answered 403 with the MCP step-up challenge ({@code insufficient_scope}, the scopes to ask for and
 * where to learn how), and nothing reaches the tool, so nothing is stored. It reads the JSON-RPC body (bounded, then
 * handed on re-readable); every other request, and a request without a verified token (the chain answers that 401),
 * passes untouched.
 */
final class DarumaToolScopeFilter extends OncePerRequestFilter {

    /** A tool call is a few hundred bytes; anything larger is not one and is refused before it is parsed. */
    static final int MAX_BODY_BYTES = 64 * 1024;

    private static final String SCOPE_PREFIX = "SCOPE_";

    private final DarumaToolScopes scopes;
    private final ObjectMapper objectMapper;
    private final String challenge;

    DarumaToolScopeFilter(DarumaToolScopes scopes, ObjectMapper objectMapper, String metadataUrl) {
        this.scopes = scopes;
        this.objectMapper = objectMapper;
        this.challenge = "Bearer error=\"insufficient_scope\", scope=\"" + DarumaToolScopes.ALL
                + "\", resource_metadata=\"" + metadataUrl + "\"";
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !HttpMethod.POST.matches(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken)) {
            chain.doFilter(request, response);
            return;
        }
        byte[] body = request.getInputStream().readNBytes(MAX_BODY_BYTES + 1);
        if (body.length > MAX_BODY_BYTES) {
            response.setStatus(HttpStatus.CONTENT_TOO_LARGE.value());
            response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            objectMapper.writeValue(
                    response.getOutputStream(),
                    DarumaProblems.forStatus(HttpStatus.CONTENT_TOO_LARGE, "The request body is too large."));
            return;
        }
        Set<String> granted = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith(SCOPE_PREFIX))
                .map(authority -> authority.substring(SCOPE_PREFIX.length()))
                .collect(Collectors.toSet());
        if (!granted.containsAll(requiredScopes(body))) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setHeader(HttpHeaders.WWW_AUTHENTICATE, challenge);
            return;
        }
        chain.doFilter(new CachedBodyRequest(request, body), response);
    }

    /** The scopes of every tool a body calls; a body that is not JSON-RPC calls none, and the server answers it. */
    private Set<String> requiredScopes(byte[] body) {
        JsonNode root;
        try {
            root = objectMapper.readTree(body);
        } catch (RuntimeException exception) {
            return Set.of();
        }
        List<JsonNode> messages = new ArrayList<>();
        if (root.isArray()) {
            root.forEach(messages::add);
        } else {
            messages.add(root);
        }
        return messages.stream()
                .filter(message -> "tools/call".equals(message.path("method").asString()))
                .map(message -> message.path("params").path("name").asString())
                .flatMap(name -> scopes.scopeOf(name).stream())
                .collect(Collectors.toSet());
    }
}
