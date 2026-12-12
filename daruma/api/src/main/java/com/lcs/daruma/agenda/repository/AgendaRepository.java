package com.lcs.daruma.agenda.repository;

import com.lcs.daruma.character.model.AgendaKind;
import com.lcs.daruma.character.model.EventInput;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.model.HabitTime;
import com.lcs.daruma.character.model.SeriesInput;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * The agenda's rows: weekly series, single activities with the overrides of a series' occurrences, and the habit times.
 * A series stores its weekdays as a bit mask, bit 0 for Sunday through bit 6 for Saturday.
 */
@Repository
@DependsOn("darumaMigrations")
public class AgendaRepository {

    private static final String SERIES_COLUMNS =
            "SELECT id, title, kind, routine_code, weekdays, start_time, duration_minutes, starts_on, "
                    + "ends_on, version FROM agenda_series ";

    private static final String EVENT_COLUMNS = "SELECT id, series_id, original_day, day, title, kind, routine_code, "
            + "start_time, duration_minutes, cancelled, version FROM agenda_events ";

    private final JdbcClient jdbc;

    public AgendaRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<SeriesInput> seriesOf(long playerId) {
        return jdbc.sql(SERIES_COLUMNS + "WHERE player_id = :player ORDER BY id")
                .param("player", playerId)
                .query(AgendaRepository::seriesRow)
                .list();
    }

    /** The series stored under an idempotency key, when the call was made before. */
    public Optional<SeriesInput> seriesByKey(long playerId, String key) {
        return jdbc.sql(SERIES_COLUMNS + "WHERE player_id = :player AND idempotency_key = :key")
                .param("player", playerId)
                .param("key", key)
                .query(AgendaRepository::seriesRow)
                .optional();
    }

    /** The single activity stored under an idempotency key, when the call was made before. */
    public Optional<EventInput> eventByKey(long playerId, String key) {
        return jdbc.sql(EVENT_COLUMNS + "WHERE player_id = :player AND idempotency_key = :key")
                .param("player", playerId)
                .param("key", key)
                .query(AgendaRepository::eventRow)
                .optional();
    }

    private static SeriesInput seriesRow(ResultSet rs, int row) throws SQLException {
        return new SeriesInput(
                rs.getLong("id"),
                rs.getString("title"),
                AgendaKind.ofColumn(rs.getString("kind")),
                rs.getString("routine_code"),
                weekdaysOf(rs.getInt("weekdays")),
                rs.getObject("start_time", LocalTime.class),
                integer(rs, "duration_minutes"),
                rs.getObject("starts_on", LocalDate.class),
                rs.getObject("ends_on", LocalDate.class),
                rs.getLong("version"));
    }

    public List<EventInput> eventsOf(long playerId) {
        return jdbc.sql(EVENT_COLUMNS + "WHERE player_id = :player ORDER BY id")
                .param("player", playerId)
                .query(AgendaRepository::eventRow)
                .list();
    }

    private static EventInput eventRow(ResultSet rs, int row) throws SQLException {
        return new EventInput(
                rs.getLong("id"),
                rs.getObject("series_id", Long.class),
                rs.getObject("original_day", LocalDate.class),
                rs.getObject("day", LocalDate.class),
                rs.getString("title"),
                AgendaKind.ofColumn(rs.getString("kind")),
                rs.getString("routine_code"),
                rs.getObject("start_time", LocalTime.class),
                integer(rs, "duration_minutes"),
                rs.getBoolean("cancelled"),
                rs.getLong("version"));
    }

    public Map<Habit, HabitTime> habitTimesOf(long playerId) {
        Map<Habit, HabitTime> times = new EnumMap<>(Habit.class);
        jdbc.sql("SELECT habit, start_time, duration_minutes FROM agenda_habit_times WHERE player_id = :player")
                .param("player", playerId)
                .query((rs, row) -> times.put(
                        Habit.valueOf(rs.getString("habit").toUpperCase(Locale.ROOT)),
                        new HabitTime(rs.getObject("start_time", LocalTime.class), integer(rs, "duration_minutes"))))
                .list();
        return times;
    }

    /** Removes the single training events of the day (an override of a series stays). */
    public void deleteTrainingSingles(long playerId, LocalDate day) {
        jdbc.sql("DELETE FROM agenda_events WHERE player_id = :player AND day = :day AND series_id IS NULL "
                        + "AND kind = 'treino'")
                .param("player", playerId)
                .param("day", day)
                .update();
    }

