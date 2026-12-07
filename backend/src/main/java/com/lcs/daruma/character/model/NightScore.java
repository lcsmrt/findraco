package com.lcs.daruma.character.model;

import java.time.LocalTime;
import java.util.Optional;

/** How a night scored: its three points (regularity only with data), the SRI behind it and whether it is good. */
public record NightScore(
        SleepNight night,
        long durationMinutes,
        LocalTime midpoint,
        boolean durationPoint,
        boolean timingPoint,
        Optional<Regularity> regularity,
        boolean regularityPoint,
        int points,
        boolean good) {}
