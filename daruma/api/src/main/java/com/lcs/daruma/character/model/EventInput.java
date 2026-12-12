package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalTime;
import org.jspecify.annotations.Nullable;

/**
 * One row of the agenda that is not a series occurrence by itself: a single activity ({@code seriesId} null) or the
 * override of the occurrence of {@code seriesId} that fell on {@code originalDay} (moved to {@code day}, retimed, or
 * {@code cancelled}).
 */
public record EventInput(
        long id,
        @Nullable Long seriesId,
        @Nullable LocalDate originalDay,
        LocalDate day,
        @Nullable String title,
        AgendaKind kind,
        @Nullable String routineCode,
        @Nullable LocalTime start,
        @Nullable Integer durationMinutes,
        boolean cancelled,
        long version) {}
