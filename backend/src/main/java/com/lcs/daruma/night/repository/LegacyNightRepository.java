package com.lcs.daruma.night.repository;

import com.lcs.daruma.character.model.LegacyNightInput;
import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.NightResult;
import com.lcs.daruma.night.model.NightSource;
import com.lcs.daruma.night.model.StoredNightFact;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The v0 night facts of schema {@code daruma}: read only, v1 writes none. A correction was a newer row. */
@Repository
@DependsOn("darumaMigrations")
public class LegacyNightRepository {

    private static final String COLUMNS =
            "id, night, result, recorded_at, time_zone, schema_version, rules_version, " + "source, idempotency_key";

    private final JdbcClient jdbc;

    public LegacyNightRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** The result each night ended with (its newest fact; a removed one is no night), oldest night first. */
    public List<LegacyNightInput> legacyNights(long playerId) {
        Map<LocalDate, NightFact> newest = new TreeMap<>();
        all(playerId).forEach(stored -> newest.put(stored.fact().night(), stored.fact()));
        return newest.values().stream()
                .filter(fact -> fact.result() != NightResult.REMOVIDA)
                .map(fact ->
                        new LegacyNightInput(fact.night(), fact.result().name().toLowerCase(Locale.ROOT)))
                .toList();
    }

    /** Every fact of the player with its audit columns, oldest night first. */
    public List<StoredNightFact> all(long playerId) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM night_facts WHERE player_id = :player "
                        + "ORDER BY night, recorded_at, id")
                .param("player", playerId)
                .query(LegacyNightRepository::stored)
                .list();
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
