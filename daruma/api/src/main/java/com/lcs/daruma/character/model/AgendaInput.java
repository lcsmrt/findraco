package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * What the agenda stores for a player: the weekly series, the single activities and overrides, and the habit times; plus
 * {@code routineMinutes}, the minutes of each routine's recorded sessions oldest first, which a workout block's length
 * is read from, and {@code sessionRoutines}, the routine of each session recorded on a day in recording order (null
 * for a session without one), which marks the day's workout blocks as done.
 */
public record AgendaInput(
        List<SeriesInput> series,
        List<EventInput> events,
        Map<Habit, HabitTime> habitTimes,
        Map<String, List<Integer>> routineMinutes,
        Map<LocalDate, List<@Nullable String>> sessionRoutines) {

    public static final AgendaInput EMPTY = new AgendaInput(List.of(), List.of(), Map.of(), Map.of());

    public AgendaInput(
            List<SeriesInput> series,
            List<EventInput> events,
            Map<Habit, HabitTime> habitTimes,
            Map<String, List<Integer>> routineMinutes) {
        this(series, events, habitTimes, routineMinutes, Map.of());
    }

    public AgendaInput withSessions(
            Map<String, List<Integer>> minutes, Map<LocalDate, List<@Nullable String>> routinesByDay) {
        return new AgendaInput(series, events, habitTimes, minutes, routinesByDay);
    }
}
