package com.lcs.findraco.transaction.service;

import com.lcs.findraco.transaction.config.ImportProperties;
import com.lcs.findraco.transaction.model.ImportDraft;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Deletes every import review nobody changed for 30 days once a day ({@code app.import.draft-expiry-cron}), and once
 * at startup to cover downtime. One application instance runs it; several would need a distributed lock. Logs carry
 * the count only.
 */
@Component
public class ImportDraftExpiryJob {

    private static final Logger log = LoggerFactory.getLogger(ImportDraftExpiryJob.class);

    private final ImportDraftService draftService;
    private final ImportProperties properties;
    private final Clock clock;

    public ImportDraftExpiryJob(ImportDraftService draftService, ImportProperties properties, Clock clock) {
        this.draftService = draftService;
        this.properties = properties;
        this.clock = clock;
    }

    @Scheduled(cron = "${app.import.draft-expiry-cron}")
    public void scheduledRun() {
        run();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void runAtStartup() {
        if (!Scheduled.CRON_DISABLED.equals(properties.draftExpiryCron())) {
            run();
        }
    }

    /** Deletes the drafts last changed at or before the 30-day cutoff. */
    public void run() {
        int expired = draftService.deleteUntouchedSince(ImportDraft.expiryCutoff(clock.instant()));
        log.info("Deleted {} import drafts untouched for 30 days", expired);
    }
}
