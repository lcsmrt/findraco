package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * What the agenda needs to know about a day besides its activities: the wake targets that bound the awake window (this
 * day's and the next day's, none when unset), what was recorded that day (the routine of each session, null for one without, and whether pages were read), and
 * the range a block can still be moved in: from {@code today} through {@code lastMovableDay}, the last day of today's
 * week.
 */
public record AgendaDayFacts(
        @Nullable LocalTime wake,
        @Nullable LocalTime nextWake,
        List<@Nullable String> sessions,
        boolean reading,
        LocalDate today,
        LocalDate lastMovableDay) {}
