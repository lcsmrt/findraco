package com.lcs.daruma.night.model;

import java.time.LocalDate;
import java.time.ZoneId;
import org.jspecify.annotations.Nullable;

/**
 * What a caller asks to record: {@code night} is the most recent started one when absent, {@code idempotencyKey} makes
 * a retry store nothing twice, {@code zone} is the caller's zone (the stored one, else the default, when absent).
 */
public record RecordNightCommand(
        @Nullable LocalDate night,
        NightResult result,
        @Nullable String idempotencyKey,
        @Nullable ZoneId zone,
        NightSource source) {}
