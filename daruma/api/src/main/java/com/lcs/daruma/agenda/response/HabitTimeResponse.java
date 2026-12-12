package com.lcs.daruma.agenda.response;

import org.jspecify.annotations.Nullable;

/** Where a habit's block sits on every day it is planned; no duration means the history or the default decides it. */
public record HabitTimeResponse(
        String habit, String start, @Nullable Integer durationMinutes) {}
