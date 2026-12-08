package com.lcs.daruma.character.repository;

import com.lcs.daruma.character.model.FolgaInput;
import com.lcs.daruma.character.model.Habit;
import com.lcs.daruma.night.model.FactStamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The folgas spent: one fact per use, never changed. */
@Repository
@DependsOn("darumaMigrations")
public class FolgaUseRepository {

    private final JdbcClient jdbc;

    public FolgaUseRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(FactStamp stamp, Habit habit, LocalDate day) {
        jdbc.sql("INSERT INTO folga_uses (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, idempotency_key, habit, day) VALUES (:playerId, :entryKey, "
                        + ":recordedAt, :zone, :schemaVersion, :rulesVersion, :source, :idempotencyKey, :habit, :day)")
                .params(stamp.parameters())
                .param("habit", habit.name().toLowerCase(Locale.ROOT))
                .param("day", day)
                .update();
    }

    /** The days a folga was spent on, per habit; a day spent twice counts once. */
    public List<FolgaInput> uses(long playerId) {
        return jdbc.sql("SELECT DISTINCT habit, day FROM folga_uses WHERE player_id = :player ORDER BY day, habit")
                .param("player", playerId)
                .query((rs, row) -> new FolgaInput(
                        Habit.valueOf(rs.getString("habit").toUpperCase(Locale.ROOT)),
                        rs.getObject("day", LocalDate.class)))
                .list();
    }
}
