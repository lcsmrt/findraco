package com.lcs.daruma.character.response;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * A night with its points, whether it was good, the times it started and ended (HH:mm, in the night's own zone) and
 * how the player woke (1-5) when told.
 */
public record TodayNightResponse(
        LocalDate night,
        int points,
        boolean good,
        String sleptAt,
        String wokeAt,
        @Nullable Integer wakeFeeling) {}