    public void insertTrainingSingle(long playerId, LocalDate day, String routineCode) {
        jdbc.sql("INSERT INTO agenda_events (player_id, day, kind, routine_code) "
                        + "VALUES (:player, :day, 'treino', :code)")
                .param("player", playerId)
                .param("day", day)
                .param("code", routineCode)
                .update();
    }

    /** Moves a stored event to {@code day}; 0 when the event is not the player's or its version is no longer {@code version}. */
    public int moveEvent(long playerId, long eventId, long version, LocalDate day) {
        return jdbc.sql("UPDATE agenda_events SET day = :day, version = version + 1 "
                        + "WHERE id = :id AND player_id = :player AND version = :version")
                .param("day", day)
                .param("id", eventId)
                .param("player", playerId)
                .param("version", version)
                .update();
    }

    /**
     * Stores the override of {@code series}' occurrence of {@code originalDay}: on {@code day}, with its own time and
     * length ({@code start} and {@code duration}, the series' when null), or hidden when {@code cancelled}.
     */
    public void insertOverride(
            long playerId,
            SeriesInput series,
            LocalDate originalDay,
            LocalDate day,
            @Nullable LocalTime start,
            @Nullable Integer duration,
            boolean cancelled) {
        jdbc.sql("INSERT INTO agenda_events (player_id, series_id, original_day, day, title, kind, routine_code, "
                        + "start_time, duration_minutes, cancelled) VALUES (:player, :series, :original, :day, "
                        + ":title, :kind, :code, :start, :duration, :cancelled)")
                .param("player", playerId)
                .param("series", series.id())
                .param("original", originalDay)
                .param("day", day)
                .param("title", series.title())
                .param("kind", series.kind().column())
                .param("code", series.routineCode())
                .param("start", start != null ? start : series.start())
                .param("duration", duration != null ? duration : series.durationMinutes())
                .param("cancelled", cancelled)
                .update();
    }

    public long insertSeries(
            long playerId,
            @Nullable String title,
            AgendaKind kind,
            @Nullable String routineCode,
            Set<DayOfWeek> weekdays,
            @Nullable LocalTime start,
            @Nullable Integer duration,
            LocalDate startsOn,
            @Nullable LocalDate endsOn,
            @Nullable String idempotencyKey) {
        return jdbc.sql("INSERT INTO agenda_series (player_id, title, kind, routine_code, weekdays, start_time, "
                        + "duration_minutes, starts_on, ends_on, idempotency_key) VALUES (:player, :title, :kind, "
                        + ":code, :weekdays, :start, :duration, :startsOn, :endsOn, :key) RETURNING id")
                .param("key", idempotencyKey)
                .param("player", playerId)
                .param("title", title)
                .param("kind", kind.column())
                .param("code", routineCode)
                .param("weekdays", maskOf(weekdays))
                .param("start", start)
                .param("duration", duration)
                .param("startsOn", startsOn)
                .param("endsOn", endsOn)
                .query(Long.class)
                .single();
    }

    public void insertSingle(
            long playerId,
            LocalDate day,
            @Nullable String title,
            AgendaKind kind,
            @Nullable LocalTime start,
            @Nullable Integer duration,
            @Nullable String idempotencyKey) {
        jdbc.sql("INSERT INTO agenda_events (player_id, day, title, kind, start_time, duration_minutes, "
                        + "idempotency_key) VALUES (:player, :day, :title, :kind, :start, :duration, :key)")
                .param("key", idempotencyKey)
                .param("player", playerId)
                .param("day", day)
                .param("title", title)
                .param("kind", kind.column())
                .param("start", start)
                .param("duration", duration)
                .update();
    }

    /**
     * Stores the sleep of one night as a single sono event, or, when {@code cancelled}, the absence of it: a cancelled
     * single means the night has no sleep.
     */
    public void insertSleepNight(
            long playerId, LocalDate night, @Nullable LocalTime start, @Nullable Integer duration, boolean cancelled) {
        jdbc.sql("INSERT INTO agenda_events (player_id, day, title, kind, start_time, duration_minutes, cancelled) "
                        + "VALUES (:player, :day, :title, 'sono', :start, :duration, :cancelled)")
                .param("player", playerId)
                .param("day", night)
                .param("title", AgendaKind.SONO.label())
                .param("start", start)
                .param("duration", duration)
                .param("cancelled", cancelled)
                .update();
    }

