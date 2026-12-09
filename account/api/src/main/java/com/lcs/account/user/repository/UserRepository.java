package com.lcs.account.user.repository;

import com.lcs.account.user.model.User;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The {@code users} table. E-mails arrive normalised; the table refuses any other spelling. */
@Repository
public class UserRepository {

    private static final String COLUMNS = "id, email, name, password_hash, created_at";

    private final JdbcClient jdbc;

    public UserRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<User> findById(long id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM users WHERE id = ?")
                .param(id)
                .query(UserRepository::map)
                .optional();
    }

    public Optional<User> findByEmail(String email) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM users WHERE email = ?")
                .param(email)
                .query(UserRepository::map)
                .optional();
    }

    public boolean existsByEmail(String email) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM users WHERE email = ?)")
                .param(email)
                .query(Boolean.class)
                .single();
    }

    public User insert(String email, String name, String passwordHash, Instant createdAt) {
        return jdbc.sql("INSERT INTO users (email, name, password_hash, created_at) VALUES (?, ?, ?, ?) RETURNING "
                        + COLUMNS)
                .params(email, name, passwordHash, Timestamp.from(createdAt))
                .query(UserRepository::map)
                .single();
    }

    public void updatePasswordHash(long id, String passwordHash) {
        jdbc.sql("UPDATE users SET password_hash = ? WHERE id = ?")
                .params(passwordHash, id)
                .update();
    }

    private static User map(ResultSet row, int rowNum) throws SQLException {
        return new User(
                row.getLong("id"),
                row.getString("email"),
                row.getString("name"),
                row.getString("password_hash"),
                row.getTimestamp("created_at").toInstant());
    }
}
