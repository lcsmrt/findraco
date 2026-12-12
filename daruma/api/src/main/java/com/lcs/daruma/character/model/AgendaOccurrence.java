package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalTime;
import org.jspecify.annotations.Nullable;

/**
 * One activity on one day as the agenda stores it, before the habit time or the history decide its time and length:
 * {@code seriesId} is set for the occurrence of a series, {@code eventId} for a single or an override; {@code version} is the stored row's, the series' for an occurrence of a series.
 */
public record AgendaOccurrence(
        @Nullable Long seriesId,
        @Nullable Long eventId,
        long version,
        LocalDate day,
        @Nullable String title,
        AgendaKind kind,
        @Nullable String routineCode,
        @Nullable LocalTime start,
        @Nullable Integer durationMinutes) {}
