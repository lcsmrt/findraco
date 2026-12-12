package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * What the agenda needs to know about a day besides its activities: the wake targets that end its night's sleep (this
 * day's, which ends the sleep that began the evening before, and the next day's, none when unset), what was recorded
 * that day (the routine of each session, null for one without, and whether pages were read), {@code today}, the first
 * day a block can still be moved to, and {@code now}, the instant on the player's clock that today's free time counts
 * from. {@code previousSessions} and {@code previousReading} are the same records of the day before, which tell
 * whether a block that began then and runs past midnight is done.
 */
public record AgendaDayFacts(
        @Nullable LocalTime wake,
        @Nullable LocalTime nextWake,
        List<@Nullable String> sessions,
        boolean reading,
        LocalDate today,
        LocalDateTime now,
        List<@Nullable String> previousSessions,
        boolean previousReading) {

    /** Facts of a day whose day before recorded nothing. */
    public AgendaDayFacts(
            @Nullable LocalTime wake,
            @Nullable LocalTime nextWake,
            List<@Nullable String> sessions,
            boolean reading,
            LocalDate today,
            LocalDateTime now) {
        this(wake, nextWake, sessions, reading, today, now, List.of(), false);
    }
}
