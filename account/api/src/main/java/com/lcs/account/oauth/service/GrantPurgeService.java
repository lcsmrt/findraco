package com.lcs.account.oauth.service;

import java.sql.Timestamp;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Deletes the grants nothing can use any more. */
@Service
public class GrantPurgeService {

    private static final Logger log = LoggerFactory.getLogger(GrantPurgeService.class);

    private final JdbcOperations jdbc;
    private final Clock clock;

    public GrantPurgeService(JdbcOperations jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    /**
     * Deletes the grants whose last token has expired, once a day ({@code app.oauth.grant-purge-cron}); a grant left
     * waiting for consent has no token and stays.
     */
    @Scheduled(cron = "${app.oauth.grant-purge-cron}")
    @Transactional
    public void purgeExpired() {
        int purged = jdbc.update(
                "DELETE FROM oauth2_authorization WHERE COALESCE(refresh_token_expires_at, access_token_expires_at, "
                        + "authorization_code_expires_at) < ?",
                Timestamp.from(clock.instant()));
        log.info("Purged {} expired grants", purged);
    }
}
