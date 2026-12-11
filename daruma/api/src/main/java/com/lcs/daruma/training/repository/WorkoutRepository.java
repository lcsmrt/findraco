package com.lcs.daruma.training.repository;

import com.lcs.daruma.character.model.SetInput;
import com.lcs.daruma.character.model.WorkoutInput;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.StoredWorkout;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The workout sessions and their set entries: insert only; a correction is a new version of the same session key. */
@Repository
@DependsOn("darumaMigrations")
public class WorkoutRepository {

    /** A gym of the player: its id and the name it is registered under. */
    public record Gym(long id, String name) {}

    private static final String SELECT = "SELECT e.id, e.entry_key, e.day, g.name AS gym, e.routine_code, e.minutes, "
            + "e.effort, e.schema_version, w.exercise, w.base_kg, w.added_kg, w.sets, w.reps, w.machine_id, "
            + "m.name AS machine, w.unilateral, e.time_zone, e.first_recorded FROM ";

    /** Each session once, with the first recording of its key (computed per session, not per joined set). */
    private static final String WITH_FIRST_RECORDED = ", e AS (SELECT v.*, (SELECT min(x.recorded_at) FROM "
            + "workout_sessions x WHERE x.player_id = v.player_id AND x.entry_key = v.entry_key) AS first_recorded "
            + "FROM v) ";

    private static final String JOINS = " JOIN gyms g ON g.id = e.gym_id LEFT JOIN workout_sets w "
            + "ON w.session_id = e.id LEFT JOIN machines m ON m.id = w.machine_id ORDER BY e.day, e.id, w.position";

    /** The first stored shape of a session: it had no unilateral mark, so its sets read bilateral. */
    private static final int BILATERAL_ONLY_SCHEMA = 1;

    private final JdbcClient jdbc;

    public WorkoutRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Gym> gym(long playerId, String name) {
        return jdbc.sql("SELECT id, name FROM gyms WHERE player_id = :player AND lower(name) = lower(:name)")
                .param("player", playerId)
                .param("name", name)
                .query((rs, row) -> new Gym(rs.getLong("id"), rs.getString("name")))
                .optional();
    }

    /** The machine the player last used for the exercise in the gym, by effective sessions; empty when none. */
    public Optional<Long> lastUsedMachine(long playerId, long gymId, Exercise exercise) {
        return jdbc.sql("WITH e AS (SELECT DISTINCT ON (s.entry_key) s.* FROM workout_sessions s "
                        + "WHERE s.player_id = :player AND NOT EXISTS (SELECT 1 FROM record_removals r "
                        + "WHERE r.player_id = s.player_id AND r.kind = 'workout' AND r.entry_key = s.entry_key "
                        + "AND r.recorded_at > s.recorded_at) "
                        + "ORDER BY s.entry_key, s.recorded_at DESC, s.id DESC) "
                        + "SELECT w.machine_id FROM e JOIN workout_sets w ON w.session_id = e.id "
                        + "WHERE e.gym_id = :gym AND w.exercise = :exercise AND w.machine_id IS NOT NULL "
                        + "ORDER BY e.day DESC, e.id DESC, w.position DESC LIMIT 1")
                .param("player", playerId)
                .param("gym", gymId)
                .param("exercise", exercise.name())
                .query(Long.class)
                .optional();
    }

    public long insertSession(
            FactStamp stamp, LocalDate day, long gymId, @Nullable String routineCode, int minutes, int effort) {
        return jdbc.sql("INSERT INTO workout_sessions (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, idempotency_key, day, gym_id, routine_code, minutes, effort) "
                        + "VALUES (:playerId, :entryKey, :recordedAt, :zone, :schemaVersion, :rulesVersion, :source, "
                        + ":idempotencyKey, :day, :gym, :routine, :minutes, :effort) RETURNING id")
                .params(stamp.parameters())
                .param("day", day)
                .param("gym", gymId)
                .param("routine", routineCode)
                .param("minutes", minutes)
                .param("effort", effort)
                .query(Long.class)
                .single();
    }

