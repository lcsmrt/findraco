package com.lcs.findraco.auth.model;

/** The product a session belongs to; it is stored with the session and only that product's endpoints renew it. */
public enum SessionAudience {
    FINDRACO("findraco"),
    DARUMA("daruma");

    private final String value;

    SessionAudience(String value) {
        this.value = value;
    }

    /** The text stored in {@code user_sessions.audience}. */
    public String value() {
        return value;
    }
}
