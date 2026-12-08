package com.lcs.account.oauth.service;

import com.lcs.account.oauth.model.Grant;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The grants the provider issued, one row each in {@code oauth2_authorization}, whose principal name is the user id:
 * the apps' sign-ins and the connectors'. Ending a grant makes its refresh token fail; no new token is issued.
 */
@Service
public class GrantService {

    private final JdbcOperations jdbc;
    private final OAuth2AuthorizationService authorizations;

    public GrantService(JdbcOperations jdbc, OAuth2AuthorizationService authorizations) {
        this.jdbc = jdbc;
        this.authorizations = authorizations;
    }

    /** Ends every grant of the user and answers what it ended. */
    @Transactional
    public List<Grant> revokeAll(String subject) {
        List<Grant> grants = grantsOf(subject);
        jdbc.update("DELETE FROM oauth2_authorization WHERE principal_name = ?", subject);
        return grants;
    }

    /** Ends the user's grants issued from the account session {@code sid} and answers what it ended. */
    @Transactional
    public List<Grant> revokeSession(String subject, String sid) {
        List<Grant> grants = grantsOf(subject).stream()
                .filter(grant -> sid.equals(grant.sid()))
                .toList();
        grants.forEach(grant -> jdbc.update("DELETE FROM oauth2_authorization WHERE id = ?", grant.id()));
        return grants;
    }

    private List<Grant> grantsOf(String subject) {
        return jdbc
                .queryForList("SELECT id FROM oauth2_authorization WHERE principal_name = ?", String.class, subject)
                .stream()
                .map(authorizations::findById)
                .filter(Objects::nonNull)
                .map(authorization -> new Grant(
                        authorization.getId(),
                        authorization.getRegisteredClientId(),
                        authorization.getPrincipalName(),
                        sid(authorization)))
                .toList();
    }

    private static @Nullable String sid(OAuth2Authorization authorization) {
        OAuth2Authorization.Token<OidcIdToken> idToken = authorization.getToken(OidcIdToken.class);
        return idToken == null ? null : idToken.getToken().getClaimAsString("sid");
    }
}
