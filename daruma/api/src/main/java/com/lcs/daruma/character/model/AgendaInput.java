package com.lcs.daruma.character.model;

import java.util.List;
import java.util.Map;

/**
 * What the agenda stores for a player: the weekly series, the single activities and overrides, and the habit times; plus
 * {@code routineMinutes}, the minutes of each routine's recorded sessions oldest first, which a workout block's length
 * is read from.
 */
public record AgendaInput(
        List<SeriesInput> series,
        List<EventInput> events,
        Map<Habit, HabitTime> habitTimes,
        Map<String, List<Integer>> routineMinutes) {

    public static final AgendaInput EMPTY = new AgendaInput(List.of(), List.of(), Map.of(), Map.of());

    public AgendaInput withRoutineMinutes(Map<String, List<Integer>> minutes) {
        return new AgendaInput(series, events, habitTimes, minutes);
    }
}
