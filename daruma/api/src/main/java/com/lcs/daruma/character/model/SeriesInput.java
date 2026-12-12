package com.lcs.daruma.character.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * An activity that repeats weekly on {@code weekdays} from {@code startsOn} through {@code endsOn} (open when null). A
 * habit series has no title, and its time or duration, when null, come from the habit.
 */
public record SeriesInput(
        long id,
        @Nullable String title,
        AgendaKind kind,
        @Nullable String routineCode,
        Set<DayOfWeek> weekdays,
        @Nullable LocalTime start,
        @Nullable Integer durationMinutes,
        LocalDate startsOn,
        @Nullable LocalDate endsOn,
        long version) {

    /** Whether the series produces an occurrence on {@code day}, before any override. */
    public boolean occursOn(LocalDate day) {
        return weekdays.contains(day.getDayOfWeek())
                && !day.isBefore(startsOn)
                && (endsOn == null || !day.isAfter(endsOn));
    }
}
