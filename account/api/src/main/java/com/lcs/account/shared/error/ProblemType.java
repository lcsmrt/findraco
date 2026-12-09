package com.lcs.account.shared.error;

import java.net.URI;

/**
 * Every problem the API answers, one slug each. The slug is contract: clients branch on it and map it to
 * their own copy, so a slug is never renamed and a new rule gets a new slug.
 */
public enum ProblemType {
    // Any endpoint
    MALFORMED_REQUEST("malformed-request"),
    UNSUPPORTED_REQUEST("unsupported-request"),
    VALIDATION_FAILED("validation-failed"),
    UNAUTHENTICATED("unauthenticated"),
    FORBIDDEN("forbidden"),
    NOT_FOUND("not-found"),
    RATE_LIMITED("rate-limited"),
    INTERNAL("internal"),
    // Credentials
    INVALID_CREDENTIALS("invalid-credentials"),
    RESET_TOKEN_INVALID("reset-token-invalid"),
    EMAIL_TAKEN("email-taken"),
    CURRENT_PASSWORD_WRONG("current-password-wrong");

    private static final String PREFIX = "urn:account:problem:";

    private final String slug;

    ProblemType(String slug) {
        this.slug = slug;
    }

    public String slug() {
        return slug;
    }

    public URI uri() {
        return URI.create(PREFIX + slug);
    }
}
