package com.lcs.daruma.character.response;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** One day of the agenda: what was planned, the wake target, and what was done. */
public record WeekDayResponse(
        LocalDate date,
        @Nullable String plannedRoutine,
        @Nullable String wakeTarget,
        @Nullable DayNightResponse night,
        @Nullable LegacyNightResponse legacy,
        boolean checkin,
        int workouts,
        int pages,
        List<String> folgas) {}