    public void insertSet(long sessionId, int position, SetInput set) {
        jdbc.sql("INSERT INTO workout_sets (session_id, position, exercise, machine_id, base_kg, added_kg, sets, "
                        + "reps, unilateral) VALUES (:session, :position, :exercise, :machine, :base, :added, "
                        + ":sets, :reps, :unilateral)")
                .param("session", sessionId)
                .param("position", position)
                .param("exercise", set.exercise().name())
                .param("machine", set.machineId())
                .param("base", set.baseKg())
                .param("added", set.addedKg())
                .param("sets", set.sets())
                .param("reps", set.reps())
                .param("unilateral", set.unilateral())
                .update();
    }

    /** The effective session of each key (the newest version not removed since), oldest day first. */
    public List<StoredWorkout> effective(long playerId) {
        return sessions(jdbc.sql("WITH e AS (SELECT DISTINCT ON (s.entry_key) s.*, "
                        + "min(s.recorded_at) OVER (PARTITION BY s.entry_key) AS first_recorded FROM workout_sessions s "
                        + "WHERE s.player_id = :player AND NOT EXISTS (SELECT 1 FROM record_removals r "
                        + "WHERE r.player_id = s.player_id AND r.kind = 'workout' AND r.entry_key = s.entry_key "
                        + "AND r.recorded_at > s.recorded_at) "
                        + "ORDER BY s.entry_key, s.recorded_at DESC, s.id DESC) " + SELECT + "e" + JOINS)
                .param("player", playerId)
                .query(WorkoutRepository::row)
                .list());
    }

    /** The session stored under an idempotency key, as that version recorded it. */
    public Optional<StoredWorkout> findByKey(long playerId, String key) {
        return sessions(jdbc.sql("WITH v AS (SELECT * FROM workout_sessions "
                                + "WHERE player_id = :player AND idempotency_key = :key)" + WITH_FIRST_RECORDED
                                + SELECT + "e" + JOINS)
                        .param("player", playerId)
                        .param("key", key)
                        .query(WorkoutRepository::row)
                        .list())
                .stream()
                .findFirst();
    }

    /** One row of the join: a session with one of its set entries, or alone when it has none. */
    private record Row(
            long id,
            String key,
            LocalDate day,
            String gym,
            @Nullable String routine,
            int minutes,
            int effort,
            LocalDateTime firstRecorded,
            @Nullable SetInput set) {}

    private static Row row(ResultSet rs, int row) throws SQLException {
        String exercise = rs.getString("exercise");
        SetInput set = exercise == null
                ? null
                : new SetInput(
                        Exercise.valueOf(exercise),
                        rs.getDouble("base_kg"),
                        rs.getDouble("added_kg"),
                        rs.getInt("sets"),
                        rs.getInt("reps"),
                        rs.getLong("machine_id"),
                        rs.getString("machine") == null
                                ? Exercise.valueOf(exercise).displayName()
                                : rs.getString("machine"),
                        rs.getInt("schema_version") > BILATERAL_ONLY_SCHEMA && rs.getBoolean("unilateral"));
        return new Row(
                rs.getLong("id"),
                rs.getString("entry_key"),
                rs.getObject("day", LocalDate.class),
                rs.getString("gym"),
                rs.getString("routine_code"),
                rs.getInt("minutes"),
                rs.getInt("effort"),
                rs.getObject("first_recorded", OffsetDateTime.class)
                        .atZoneSameInstant(ZoneId.of(rs.getString("time_zone")))
                        .toLocalDateTime(),
                set);
    }

    /** Groups the rows by session, keeping their order. */
    private static List<StoredWorkout> sessions(List<Row> rows) {
        Map<Long, List<Row>> byId = new LinkedHashMap<>();
        rows.forEach(
                row -> byId.computeIfAbsent(row.id(), id -> new ArrayList<>()).add(row));
        return byId.values().stream()
                .map(group -> {
                    Row first = group.getFirst();
                    List<SetInput> sets = group.stream()
                            .map(Row::set)
                            .filter(java.util.Objects::nonNull)
                            .toList();
                    return new StoredWorkout(
                            new WorkoutInput(
                                    first.key(),
                                    first.day(),
                                    first.gym(),
                                    first.minutes(),
                                    first.effort(),
                                    sets,
                                    first.firstRecorded()),
                            first.routine());
                })
                .toList();
    }
}
