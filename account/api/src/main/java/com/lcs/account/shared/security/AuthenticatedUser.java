package com.lcs.account.shared.security;

/** The signed-in caller of a request: only the id, so a service reloads what it needs inside its own transaction. */
public record AuthenticatedUser(long id) {

    public String subject() {
        return String.valueOf(id);
    }
}
