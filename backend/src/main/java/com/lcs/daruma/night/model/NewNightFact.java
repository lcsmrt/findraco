package com.lcs.daruma.night.model;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import org.jspecify.annotations.Nullable;

/** A fact about to be stored. */
public record NewNightFact(
        long playerId,
        LocalDate night,
        NightResult result,
        Instant recordedAt,
        ZoneId zone,
        int schemaVersion,
        int rulesVersion,
        NightSource source,
        @Nullable String idempotencyKey) {}
