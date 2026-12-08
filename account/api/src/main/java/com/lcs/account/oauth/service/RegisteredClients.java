package com.lcs.account.oauth.service;

import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;

/**
 * Every client: the first-party apps from configuration, then the connectors from their allowlisted metadata
 * documents. A first-party id is never fetched as a document. Nothing registers a client at runtime.
 */
public class RegisteredClients implements RegisteredClientRepository {

    private final Map<String, RegisteredClient> firstParty;
    private final RegisteredClientRepository connectors;

    public RegisteredClients(Map<String, RegisteredClient> firstParty, RegisteredClientRepository connectors) {
        this.firstParty = Map.copyOf(firstParty);
        this.connectors = connectors;
    }

    /** The first-party app with this client id, if it is one. */
    public Optional<RegisteredClient> firstParty(String clientId) {
        return Optional.ofNullable(firstParty.get(clientId));
    }

    @Override
    public @Nullable RegisteredClient findByClientId(String clientId) {
        RegisteredClient app = firstParty.get(clientId);
        return app != null ? app : connectors.findByClientId(clientId);
    }

    /** The registered id is the client id, for both kinds. */
    @Override
    public @Nullable RegisteredClient findById(String id) {
        return findByClientId(id);
    }

    @Override
    public void save(RegisteredClient registeredClient) {
        throw new UnsupportedOperationException("Clients come from configuration and metadata documents.");
    }
}
