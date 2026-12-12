package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.jspecify.annotations.Nullable;

/**
 * Lays the agenda out. Pure: the repositories hand over the stored series, events and habit times, and a day's
 * occurrences are expanded from them: each series on its weekdays within its dates, minus the occurrences an override
 * replaced or cancelled, plus the overrides that landed on the day and the single activities.
 */
public final class AgendaEngine {

    private static final Comparator<AgendaOccurrence> BY_NAME = Comparator.comparing(
            (AgendaOccurrence o) -> o.routineCode() != null ? o.routineCode() : o.title() != null ? o.title() : "");

    private AgendaEngine() {}

    /** The activities of {@code day} in start order, those without a time last. */
    public static List<AgendaOccurrence> occurrences(AgendaInput agenda, LocalDate day) {
        List<AgendaOccurrence> found = new ArrayList<>();
        for (SeriesInput series : agenda.series()) {
            if (series.occursOn(day) && !replaced(agenda, series, day)) {
                found.add(new AgendaOccurrence(
                        series.id(),
                        null,
                        day,
                        series.title(),
                        series.kind(),
                        series.routineCode(),
                        series.start(),
                        series.durationMinutes()));
            }
        }
        for (EventInput event : agenda.events()) {
            if (event.day().equals(day) && !event.cancelled()) {
                found.add(new AgendaOccurrence(
                        event.seriesId(),
                        event.id(),
                        day,
                        event.title(),
                        event.kind(),
                        event.routineCode(),
                        event.start(),
                        event.durationMinutes()));
            }
        }
        found.sort(Comparator.comparing(
                        (AgendaOccurrence o) -> startOf(agenda, o), Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(BY_NAME));
        return found;
    }

    /** The routines planned for {@code day}, in start order; an empty list when the day plans none. */
    public static List<String> routinesOn(AgendaInput agenda, LocalDate day) {
        return occurrences(agenda, day).stream()
                .filter(o -> o.kind() == AgendaKind.TREINO && o.routineCode() != null)
                .map(AgendaOccurrence::routineCode)
                .toList();
    }

    /** The routines planned on each day from {@code from} through {@code to}, only for the days that plan any. */
    public static Map<LocalDate, List<String>> plans(AgendaInput agenda, LocalDate from, LocalDate to) {
        Map<LocalDate, List<String>> plans = new TreeMap<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            List<String> routines = routinesOn(agenda, day);
            if (!routines.isEmpty()) {
                plans.put(day, routines);
            }
        }
        return plans;
    }

    /** The time of the block: its own, else the habit's, else none. */
    static @Nullable LocalTime startOf(AgendaInput agenda, AgendaOccurrence occurrence) {
        if (occurrence.start() != null) {
            return occurrence.start();
        }
        return occurrence
                .kind()
                .habit()
                .map(agenda.habitTimes()::get)
                .map(HabitTime::start)
                .orElse(null);
    }

    private static boolean replaced(AgendaInput agenda, SeriesInput series, LocalDate day) {
        return agenda.events().stream()
                .anyMatch(e -> e.seriesId() != null && e.seriesId() == series.id() && day.equals(e.originalDay()));
    }
}
