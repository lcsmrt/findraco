package com.lcs.daruma.character.repository;

import com.lcs.daruma.character.model.RemovalKind;
import com.lcs.daruma.night.model.NightSource;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The removals: a fact that says a record no longer counts, while every row of the record stays. */
@Repository
@DependsOn("darumaMigrations")
public class RemovalRepository {

    private static final Map<RemovalKind, String> TABLES = Map.of(
            RemovalKind.NIGHT, "sleep_facts",
            RemovalKind.CHECKIN, "checkin_facts",
            RemovalKind.WORKOUT, "workout_sessions",
            RemovalKind.READING, "reading_facts",
            RemovalKind.WEIGHT, "bodyweight_facts",
            RemovalKind.VO2MAX, "vo2max_facts");

    private final JdbcClient jdbc;

    public RemovalRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Whether the player ever recorded a fact of that kind under that key. */
    public boolean recorded(long playerId, RemovalKind kind, String key) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM " + TABLES.get(kind)
                        + " WHERE player_id = :player AND entry_key = :key)")
                .param("player", playerId)
                .param("key", key)
                .query(Boolean.class)
                .single();
    }

    public void insert(long playerId, RemovalKind kind, String key, Instant now, ZoneId zone, NightSource source) {
        jdbc.sql("INSERT INTO record_removals (player_id, kind, entry_key, recorded_at, time_zone, source) "
                        + "VALUES (:player, :kind, :key, :now, :zone, :source)")
                .param("player", playerId)
                .param("kind", kind.column())
                .param("key", key)
                .param("now", now.atOffset(ZoneOffset.UTC))
                .param("zone", zone.getId())
                .param("source", source.column())
                .update();
    }
}
