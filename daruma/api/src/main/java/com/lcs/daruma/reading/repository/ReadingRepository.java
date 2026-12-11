package com.lcs.daruma.reading.repository;

import com.lcs.daruma.character.model.BookInput;
import com.lcs.daruma.character.model.ReadingInput;
import com.lcs.daruma.night.model.FactStamp;
import com.lcs.daruma.reading.model.KnowledgeArea;
import com.lcs.daruma.reading.response.BookResponse;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The books (mutable rows) and the readings (facts: insert only, the newest of a key is the effective one). */
@Repository
@DependsOn("darumaMigrations")
public class ReadingRepository {

    private static final String BOOK_COLUMNS = "id, title, author, total_pages, area, genre, difficulty";

    private final JdbcClient jdbc;

    public ReadingRepository(@Qualifier("daruma") JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public long insertBook(
            long playerId,
            String title,
            String author,
            int totalPages,
            KnowledgeArea area,
            @Nullable String genre,
            @Nullable Integer difficulty,
            Instant now) {
        return jdbc.sql("INSERT INTO books (player_id, title, author, total_pages, area, genre, difficulty, "
                        + "created_at) VALUES (:player, :title, :author, :pages, :area, :genre, :difficulty, :now) "
                        + "RETURNING id")
                .param("player", playerId)
                .param("title", title)
                .param("author", author)
                .param("pages", totalPages)
                .param("area", area.name())
                .param("genre", genre)
                .param("difficulty", difficulty)
                .param("now", now.atOffset(ZoneOffset.UTC))
                .query(Long.class)
                .single();
    }

    /** Updates the player's book; false when there is no such book. */
    public boolean updateBook(
            long playerId,
            long id,
            String title,
            String author,
            int totalPages,
            KnowledgeArea area,
            @Nullable String genre,
            @Nullable Integer difficulty) {
        return jdbc.sql("UPDATE books SET title = :title, author = :author, total_pages = :pages, area = :area, "
                                + "genre = :genre, difficulty = :difficulty WHERE id = :id AND player_id = :player")
                        .param("title", title)
                        .param("author", author)
                        .param("pages", totalPages)
                        .param("area", area.name())
                        .param("genre", genre)
                        .param("difficulty", difficulty)
                        .param("id", id)
                        .param("player", playerId)
                        .update()
                > 0;
    }

    public Optional<BookResponse> book(long playerId, long id) {
        return jdbc.sql("SELECT " + BOOK_COLUMNS + " FROM books WHERE id = :id AND player_id = :player")
                .param("id", id)
                .param("player", playerId)
                .query((rs, row) -> new BookResponse(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("total_pages"),
                        rs.getString("area"),
                        rs.getString("genre"),
                        (Integer) rs.getObject("difficulty")))
                .optional();
    }

    public List<BookInput> books(long playerId) {
        return jdbc.sql("SELECT id, title, area, total_pages FROM books WHERE player_id = :player ORDER BY id")
                .param("player", playerId)
                .query((rs, row) -> new BookInput(
                        rs.getLong("id"),
                        rs.getString("title"),
                        KnowledgeArea.valueOf(rs.getString("area")),
                        rs.getInt("total_pages")))
                .list();
    }

    public void insertReading(FactStamp stamp, LocalDate day, long bookId, int pages) {
        jdbc.sql("INSERT INTO reading_facts (player_id, entry_key, recorded_at, time_zone, schema_version, "
                        + "rules_version, source, idempotency_key, day, book_id, pages) VALUES (:playerId, :entryKey, "
                        + ":recordedAt, :zone, :schemaVersion, :rulesVersion, :source, :idempotencyKey, :day, :book, "
                        + ":pages)")
                .params(stamp.parameters())
                .param("day", day)
                .param("book", bookId)
                .param("pages", pages)
                .update();
    }

    /** The effective reading of each key (the newest not removed since), oldest day first. */
    public List<ReadingInput> effective(long playerId) {
        return jdbc
                .sql("SELECT DISTINCT ON (f.entry_key) f.entry_key, f.day, f.book_id, f.pages, f.time_zone, "
                        + "(SELECT min(x.recorded_at) FROM reading_facts x WHERE x.player_id = f.player_id "
                        + "AND x.entry_key = f.entry_key) AS first_recorded "
                        + "FROM reading_facts f WHERE f.player_id = :player AND NOT EXISTS (SELECT 1 FROM "
                        + "record_removals r WHERE r.player_id = f.player_id AND r.kind = 'reading' "
                        + "AND r.entry_key = f.entry_key AND r.recorded_at > f.recorded_at) "
                        + "ORDER BY f.entry_key, f.recorded_at DESC, f.id DESC")
                .param("player", playerId)
                .query((rs, row) -> new ReadingInput(
                        rs.getString("entry_key"),
                        rs.getObject("day", LocalDate.class),
                        rs.getLong("book_id"),
                        rs.getInt("pages"),
                        rs.getObject("first_recorded", OffsetDateTime.class)
                                .atZoneSameInstant(ZoneId.of(rs.getString("time_zone")))
                                .toLocalDateTime()))
                .list()
                .stream()
                .sorted(Comparator.comparing(ReadingInput::day).thenComparing(ReadingInput::key))
                .toList();
    }
}
