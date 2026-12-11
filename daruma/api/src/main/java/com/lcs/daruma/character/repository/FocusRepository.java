package com.lcs.daruma.character.repository;

import com.lcs.daruma.character.model.FocusInput;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.night.model.NightClock;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The focus choices and releases: one fact each, never changed; the foci are replayed from them. */
@Repository
@DependsOn("darumaMigrations")
public class FocusRepository {

    private final JdbcClient jdbc;

    public FocusRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(FactStamp stamp, Habit habit, boolean add) {
        jdbc.sql("INSERT INTO focus_facts (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, idempotency_key, habit, action) VALUES (:playerId, :entryKey, "
                        + ":recordedAt, :zone, :schemaVersion, :rulesVersion, :source, :idempotencyKey, :habit, "
                        + ":action)")
                .params(stamp.parameters())
                .param("habit", habit.name().toLowerCase(Locale.ROOT))
                .param("action", add ? "add" : "remove")
                .update();
    }

    /** Every choice and release in the order they happened. */
    public List<FocusInput> events(long playerId) {
        return jdbc.sql("SELECT habit, action, recorded_at, time_zone FROM focus_facts WHERE player_id = :player "
                        + "ORDER BY recorded_at, id")
                .param("player", playerId)
                .query((rs, row) -> {
                    var recordedAt =
                            rs.getObject("recorded_at", OffsetDateTime.class).toInstant();
                    ZoneId zone = ZoneId.of(rs.getString("time_zone"));
                    return new FocusInput(
                            Habit.valueOf(rs.getString("habit").toUpperCase(Locale.ROOT)),
                            "add".equals(rs.getString("action")),
                            recordedAt,
                            new NightClock(recordedAt, zone).gameToday());
                })
                .list();
    }
}
