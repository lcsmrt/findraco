package com.lcs.daruma.training.repository;

import com.lcs.daruma.training.exception.TrainingExceptions;
import com.lcs.daruma.training.model.Equivalence;
import com.lcs.daruma.training.model.Exercise;
import com.lcs.daruma.training.model.Machine;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The machines of each gym and the equivalences between machines of one exercise. */
@Repository
@DependsOn("darumaMigrations")
public class MachineRepository {

    private static final String SELECT =
            "SELECT m.id, m.gym_id, g.name AS gym, m.exercise, m.name, m.base_kg FROM machines m "
                    + "JOIN gyms g ON g.id = m.gym_id ";

    private final JdbcClient jdbc;

    public MachineRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** The machines of the gym, by exercise and name. */
    public List<Machine> ofGym(long gymId) {
        return jdbc.sql(SELECT + "WHERE m.gym_id = :gym ORDER BY m.exercise, lower(m.name), m.id")
                .param("gym", gymId)
                .query(MachineRepository::machine)
                .list();
    }

    /** Every machine of the player, by gym name, exercise and machine name. */
    public List<Machine> ofPlayer(long playerId) {
        return jdbc.sql(SELECT + "WHERE g.player_id = :player ORDER BY lower(g.name), m.exercise, lower(m.name), m.id")
                .param("player", playerId)
                .query(MachineRepository::machine)
                .list();
    }

    /** The machine, only when it belongs to the player. */
    public Optional<Machine> find(long playerId, long machineId) {
        return jdbc.sql(SELECT + "WHERE m.id = :id AND g.player_id = :player")
                .param("id", machineId)
                .param("player", playerId)
                .query(MachineRepository::machine)
                .optional();
    }

    /** A new machine; a name the gym already uses for that exercise (ignoring case) is refused. */
    public Machine create(long gymId, Exercise exercise, String name, double baseKg, Instant now) {
        try {
            long id = jdbc.sql("INSERT INTO machines (gym_id, exercise, name, base_kg, created_at) "
                            + "VALUES (:gym, :exercise, :name, :base, :now) RETURNING id")
                    .param("gym", gymId)
                    .param("exercise", exercise.name())
                    .param("name", name)
                    .param("base", baseKg)
                    .param("now", now.atOffset(ZoneOffset.UTC))
                    .query(Long.class)
                    .single();
            return jdbc.sql(SELECT + "WHERE m.id = :id")
                    .param("id", id)
                    .query(MachineRepository::machine)
                    .single();
        } catch (DuplicateKeyException taken) {
            throw new TrainingExceptions.MachineNameTakenException(name, exercise.displayName());
        }
    }

    /** The machine of that name (ignoring case) created, or its base weight and spelling updated. */
    public Machine upsertByName(long gymId, Exercise exercise, String name, double baseKg, Instant now) {
        long id = jdbc.sql("INSERT INTO machines (gym_id, exercise, name, base_kg, created_at) "
                        + "VALUES (:gym, :exercise, :name, :base, :now) "
                        + "ON CONFLICT (gym_id, exercise, lower(name)) DO UPDATE "
                        + "SET base_kg = EXCLUDED.base_kg, name = EXCLUDED.name RETURNING id")
                .param("gym", gymId)
                .param("exercise", exercise.name())
                .param("name", name)
                .param("base", baseKg)
                .param("now", now.atOffset(ZoneOffset.UTC))
                .query(Long.class)
                .single();
        return jdbc.sql(SELECT + "WHERE m.id = :id")
                .param("id", id)
                .query(MachineRepository::machine)
                .single();
    }

    /**
     * Renames the machine and changes its base weight; the sets already recorded keep their own snapshot. A name the
     * gym already uses for that exercise (ignoring case) on another machine is refused.
     */
    public void update(Machine machine, String name, double baseKg) {
        try {
            jdbc.sql("UPDATE machines SET name = :name, base_kg = :base WHERE id = :id")
                    .param("id", machine.id())
                    .param("name", name)
                    .param("base", baseKg)
                    .update();
        } catch (DuplicateKeyException taken) {
            throw new TrainingExceptions.MachineNameTakenException(
                    name, machine.exercise().displayName());
        }
    }

    /** Every equivalence between machines of the player. */
    public List<Equivalence> equivalences(long playerId) {
        return jdbc.sql("SELECT e.machine_a_id, e.load_a_kg, e.reps_a, e.machine_b_id, e.load_b_kg, e.reps_b "
                        + "FROM machine_equivalences e JOIN machines m ON m.id = e.machine_a_id "
                        + "JOIN gyms g ON g.id = m.gym_id WHERE g.player_id = :player ORDER BY e.id")
                .param("player", playerId)
                .query((rs, row) -> new Equivalence(
                        rs.getLong("machine_a_id"),
                        rs.getDouble("load_a_kg"),
                        rs.getInt("reps_a"),
                        rs.getLong("machine_b_id"),
                        rs.getDouble("load_b_kg"),
                        rs.getInt("reps_b")))
                .list();
    }

    /** Saves the equivalence of the pair, replacing the one it had; {@code machineAId} must be the lower id. */
    public void upsertEquivalence(Equivalence equivalence, Instant now) {
        jdbc.sql("INSERT INTO machine_equivalences (machine_a_id, load_a_kg, reps_a, machine_b_id, load_b_kg, "
                        + "reps_b, recorded_at) VALUES (:a, :loadA, :repsA, :b, :loadB, :repsB, :now) "
                        + "ON CONFLICT (machine_a_id, machine_b_id) DO UPDATE SET load_a_kg = EXCLUDED.load_a_kg, "
                        + "reps_a = EXCLUDED.reps_a, load_b_kg = EXCLUDED.load_b_kg, reps_b = EXCLUDED.reps_b, "
                        + "recorded_at = EXCLUDED.recorded_at")
                .param("a", equivalence.machineAId())
                .param("loadA", equivalence.loadAKg())
                .param("repsA", equivalence.repsA())
                .param("b", equivalence.machineBId())
                .param("loadB", equivalence.loadBKg())
                .param("repsB", equivalence.repsB())
                .param("now", now.atOffset(ZoneOffset.UTC))
                .update();
    }

    private static Machine machine(ResultSet rs, int row) throws SQLException {
        return new Machine(
                rs.getLong("id"),
                rs.getLong("gym_id"),
                rs.getString("gym"),
                Exercise.valueOf(rs.getString("exercise")),
                rs.getString("name"),
                rs.getBigDecimal("base_kg").doubleValue());
    }
}
