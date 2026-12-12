package com.lcs.daruma.agenda.model;

import com.lcs.daruma.character.model.AgendaInput;
import com.lcs.daruma.character.model.AgendaKind;
import com.lcs.daruma.character.model.EventInput;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.HabitTime;
import com.lcs.daruma.character.model.SeriesInput;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Every change the agenda went through, from which the agenda as it stood at any instant is rebuilt: each series,
 * event and habit time is the row its last change at or before the instant left, none once that change removed it.
 * Nothing reads it on a screen yet; the plan of a day, as it began, is read from here.
 */
public record AgendaHistory(List<AgendaChange> changes) {

    private static final ObjectMapper JSON = JsonMapper.builder().build();

    /** The agenda as it stood at {@code at}: what the stored changes up to then, inclusive, left standing. */
    public AgendaInput planAt(Instant at) {
        Map<String, AgendaChange> series = new LinkedHashMap<>();
        Map<String, AgendaChange> events = new LinkedHashMap<>();
        Map<String, AgendaChange> habitTimes = new LinkedHashMap<>();
        changes.stream()
                .filter(change -> !change.at().isAfter(at))
                .sorted(Comparator.comparing(AgendaChange::at).thenComparingLong(AgendaChange::id))
                .forEach(change -> {
                    switch (change.entity()) {
                        case AgendaChange.SERIES -> series.put(change.key(), change);
                        case AgendaChange.EVENT -> events.put(change.key(), change);
                        default -> habitTimes.put(change.key(), change);
                    }
                });
        List<SeriesInput> standingSeries = new ArrayList<>();
        series.values().stream()
                .map(AgendaChange::after)
                .filter(after -> after != null)
                .forEach(after -> standingSeries.add(seriesOf(JSON.readTree(after))));
        List<EventInput> standingEvents = new ArrayList<>();
        events.values().stream()
                .map(AgendaChange::after)
                .filter(after -> after != null)
                .forEach(after -> standingEvents.add(eventOf(JSON.readTree(after))));
        Map<Habit, HabitTime> times = new EnumMap<>(Habit.class);
        habitTimes.values().stream()
                .map(AgendaChange::after)
                .filter(after -> after != null)
                .forEach(after -> {
                    JsonNode row = JSON.readTree(after);
                    times.put(
                            Habit.valueOf(row.path("habit").asString().toUpperCase(Locale.ROOT)),
                            new HabitTime(time(row, "start_time"), integer(row, "duration_minutes")));
                });
        return new AgendaInput(standingSeries, standingEvents, times, Map.of());
    }

    private static SeriesInput seriesOf(JsonNode row) {
        return new SeriesInput(
                row.path("id").asLong(),
                text(row, "title"),
                AgendaKind.ofColumn(row.path("kind").asString()),
                text(row, "routine_code"),
                SeriesInput.weekdaysOf(row.path("weekdays").asInt()),
                time(row, "start_time"),
                integer(row, "duration_minutes"),
                LocalDate.parse(row.path("starts_on").asString()),
                date(row, "ends_on"),
                row.path("version").asLong());
    }

    private static EventInput eventOf(JsonNode row) {
        return new EventInput(
                row.path("id").asLong(),
                row.path("series_id").isNull() ? null : row.path("series_id").asLong(),
                date(row, "original_day"),
                LocalDate.parse(row.path("day").asString()),
                text(row, "title"),
                AgendaKind.ofColumn(row.path("kind").asString()),
                text(row, "routine_code"),
                time(row, "start_time"),
                integer(row, "duration_minutes"),
                row.path("cancelled").asBoolean(),
                row.path("version").asLong());
    }

    private static @Nullable String text(JsonNode row, String field) {
        return row.path(field).isNull() ? null : row.path(field).asString();
    }

    private static @Nullable LocalTime time(JsonNode row, String field) {
        String text = text(row, field);
        return text == null ? null : LocalTime.parse(text);
    }

    private static @Nullable LocalDate date(JsonNode row, String field) {
        String text = text(row, field);
        return text == null ? null : LocalDate.parse(text);
    }

    private static @Nullable Integer integer(JsonNode row, String field) {
        return row.path(field).isNull() ? null : row.path(field).asInt();
    }
}
