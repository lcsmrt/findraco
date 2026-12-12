package com.lcs.daruma.agenda.model;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** Names one activity: a stored event ({@code eventId}), or the occurrence of a series on {@code day}. */
public record EventRef(
        @Nullable Long eventId,
        @Nullable Long seriesId,
        @Nullable LocalDate day) {}
