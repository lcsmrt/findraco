package com.lcs.daruma.night.repository;

import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.shared.security.PlayerRef;
import java.time.ZoneId;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The players of schema {@code daruma}, by (issuer, subject). */
@Repository
@DependsOn("darumaMigrations")
public class PlayerRepository {

    private final JdbcClient jdbc;

    public PlayerRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<Player> find(PlayerRef ref) {
        return jdbc.sql("SELECT id, issuer, subject, time_zone, max_level FROM players "
                        + "WHERE issuer = :issuer AND subject = :subject")
                .param("issuer", ref.issuer())
                .param("subject", ref.subject())
                .query((rs, row) -> new Player(
                        rs.getLong("id"),
                        rs.getString("issuer"),
                        rs.getString("subject"),
                        ZoneId.of(rs.getString("time_zone")),
                        rs.getInt("max_level")))
                .optional();
    }
}
