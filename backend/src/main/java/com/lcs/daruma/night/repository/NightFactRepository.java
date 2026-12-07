package com.lcs.daruma.night.repository;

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
