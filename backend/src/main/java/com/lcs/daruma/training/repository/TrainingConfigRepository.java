package com.lcs.daruma.training.repository;

import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.response.GymEquipmentResponse;
import com.lcs.daruma.training.response.GymResponse;
import com.lcs.daruma.training.response.RoutineItemResponse;
import com.lcs.daruma.training.response.RoutineResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The gyms, routines and the week plan: configuration rows, replaced when configured again. */
@Repository
@DependsOn("darumaMigrations")
public class TrainingConfigRepository {

    /** A set of an exercise: how many sets of how many reps, or the weight of its bar. */
    public record Line(Exercise exercise, double baseKg, int sets, int reps) {}

    private final JdbcClient jdbc;

    public TrainingConfigRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** The gym of that name (ignoring case): its id, kept with the spelling now given. */
    public long gymNamed(long playerId, String name, Instant now) {
        Optional<Long> existing = jdbc.sql(
                        "SELECT id FROM gyms WHERE player_id = :player AND lower(name) = lower(:name)")
                .param("player", playerId)
                .param("name", name)
                .query(Long.class)
                .optional();
        if (existing.isPresent()) {
            jdbc.sql("UPDATE gyms SET name = :name WHERE id = :id")
                    .param("name", name)
                    .param("id", existing.get())
                    .update();
            return existing.get();
        }
        return jdbc.sql("INSERT INTO gyms (player_id, name, created_at) VALUES (:player, :name, :now) RETURNING id")
                .param("player", playerId)
                .param("name", name)
                .param("now", now.atOffset(ZoneOffset.UTC))
                .query(Long.class)
                .single();
    }

    /** Replaces the equipment of the gym: what is not named is gone. */
    public void replaceEquipment(long gymId, List<Line> equipment) {
        jdbc.sql("DELETE FROM gym_equipment WHERE gym_id = :gym")
                .param("gym", gymId)
                .update();
        for (Line line : equipment) {
            jdbc.sql("INSERT INTO gym_equipment (gym_id, exercise, base_kg) VALUES (:gym, :exercise, :kg)")
                    .param("gym", gymId)
                    .param("exercise", line.exercise().name())
                    .param("kg", line.baseKg())
                    .update();
        }
    }

    /** The routine with that code, created or renamed; its id. */
    public long routineWith(long playerId, String code, String name) {
        return jdbc.sql("INSERT INTO routines (player_id, code, name) VALUES (:player, :code, :name) "
                        + "ON CONFLICT (player_id, code) DO UPDATE SET name = :name RETURNING id")
                .param("player", playerId)
                .param("code", code)
                .param("name", name)
                .query(Long.class)
                .single();
    }

    /** Replaces the exercises of the routine, in the order given. */
    public void replaceItems(long routineId, List<Line> items) {
        jdbc.sql("DELETE FROM routine_items WHERE routine_id = :routine")
                .param("routine", routineId)
                .update();
        for (int position = 0; position < items.size(); position++) {
            Line item = items.get(position);
            jdbc.sql("INSERT INTO routine_items (routine_id, position, exercise, target_sets, target_reps) "
                            + "VALUES (:routine, :position, :exercise, :sets, :reps)")
                    .param("routine", routineId)
                    .param("position", position)
                    .param("exercise", item.exercise().name())
                    .param("sets", item.sets())
                    .param("reps", item.reps())
                    .update();
        }
    }

    public void planDay(long playerId, LocalDate day, String routineCode) {
        jdbc.sql("INSERT INTO day_plans (player_id, day, routine_code) VALUES (:player, :day, :code) "
                        + "ON CONFLICT (player_id, day) DO UPDATE SET routine_code = :code")
                .param("player", playerId)
                .param("day", day)
                .param("code", routineCode)
                .update();
    }

    public void clearDay(long playerId, LocalDate day) {
        jdbc.sql("DELETE FROM day_plans WHERE player_id = :player AND day = :day")
                .param("player", playerId)
                .param("day", day)
                .update();
    }

    /** The routine planned for each day, oldest first. */
    public Map<LocalDate, String> plans(long playerId) {
        Map<LocalDate, String> plans = new TreeMap<>();
        jdbc.sql("SELECT day, routine_code FROM day_plans WHERE player_id = :player")
                .param("player", playerId)
                .query((rs, row) -> plans.put(rs.getObject("day", LocalDate.class), rs.getString("routine_code")))
                .list();
        return plans;
    }

    /** The gyms with their base weights, by name. */
    public List<GymResponse> gyms(long playerId) {
        Map<String, List<GymEquipmentResponse>> byGym = new LinkedHashMap<>();
        jdbc.sql("SELECT g.name, e.exercise, e.base_kg FROM gyms g LEFT JOIN gym_equipment e ON e.gym_id = g.id "
                        + "WHERE g.player_id = :player ORDER BY lower(g.name), e.exercise")
                .param("player", playerId)
                .query((rs, row) -> {
                    List<GymEquipmentResponse> equipment =
                            byGym.computeIfAbsent(rs.getString("name"), name -> new ArrayList<>());
                    String exercise = rs.getString("exercise");
                    if (exercise != null) {
                        equipment.add(new GymEquipmentResponse(
                                Exercise.valueOf(exercise).displayName(),
                                rs.getBigDecimal("base_kg").doubleValue()));
                    }
                    return exercise;
                })
                .list();
        return byGym.entrySet().stream()
                .map(gym -> new GymResponse(gym.getKey(), gym.getValue()))
                .toList();
    }

    /** The routines with their exercises in order, by code. */
    public List<RoutineResponse> routines(long playerId) {
        Map<String, List<RoutineItemResponse>> items = new LinkedHashMap<>();
        Map<String, String> names = new LinkedHashMap<>();
        jdbc.sql("SELECT r.code, r.name, i.exercise, i.target_sets, i.target_reps FROM routines r "
                        + "LEFT JOIN routine_items i ON i.routine_id = r.id WHERE r.player_id = :player "
                        + "ORDER BY r.code, i.position")
                .param("player", playerId)
                .query((rs, row) -> {
                    String code = rs.getString("code");
                    names.put(code, rs.getString("name"));
                    List<RoutineItemResponse> routine = items.computeIfAbsent(code, c -> new ArrayList<>());
                    String exercise = rs.getString("exercise");
                    if (exercise != null) {
                        routine.add(new RoutineItemResponse(
                                Exercise.valueOf(exercise).displayName(),
                                rs.getInt("target_sets"),
                                rs.getInt("target_reps")));
                    }
                    return code;
                })
                .list();
        return names.entrySet().stream()
                .map(routine -> new RoutineResponse(routine.getKey(), routine.getValue(), items.get(routine.getKey())))
                .toList();
    }
}
