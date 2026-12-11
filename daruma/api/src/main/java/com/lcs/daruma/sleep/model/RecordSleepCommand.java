package com.lcs.daruma.sleep.model;

import com.lcs.daruma.night.model.NightSource;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import org.jspecify.annotations.Nullable;

/**
 * A night as told: when the player fell asleep and woke (times of day), optionally how they woke (1-5). Without {@code night} it
 * is the latest finished one; the same {@code idempotencyKey} sent again stores nothing and answers the stored night.
 */
public record RecordSleepCommand(
        @Nullable LocalDate night,
        LocalTime slept,
        LocalTime woke,
        @Nullable Integer wakeFeeling,
        @Nullable String idempotencyKey,
        @Nullable ZoneId zone,
        NightSource source) {}
