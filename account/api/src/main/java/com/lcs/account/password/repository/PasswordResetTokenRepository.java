package com.lcs.account.password.repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The {@code password_reset_tokens} table: only each link's hash is stored. */
@Repository
public class PasswordResetTokenRepository {

    private final JdbcClient jdbc;

    public PasswordResetTokenRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void insert(long userId, String tokenHash, Instant expiresAt) {
        jdbc.sql("INSERT INTO password_reset_tokens (user_id, token_hash, expires_at) VALUES (?, ?, ?)")
                .params(userId, tokenHash, Timestamp.from(expiresAt))
                .update();
    }

    public void deleteAllByUser(long userId) {
        jdbc.sql("DELETE FROM password_reset_tokens WHERE user_id = ?")
                .param(userId)
                .update();
    }

    /** The user of the link with this hash, while it has not expired. */
    public Optional<Long> findUserOfValidToken(String tokenHash, Instant now) {
        return jdbc.sql("SELECT user_id FROM password_reset_tokens WHERE token_hash = ? AND expires_at > ?")
                .params(tokenHash, Timestamp.from(now))
                .query(Long.class)
                .optional();
    }
}
