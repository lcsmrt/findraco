package com.lcs.findraco.shared.security;

import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;

/** The caller of a request: only the id, so a service reloads what it needs inside its own transaction. */
public record AuthenticatedUser(long id) {

    /** The user of an app session: the account's subject is the user's id here ({@code users.id = sub}). */
    public static Optional<AuthenticatedUser> of(@Nullable Authentication authentication) {
        return authentication instanceof OAuth2AuthenticationToken session
                ? Optional.of(ofSubject(session.getName()))
                : Optional.empty();
    }

    public static AuthenticatedUser ofSubject(String subject) {
        return new AuthenticatedUser(Long.parseLong(subject));
    }
}
