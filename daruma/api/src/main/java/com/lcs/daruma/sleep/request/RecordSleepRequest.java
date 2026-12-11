package com.lcs.daruma.sleep.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import org.jspecify.annotations.Nullable;

/**
 * Records a night as told: the times of day ({@code HH:mm}) of falling asleep and waking and, optionally, how the player
 * woke, 1 to 5. Without {@code night} it is the latest finished one; the same {@code idempotencyKey} sent again stores
 * nothing and answers the stored night.
 */
public record RecordSleepRequest(
        @Nullable LocalDate night,
        @NotNull LocalTime slept,
        @NotNull LocalTime woke,
        @Nullable @Min(1) @Max(5) Integer wakeFeeling,
        @Nullable @Size(max = 64) String idempotencyKey) {}
