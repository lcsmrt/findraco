package com.lcs.daruma.character.response;

import com.lcs.daruma.checkin.response.CheckinResponse;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * What the day asks for and holds: the night expected this morning (the game day's eve) and whether any night was ever
 * recorded, that night when it is in, today's check-in as told, today's wake target and the time the latest recorded
 * night began (to prefill the forms), the routine planned for today and the sessions and pages of today.
 */
public record TodayResponse(
        LocalDate expectedNight,
        boolean anyNight,
        @Nullable TodayNightResponse night,
        @Nullable CheckinResponse checkin,
        @Nullable String wakeTarget,
        @Nullable String lastSleptAt,
        @Nullable PlannedRoutineResponse routine,
        int workouts,
        int pages) {}
