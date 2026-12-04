package com.lcs.daruma.night.repository;

import com.lcs.daruma.night.model.Player;
import com.lcs.daruma.shared.security.PlayerRef;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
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
                .query(PlayerRepository::player)
                .optional();
    }

    /**
     * The player's row, created when it does not exist, locked until the transaction ends so two concurrent writes of
     * one player run one after the other.
     */
    public Player lockOrCreate(PlayerRef ref, ZoneId zone, Instant now) {
        jdbc.sql("INSERT INTO players (issuer, subject, time_zone, created_at) "
                        + "VALUES (:issuer, :subject, :zone, :now) ON CONFLICT (issuer, subject) DO NOTHING")
                .param("issuer", ref.issuer())
                .param("subject", ref.subject())
                .param("zone", zone.getId())
                .param("now", now.atOffset(ZoneOffset.UTC))
                .update();
        return jdbc.sql("SELECT id, issuer, subject, time_zone, max_level FROM players "
                        + "WHERE issuer = :issuer AND subject = :subject FOR UPDATE")
                .param("issuer", ref.issuer())
                .param("subject", ref.subject())
                .query(PlayerRepository::player)
                .single();
    }

    /** The existing player's row, locked until the transaction ends; empty when nothing was ever written for them. */
    public Optional<Player> lock(PlayerRef ref) {
        return jdbc.sql("SELECT id, issuer, subject, time_zone, max_level FROM players "
                        + "WHERE issuer = :issuer AND subject = :subject FOR UPDATE")
                .param("issuer", ref.issuer())
                .param("subject", ref.subject())
                .query(PlayerRepository::player)
                .optional();
    }

    public void updateZone(long id, ZoneId zone) {
        jdbc.sql("UPDATE players SET time_zone = :zone WHERE id = :id")
                .param("zone", zone.getId())
                .param("id", id)
                .update();
    }

    /** Raises the highest level reached; it never lowers it. */
    public void raiseMaxLevel(long id, int level) {
        jdbc.sql("UPDATE players SET max_level = greatest(max_level, :level) WHERE id = :id")
                .param("level", level)
                .param("id", id)
                .update();
    }

    /** Deletes the player; the foreign keys of facts and pauses cascade. */
    public void delete(PlayerRef ref) {
        jdbc.sql("DELETE FROM players WHERE issuer = :issuer AND subject = :subject")
                .param("issuer", ref.issuer())
                .param("subject", ref.subject())
                .update();
    }

    private static Player player(ResultSet rs, int row) throws SQLException {
        return new Player(
                rs.getLong("id"),
                rs.getString("issuer"),
                rs.getString("subject"),
                ZoneId.of(rs.getString("time_zone")),
                rs.getInt("max_level"));
    }
}
