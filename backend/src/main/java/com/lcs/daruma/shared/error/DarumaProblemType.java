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

    // Nights
    NIGHT_NOT_STARTED("night-not-started"),
    NIGHT_PAUSED("night-paused"),
    RECORD_WINDOW_CLOSED("record-window-closed"),
    FOLGA_TOO_LATE("folga-too-late"),
    FOLGA_ALREADY_USED("folga-already-used"),
    RESULT_NOT_RECORDABLE("result-not-recordable"),
    FOLGA_NOT_REMOVABLE("folga-not-removable"),
    NO_FOLGA_TO_REMOVE("no-folga-to-remove"),

    // Pauses
    PAUSE_STARTS_TOO_EARLY("pause-starts-too-early"),
    PAUSE_RANGE_INVALID("pause-range-invalid"),
    PAUSE_OVERLAPS("pause-overlaps"),
    PAUSE_NOT_FOUND("pause-not-found"),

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
