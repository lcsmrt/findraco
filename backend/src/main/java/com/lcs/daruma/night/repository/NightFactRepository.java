package com.lcs.daruma.night.repository;

import com.lcs.daruma.night.model.NightFact;
import com.lcs.daruma.night.model.NightResult;
import java.time.LocalDate;
import java.time.OffsetDateTime;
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

    private final JdbcClient jdbc;

    public NightFactRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Every fact of the player, oldest night first: what the score is computed from. */
    public List<NightFact> facts(long playerId) {
        return jdbc.sql("SELECT id, night, result, recorded_at FROM night_facts WHERE player_id = :player "
                        + "ORDER BY night, recorded_at, id")
                .param("player", playerId)
                .query((rs, row) -> new NightFact(
                        rs.getLong("id"),
                        rs.getObject("night", LocalDate.class),
                        NightResult.valueOf(rs.getString("result").toUpperCase(Locale.ROOT)),
                        rs.getObject("recorded_at", OffsetDateTime.class).toInstant()))
                .list();
    }
}
