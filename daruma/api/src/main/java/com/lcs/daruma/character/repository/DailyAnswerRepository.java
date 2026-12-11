package com.lcs.daruma.character.repository;

import com.lcs.daruma.character.model.DailyAnswerInput;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.character.response.DailyAnswerResponse;
import com.lcs.daruma.night.model.FactStamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The negative answers to the daily questions: one fact per answer, never changed. */
@Repository
@DependsOn("darumaMigrations")
public class DailyAnswerRepository {

    private final JdbcClient jdbc;

    public DailyAnswerRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(FactStamp stamp, Habit habit, LocalDate day) {
        jdbc.sql("INSERT INTO daily_answers (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, idempotency_key, habit, day) VALUES (:playerId, :entryKey, "
                        + ":recordedAt, :zone, :schemaVersion, :rulesVersion, :source, :idempotencyKey, :habit, :day)")
                .params(stamp.parameters())
                .param("habit", habit.name().toLowerCase(Locale.ROOT))
                .param("day", day)
                .update();
    }

    /** The answer stored under an idempotency key, as the response it first returned. */
    public Optional<DailyAnswerResponse> findByKey(long playerId, String key) {
        return jdbc.sql("SELECT habit, day FROM daily_answers WHERE player_id = :player AND idempotency_key = :key")
                .param("player", playerId)
                .param("key", key)
                .query((rs, row) ->
                        new DailyAnswerResponse(rs.getString("habit"), rs.getObject("day", LocalDate.class)))
                .optional();
    }

    /** The effective answers from {@code since} on: a habit and day answered twice counts once. */
    public List<DailyAnswerInput> effective(long playerId, LocalDate since) {
        return jdbc.sql("SELECT DISTINCT habit, day FROM daily_answers WHERE player_id = :player AND day >= :since "
                        + "ORDER BY day, habit")
                .param("player", playerId)
                .param("since", since)
                .query((rs, row) -> new DailyAnswerInput(
                        Habit.valueOf(rs.getString("habit").toUpperCase(Locale.ROOT)),
                        rs.getObject("day", LocalDate.class)))
                .list();
    }
}
