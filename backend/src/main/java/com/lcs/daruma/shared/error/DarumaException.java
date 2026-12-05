package com.lcs.daruma.shared.error;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;

/**
 * A broken rule, answered as a problem with its own type and status. Each feature nests its subclasses in {@code
 * XxxExceptions}. The message is the problem's {@code detail}: for a night rule it is the user-facing Portuguese text
 * of the spec, which the PWA shows and Claude reads; it never carries personal data.
 */
public abstract class DarumaException extends RuntimeException {

    private final DarumaProblemType type;
    private final HttpStatus status;
    private final @Nullable String field;

    protected DarumaException(DarumaProblemType type, HttpStatus status, @Nullable String field, String detail) {
        super(detail);
        this.type = type;
        this.status = status;
        this.field = field;
    }

    protected DarumaException(DarumaProblemType type, HttpStatus status, String detail) {
        this(type, status, null, detail);
    }

    public DarumaProblemType type() {
        return type;
    }

    public HttpStatus status() {
        return status;
    }

    public @Nullable String field() {
        return field;
    }
}
