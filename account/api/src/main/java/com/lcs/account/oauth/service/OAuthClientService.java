package com.lcs.account.oauth.service;

import com.lcs.account.oauth.config.FirstPartyClient;
import com.lcs.account.oauth.config.OAuthProperties;
import com.lcs.account.oauth.exception.OAuthExceptions;
import com.lcs.account.oauth.response.ClientResponse;
import java.net.URI;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.stereotype.Service;

@Service
public class OAuthClientService {

    private static final OAuth2TokenType STATE = new OAuth2TokenType(OAuth2ParameterNames.STATE);

    private final RegisteredClientRepository clients;
    private final OAuth2AuthorizationService authorizations;
    private final OAuthProperties properties;

    public OAuthClientService(
            RegisteredClientRepository clients, OAuth2AuthorizationService authorizations, OAuthProperties properties) {
        this.clients = clients;
        this.authorizations = authorizations;
        this.properties = properties;
    }

    /**
     * The pages' view of a known client; any other id is not found. The host shown is the one of the redirect URI the
     * pending authorization asked for (found by the consent {@code state}); without a pending authorization of this
     * client it is the first of the client's registered hosts. A first-party app also names its home.
     */
    public ClientResponse client(String clientId, @Nullable String state) {
        RegisteredClient client = clients.findByClientId(clientId);
        if (client == null) {
            throw new OAuthExceptions.ClientNotFoundException();
        }
        String redirectHost = requestedHost(client, state);
        if (redirectHost == null) {
            redirectHost = firstHost(client);
        }
        FirstPartyClient app = properties.clients().get(clientId);
        return new ClientResponse(
                client.getClientName(),
                redirectHost,
                app == null ? null : app.homeUri().toString());
    }

    /** Where a first-party app hears that a session of its users ended; empty for any other client. */
    public Optional<URI> backChannelLogoutUri(String clientId) {
        return Optional.ofNullable(properties.clients().get(clientId)).map(FirstPartyClient::backChannelLogoutUri);
    }

    /** The issuer every token names. */
    public URI issuer() {
        return properties.issuer();
    }

    private @Nullable String requestedHost(RegisteredClient client, @Nullable String state) {
        OAuth2Authorization pending = state == null ? null : authorizations.findByToken(state, STATE);
        if (pending == null || !pending.getRegisteredClientId().equals(client.getId())) {
            return null;
        }
        OAuth2AuthorizationRequest request = pending.getAttribute(OAuth2AuthorizationRequest.class.getName());
        return request == null || request.getRedirectUri() == null
                ? null
                : URI.create(request.getRedirectUri()).getHost();
    }

    private static String firstHost(RegisteredClient client) {
        return client.getRedirectUris().stream()
                .map(uri -> URI.create(uri).getHost())
                .sorted()
                .findFirst()
                .orElseThrow();
    }
}
