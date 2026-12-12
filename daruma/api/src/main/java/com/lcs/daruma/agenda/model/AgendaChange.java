package com.lcs.daruma.agenda.model;

import java.time.Instant;
import org.jspecify.annotations.Nullable;

/**
 * One change to the agenda as it was kept: what changed ({@code entity} and its {@code key}: the id of a series or an
 * event, the habit of a habit time), when, and the row as JSON before and after it. {@code before} is null for a
 * creation and {@code after} for a removal.
 */
public record AgendaChange(
        long id,
        Instant at,
        String entity,
        String key,
        @Nullable String before,
        @Nullable String after) {

    public static final String SERIES = "series";
    public static final String EVENT = "event";
    public static final String HABIT_TIME = "habit_time";
}
