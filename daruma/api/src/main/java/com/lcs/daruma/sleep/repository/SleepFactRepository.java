package com.lcs.daruma.sleep.repository;

import com.lcs.daruma.character.model.SleepNight;
import com.lcs.daruma.night.model.FactStamp;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The nights of the player: insert only; a correction is a newer row of the same night. */
@Repository
@DependsOn("darumaMigrations")
public class SleepFactRepository {

    private static final String FIELDS = "f.night, f.slept_at, f.woke_at, f.wake_feeling, f.time_zone, ";

    /** The first recording of the key, read in the same pass that picks the effective version. */
    private static final String COLUMNS =
            FIELDS + "min(f.recorded_at) OVER (PARTITION BY f.entry_key) AS first_recorded";

    /** A single stored version, with the first recording of its key. */
    private static final String KEY_COLUMNS = FIELDS + "(SELECT min(x.recorded_at) FROM sleep_facts x "
            + "WHERE x.player_id = f.player_id AND x.entry_key = f.entry_key) AS first_recorded";

    private final JdbcClient jdbc;

    public SleepFactRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(
            FactStamp stamp, LocalDate night, Instant sleptAt, Instant wokeAt, @Nullable Integer wakeFeeling) {
        jdbc.sql("INSERT INTO sleep_facts (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, idempotency_key, night, slept_at, woke_at, wake_feeling) VALUES "
                        + "(:playerId, :entryKey, :recordedAt, :zone, :schemaVersion, :rulesVersion, :source, "
                        + ":idempotencyKey, :night, :sleptAt, :wokeAt, :wakeFeeling)")
                .params(stamp.parameters())
                .param("night", night)
                .param("sleptAt", sleptAt.atOffset(ZoneOffset.UTC))
                .param("wokeAt", wokeAt.atOffset(ZoneOffset.UTC))
                .param("wakeFeeling", wakeFeeling)
                .update();
    }

    /** The effective night of each date (the newest fact not removed since), oldest first. */
    public List<SleepNight> effective(long playerId) {
        return jdbc
                .sql("SELECT DISTINCT ON (f.entry_key) " + COLUMNS + " FROM sleep_facts f "
                        + "WHERE f.player_id = :player AND NOT EXISTS (SELECT 1 FROM record_removals r "
                        + "WHERE r.player_id = f.player_id AND r.kind = 'night' AND r.entry_key = f.entry_key "
                        + "AND r.recorded_at > f.recorded_at) "
                        + "ORDER BY f.entry_key, f.recorded_at DESC, f.id DESC")
                .param("player", playerId)
                .query(SleepFactRepository::night)
                .list()
                .stream()
                .sorted(java.util.Comparator.comparing(SleepNight::night))
                .toList();
    }

    /** The night stored under an idempotency key, as that fact recorded it. */
    public Optional<SleepNight> findByKey(long playerId, String key) {
        return jdbc.sql("SELECT " + KEY_COLUMNS + " FROM sleep_facts f WHERE f.player_id = :player "
                        + "AND f.idempotency_key = :key")
                .param("player", playerId)
                .param("key", key)
                .query(SleepFactRepository::night)
                .optional();
    }

    private static SleepNight night(ResultSet rs, int row) throws SQLException {
        ZoneId zone = ZoneId.of(rs.getString("time_zone"));
        return new SleepNight(
                rs.getObject("night", LocalDate.class),
                rs.getObject("slept_at", OffsetDateTime.class).toInstant(),
                rs.getObject("woke_at", OffsetDateTime.class).toInstant(),
                rs.getObject("wake_feeling", Integer.class),
                zone,
                rs.getObject("first_recorded", OffsetDateTime.class)
                        .atZoneSameInstant(zone)
                        .toLocalDateTime());
    }
}
