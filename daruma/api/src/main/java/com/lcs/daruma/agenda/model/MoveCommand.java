package com.lcs.daruma.agenda.model;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * Moves one block to {@code toDay}. The block is a stored event ({@code eventId}, a single or an override, with the
 * {@code version} the caller read) or the occurrence of a series on {@code day}.
 */
public record MoveCommand(
        @Nullable Long eventId,
        @Nullable Long seriesId,
        @Nullable LocalDate day,
        @Nullable Long version,
        LocalDate toDay) {}
