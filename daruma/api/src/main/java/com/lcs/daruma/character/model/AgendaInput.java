package com.lcs.daruma.character.model;

import java.util.List;
import java.util.Map;

/** What the agenda stores for a player: the weekly series, the single activities and overrides, and the habit times. */
public record AgendaInput(List<SeriesInput> series, List<EventInput> events, Map<Habit, HabitTime> habitTimes) {

    public static final AgendaInput EMPTY = new AgendaInput(List.of(), List.of(), Map.of());
}
