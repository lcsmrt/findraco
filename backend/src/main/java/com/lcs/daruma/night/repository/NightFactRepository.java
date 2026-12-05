package com.lcs.daruma.night.repository;

import com.lcs.daruma.night.model.NewNightFact;
import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.StoredNightFact;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The facts of schema {@code daruma}: insert and select only, a correction is a newer row. */
@Repository
@DependsOn("darumaMigrations")
public class NightFactRepository {

    private static final String COLUMNS =
            "id, night, result, recorded_at, time_zone, schema_version, rules_version, " + "source, idempotency_key";

    private final JdbcClient jdbc;

    public NightFactRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Every fact of the player, oldest night first: what the score is computed from. */
    public List<NightFact> facts(long playerId) {
        return all(playerId).stream().map(StoredNightFact::fact).toList();
    }

    /** Every fact of the player with its audit columns, oldest night first. */
    public List<StoredNightFact> all(long playerId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM night_facts WHERE player_id = :player "
                        + "ORDER BY night, recorded_at, id")
                .param("player", playerId)
                .query(NightFactRepository::stored)
                .list();
    }

    /** The newest fact of a night (ties by id), a withdrawn folga included. */
    public Optional<StoredNightFact> effective(long playerId, LocalDate night) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM night_facts WHERE player_id = :player AND night = :night "
                        + "ORDER BY recorded_at DESC, id DESC LIMIT 1")
                .param("player", playerId)
                .param("night", night)
                .query(NightFactRepository::stored)
                .optional();
    }

    /** The newest fact of each night of the week that starts on {@code monday}. */
    public List<StoredNightFact> effectiveInWeek(long playerId, LocalDate monday) {
        return jdbc.sql("SELECT DISTINCT ON (night) " + COLUMNS + " FROM night_facts WHERE player_id = :player "
                        + "AND night BETWEEN :monday AND :sunday ORDER BY night, recorded_at DESC, id DESC")
                .param("player", playerId)
                .param("monday", monday)
                .param("sunday", monday.plusDays(6))
                .query(NightFactRepository::stored)
                .list();
    }

    public Optional<StoredNightFact> findByKey(long playerId, String key) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM night_facts WHERE player_id = :player "
                        + "AND idempotency_key = :key")
                .param("player", playerId)
                .param("key", key)
                .query(NightFactRepository::stored)
                .optional();
    }

    /** Stores a fact and returns its id. */
    public long insert(NewNightFact fact) {
        return jdbc.sql("INSERT INTO night_facts (player_id, habit, night, result, recorded_at, time_zone, "
                        + "schema_version, rules_version, source, idempotency_key) "
                        + "VALUES (:player, 'sleep', :night, :result, :recordedAt, :zone, :schemaVersion, "
                        + ":rulesVersion, :source, :key) RETURNING id")
                .param("player", fact.playerId())
                .param("night", fact.night())
                .param("result", fact.result().name().toLowerCase(Locale.ROOT))
                .param("recordedAt", fact.recordedAt().atOffset(ZoneOffset.UTC))
                .param("zone", fact.zone().getId())
                .param("schemaVersion", fact.schemaVersion())
                .param("rulesVersion", fact.rulesVersion())
                .param("source", fact.source().column())
                .param("key", fact.idempotencyKey())
                .query(Long.class)
                .single();
    }

    private static StoredNightFact stored(ResultSet rs, int row) throws SQLException {
        NightFact fact = new NightFact(
                rs.getLong("id"),
                rs.getObject("night", LocalDate.class),
                NightResult.valueOf(rs.getString("result").toUpperCase(Locale.ROOT)),
                rs.getObject("recorded_at", OffsetDateTime.class).toInstant());
        return new StoredNightFact(
                fact,
                ZoneId.of(rs.getString("time_zone")),
                rs.getInt("schema_version"),
                rs.getInt("rules_version"),
                NightSource.ofColumn(rs.getString("source")),
                rs.getString("idempotency_key"));
    }
}
