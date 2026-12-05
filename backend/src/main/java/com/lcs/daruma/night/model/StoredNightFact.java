package com.lcs.daruma.night.model;

import java.time.ZoneId;
import org.jspecify.annotations.Nullable;

/** A fact as stored: what scoring reads, plus the zone it was judged in and the audit columns. */
public record StoredNightFact(
        NightFact fact,
        ZoneId zone,
        int schemaVersion,
        int rulesVersion,
        NightSource source,
        @Nullable String idempotencyKey) {}
