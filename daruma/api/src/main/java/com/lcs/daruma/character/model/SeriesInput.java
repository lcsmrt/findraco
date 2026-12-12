package com.lcs.daruma.character.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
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

    /** The weekdays as the bit mask a series is stored with: bit 0 for Sunday through bit 6 for Saturday. */
    public static int maskOf(Set<DayOfWeek> weekdays) {
        int mask = 0;
        for (DayOfWeek day : weekdays) {
            mask |= 1 << (day.getValue() % 7);
        }
        return mask;
    }

    /** The weekdays a stored bit mask stands for. */
    public static Set<DayOfWeek> weekdaysOf(int mask) {
        Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            if ((mask & (1 << (day.getValue() % 7))) != 0) {
                days.add(day);
            }
        }
        return days;
    }
}
