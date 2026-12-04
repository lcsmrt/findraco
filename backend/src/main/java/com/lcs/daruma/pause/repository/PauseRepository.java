package com.lcs.daruma.pause.repository;

import com.lcs.daruma.pause.model.PauseRange;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The pauses of schema {@code daruma}. */
@Repository
@DependsOn("darumaMigrations")
public class PauseRepository {

    private final JdbcClient jdbc;

    public PauseRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<PauseRange> ranges(long playerId) {
        return jdbc.sql("SELECT first_night, last_night FROM pauses WHERE player_id = :player ORDER BY first_night")
                .param("player", playerId)
                .query((rs, row) -> new PauseRange(
                        rs.getObject("first_night", LocalDate.class), rs.getObject("last_night", LocalDate.class)))
                .list();
    }
}
