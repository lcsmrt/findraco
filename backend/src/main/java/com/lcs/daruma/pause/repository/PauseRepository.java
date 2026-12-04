package com.lcs.daruma.pause.repository;

import com.lcs.daruma.pause.model.Pause;
import com.lcs.daruma.pause.model.PauseRange;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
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
        return list(playerId).stream().map(Pause::range).toList();
    }

    public List<Pause> list(long playerId) {
        return jdbc.sql("SELECT id, first_night, last_night FROM pauses WHERE player_id = :player "
                        + "ORDER BY first_night, id")
                .param("player", playerId)
                .query(PauseRepository::pause)
                .list();
    }

    public Optional<Pause> find(long playerId, long id) {
        return jdbc.sql("SELECT id, first_night, last_night FROM pauses WHERE player_id = :player AND id = :id")
                .param("player", playerId)
                .param("id", id)
                .query(PauseRepository::pause)
                .optional();
    }

    /** Whether any pause of the player shares a night with {@code first} to {@code last}. */
    public boolean overlaps(long playerId, LocalDate first, LocalDate last) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM pauses WHERE player_id = :player "
                        + "AND first_night <= :last AND last_night >= :first)")
                .param("player", playerId)
                .param("first", first)
                .param("last", last)
                .query(Boolean.class)
                .single();
    }

    public Pause insert(long playerId, LocalDate first, LocalDate last, Instant now) {
        long id = jdbc.sql("INSERT INTO pauses (player_id, first_night, last_night, created_at) "
                        + "VALUES (:player, :first, :last, :now) RETURNING id")
                .param("player", playerId)
                .param("first", first)
                .param("last", last)
                .param("now", now.atOffset(ZoneOffset.UTC))
                .query(Long.class)
                .single();
        return new Pause(id, first, last);
    }

    public void delete(long id) {
        jdbc.sql("DELETE FROM pauses WHERE id = :id").param("id", id).update();
    }

    public void endAt(long id, LocalDate lastNight) {
        jdbc.sql("UPDATE pauses SET last_night = :last WHERE id = :id")
                .param("last", lastNight)
                .param("id", id)
                .update();
    }

    private static Pause pause(ResultSet rs, int row) throws SQLException {
        return new Pause(
                rs.getLong("id"),
                rs.getObject("first_night", LocalDate.class),
                rs.getObject("last_night", LocalDate.class));
    }
}
