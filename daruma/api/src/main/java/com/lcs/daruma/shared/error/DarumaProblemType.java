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
    MACHINE_NAME_TAKEN("machine-name-taken"),
    MACHINE_NOT_FOUND("machine-not-found"),
    MACHINE_BASE_NOT_ALLOWED("machine-base-not-allowed"),
    EQUIVALENCE_INVALID("equivalence-invalid"),
    BOOK_NOT_FOUND("book-not-found"),
    NO_FOLGA_AVAILABLE("no-folga-available"),
    FOLGA_OUTSIDE_WINDOW("folga-outside-window"),
    DAY_ALREADY_COUNTS("day-already-counts"),
    FOCUS_NOT_STABLE("focus-not-stable"),
    QUESTION_NOT_OPEN("question-not-open"),
    MOVE_NOT_ALLOWED("move-not-allowed"),
    EVENT_NOT_FOUND("event-not-found"),
    SLEEP_SERIES_REQUIRED("sleep-series-required"),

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

    /** The problem a slug names. */
    public static DarumaProblemType ofSlug(String slug) {
        for (DarumaProblemType type : values()) {
            if (type.slug.equals(slug)) {
                return type;
            }
        }
        throw new IllegalStateException("Unknown problem slug: " + slug);
    }

    public URI uri() {
        return URI.create(PREFIX + slug);
    }
}
