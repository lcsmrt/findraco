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

    private final JdbcClient jdbc;

    public AgendaRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<SeriesInput> seriesOf(long playerId) {
        return jdbc.sql("SELECT id, title, kind, routine_code, weekdays, start_time, duration_minutes, starts_on, "
                        + "ends_on, version FROM agenda_series WHERE player_id = :player ORDER BY id")
                .param("player", playerId)
                .query((rs, row) -> new SeriesInput(
                        rs.getLong("id"),
                        rs.getString("title"),
                        AgendaKind.ofColumn(rs.getString("kind")),
                        rs.getString("routine_code"),
                        weekdaysOf(rs.getInt("weekdays")),
                        rs.getObject("start_time", LocalTime.class),
                        integer(rs, "duration_minutes"),
                        rs.getObject("starts_on", LocalDate.class),
                        rs.getObject("ends_on", LocalDate.class),
                        rs.getLong("version")))
                .list();
    }

    public List<EventInput> eventsOf(long playerId) {
        return jdbc.sql("SELECT id, series_id, original_day, day, title, kind, routine_code, start_time, "
                        + "duration_minutes, cancelled, version FROM agenda_events WHERE player_id = :player "
                        + "ORDER BY id")
                .param("player", playerId)
                .query((rs, row) -> new EventInput(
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
                        rs.getLong("version")))
                .list();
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

    /** Stores the override that moves {@code series}' occurrence of {@code originalDay} to {@code day}, keeping its time and length. */
    public void insertOverride(long playerId, SeriesInput series, LocalDate originalDay, LocalDate day) {
        jdbc.sql("INSERT INTO agenda_events (player_id, series_id, original_day, day, title, kind, routine_code, "
                        + "start_time, duration_minutes) VALUES (:player, :series, :original, :day, :title, :kind, "
                        + ":code, :start, :duration)")
                .param("player", playerId)
                .param("series", series.id())
                .param("original", originalDay)
                .param("day", day)
                .param("title", series.title())
                .param("kind", series.kind().column())
                .param("code", series.routineCode())
                .param("start", series.start())
                .param("duration", series.durationMinutes())
                .update();
    }

    private static @Nullable Integer integer(ResultSet rs, String column) throws SQLException {
        return rs.getObject(column, Integer.class);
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
