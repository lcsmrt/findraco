package com.lcs.daruma.checkin.repository;

import com.lcs.daruma.character.model.AnswerInput;
import com.lcs.daruma.character.model.CheckinInput;
import com.lcs.daruma.character.model.ConditionCode;
import com.lcs.daruma.checkin.model.StillAnswer;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.training.model.MuscleGroup;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The check-ins and the answers to "still?": insert only; the newest check-in of a day is the effective one. */
@Repository
@DependsOn("darumaMigrations")
public class CheckinRepository {

    private static final String COLUMNS = "f.day, f.sleep_quality, f.stress, f.fatigue, f.soreness";

    private final JdbcClient jdbc;

    public CheckinRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(FactStamp stamp, CheckinInput checkin) {
        jdbc.sql("INSERT INTO checkin_facts (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, idempotency_key, day, sleep_quality, stress, fatigue, soreness) "
                        + "VALUES (:playerId, :entryKey, :recordedAt, :zone, :schemaVersion, :rulesVersion, :source, "
                        + ":idempotencyKey, :day, :sleepQuality, :stress, :fatigue, :soreness)")
                .params(stamp.parameters())
                .param("day", checkin.day())
                .param("sleepQuality", checkin.sleepQuality())
                .param("stress", checkin.stress())
                .param("fatigue", checkin.fatigue())
                .param("soreness", checkin.soreness())
                .update();
    }

    public void insertAnswer(long playerId, LocalDate day, StillAnswer answer, Instant now, ZoneId zone) {
        jdbc.sql("INSERT INTO condition_answers (player_id, day, condition, muscle_group, still, recorded_at, "
                        + "time_zone) VALUES (:player, :day, :condition, :group, :still, :now, :zone)")
                .param("player", playerId)
                .param("day", day)
                .param("condition", answer.condition().name())
                .param(
                        "group",
                        answer.muscleGroup() != null ? answer.muscleGroup().name() : null)
                .param("still", answer.still())
                .param("now", now.atOffset(ZoneOffset.UTC))
                .param("zone", zone.getId())
                .update();
    }

    /** The effective check-in of each day, oldest first. */
    public List<CheckinInput> effective(long playerId) {
        return jdbc
                .sql("SELECT DISTINCT ON (f.entry_key) " + COLUMNS + " FROM checkin_facts f "
                        + "WHERE f.player_id = :player AND NOT EXISTS (SELECT 1 FROM record_removals r "
                        + "WHERE r.player_id = f.player_id AND r.kind = 'checkin' AND r.entry_key = f.entry_key "
                        + "AND r.recorded_at > f.recorded_at) "
                        + "ORDER BY f.entry_key, f.recorded_at DESC, f.id DESC")
                .param("player", playerId)
                .query(CheckinRepository::checkin)
                .list()
                .stream()
                .sorted(Comparator.comparing(CheckinInput::day))
                .toList();
    }

    public Optional<CheckinInput> findByKey(long playerId, String key) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM checkin_facts f WHERE f.player_id = :player "
                        + "AND f.idempotency_key = :key")
                .param("player", playerId)
                .param("key", key)
                .query(CheckinRepository::checkin)
                .optional();
    }

    /** Every answer, oldest first; the engine reads the newest of each day. */
    public List<AnswerInput> answers(long playerId) {
        return jdbc.sql("SELECT day, condition, muscle_group, still FROM condition_answers "
                        + "WHERE player_id = :player ORDER BY day, recorded_at, id")
                .param("player", playerId)
                .query(CheckinRepository::answer)
                .list();
    }

    private static CheckinInput checkin(ResultSet rs, int row) throws SQLException {
        return new CheckinInput(
                rs.getObject("day", LocalDate.class),
                rs.getInt("sleep_quality"),
                rs.getInt("stress"),
                rs.getInt("fatigue"),
                rs.getInt("soreness"));
    }

    private static AnswerInput answer(ResultSet rs, int row) throws SQLException {
        String group = rs.getString("muscle_group");
        return new AnswerInput(
                rs.getObject("day", LocalDate.class),
                ConditionCode.valueOf(rs.getString("condition")),
                group != null ? MuscleGroup.valueOf(group) : null,
                rs.getBoolean("still"));
    }
}
