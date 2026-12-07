package com.lcs.daruma.character.response;

import org.jspecify.annotations.Nullable;

/**
 * The night that starts on a day: its points, whether it was good, when the player woke and the target of the day they
 * woke (HH:mm, absent without one), and how far the wake time was from that target.
 */
public record DayNightResponse(
        int points,
        boolean good,
        @Nullable Integer wakeDriftMinutes,
        String wokeAt,
        @Nullable String wakeTarget) {}
