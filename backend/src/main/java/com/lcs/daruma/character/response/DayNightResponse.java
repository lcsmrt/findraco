package com.lcs.daruma.character.response;

import org.jspecify.annotations.Nullable;

/** The night that starts on a day: its points, whether it was good and how far the wake time was from the target. */
public record DayNightResponse(
        int points, boolean good, @Nullable Integer wakeDriftMinutes) {}