    /** Drops the single sono event of the night, cancelled or not. */
    public void deleteSleepNight(long playerId, LocalDate night) {
        jdbc.sql("DELETE FROM agenda_events WHERE player_id = :player AND day = :day AND series_id IS NULL "
                        + "AND kind = 'sono'")
                .param("player", playerId)
                .param("day", night)
                .update();
    }

    /** Gives the series a new time and length; a null keeps the stored one. */
    public void updateSeries(long playerId, long seriesId, @Nullable LocalTime start, @Nullable Integer duration) {
        jdbc.sql("UPDATE agenda_series SET start_time = COALESCE(:start, start_time), "
                        + "duration_minutes = COALESCE(:duration, duration_minutes), version = version + 1 "
                        + "WHERE id = :id AND player_id = :player")
                .param("start", start)
                .param("duration", duration)
                .param("id", seriesId)
                .param("player", playerId)
                .update();
    }

    public void endSeries(long playerId, long seriesId, LocalDate endsOn) {
        jdbc.sql("UPDATE agenda_series SET ends_on = :endsOn, version = version + 1 "
                        + "WHERE id = :id AND player_id = :player")
                .param("endsOn", endsOn)
                .param("id", seriesId)
                .param("player", playerId)
                .update();
    }

    /** Deletes the series; the overrides of its occurrences go with it. */
    public void deleteSeries(long playerId, long seriesId) {
        jdbc.sql("DELETE FROM agenda_series WHERE id = :id AND player_id = :player")
                .param("id", seriesId)
                .param("player", playerId)
                .update();
    }

    /** Hands the overrides of the occurrences from {@code from} on to another series (the one that continues it). */
    public void handOverOverrides(long playerId, long fromSeries, long toSeries, LocalDate from) {
        jdbc.sql("UPDATE agenda_events SET series_id = :to WHERE series_id = :from AND original_day >= :day "
                        + "AND player_id = :player")
                .param("to", toSeries)
                .param("from", fromSeries)
                .param("day", from)
                .param("player", playerId)
                .update();
    }

    /** Gives the event a new time and length; a null keeps the stored one. */
    public void updateEvent(long playerId, long eventId, @Nullable LocalTime start, @Nullable Integer duration) {
        jdbc.sql("UPDATE agenda_events SET start_time = COALESCE(:start, start_time), "
                        + "duration_minutes = COALESCE(:duration, duration_minutes), version = version + 1 "
                        + "WHERE id = :id AND player_id = :player")
                .param("start", start)
                .param("duration", duration)
                .param("id", eventId)
                .param("player", playerId)
                .update();
    }

    /** Hides the override's occurrence. */
    public void cancelEvent(long playerId, long eventId) {
        jdbc.sql("UPDATE agenda_events SET cancelled = true, version = version + 1 "
                        + "WHERE id = :id AND player_id = :player")
                .param("id", eventId)
                .param("player", playerId)
                .update();
    }

    public void deleteEvent(long playerId, long eventId) {
        jdbc.sql("DELETE FROM agenda_events WHERE id = :id AND player_id = :player")
                .param("id", eventId)
                .param("player", playerId)
                .update();
    }

    public void upsertHabitTime(long playerId, Habit habit, LocalTime start, @Nullable Integer duration) {
        jdbc.sql("INSERT INTO agenda_habit_times (player_id, habit, start_time, duration_minutes) "
                        + "VALUES (:player, :habit, :start, :duration) ON CONFLICT (player_id, habit) "
                        + "DO UPDATE SET start_time = :start, duration_minutes = :duration")
                .param("player", playerId)
                .param("habit", habit.name().toLowerCase(Locale.ROOT))
                .param("start", start)
                .param("duration", duration)
                .update();
    }

    private static @Nullable Integer integer(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, Integer.class);
    }

    private static int maskOf(Set<DayOfWeek> weekdays) {
        int mask = 0;
        for (DayOfWeek day : weekdays) {
            mask |= 1 << (day.getValue() % 7);
        }
        return mask;
    }

    private static Set<DayOfWeek> weekdaysOf(int mask) {
        Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            if ((mask & (1 << (day.getValue() % 7))) != 0) {
                days.add(day);
            }
        }
        return days;
    }
}
