package com.lcs.daruma.shared.error;

import java.net.URI;

/**
 * Every problem Daruma answers, one slug each. The slug is contract: clients branch on it and map it to their own
 * copy, so a slug is never renamed and a new rule gets a new slug.
 */
public enum DarumaProblemType {
    // Any endpoint
    MALFORMED_REQUEST("malformed-request"),
    UNSUPPORTED_REQUEST("unsupported-request"),
    VALIDATION_FAILED("validation-failed"),
    UNAUTHENTICATED("unauthenticated"),
    FORBIDDEN("forbidden"),
    NOT_FOUND("not-found"),
    INTERNAL("internal"),

    // Records
    FUTURE_DAY("future-day"),
    NIGHT_NOT_FINISHED("night-not-finished"),
    INVALID_SLEEP_TIMES("invalid-sleep-times"),
    EXERCISE_NOT_IN_CATALOG("exercise-not-in-catalog"),
    GYM_NOT_FOUND("gym-not-found"),
    BOOK_NOT_FOUND("book-not-found"),

    // Account
    DELETE_NOT_CONFIRMED("delete-not-confirmed");

    private static final String PREFIX = "urn:daruma:problem:";

    private final String slug;

    DarumaProblemType(String slug) {
        this.slug = slug;
    }

    public String slug() {
        return slug;
    }

    public URI uri() {
        return URI.create(PREFIX + slug);
    }
}
