package com.lcs.daruma.training.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Records a workout from the app: the game day (omitted: today), the gym, the routine followed, minutes (1 to 600),
 * perceived effort (0 to 10) and the sets. The same {@code idempotencyKey} sent again stores nothing and answers the
 * stored workout.
 */
public record RecordWorkoutRequest(
        @Nullable LocalDate day,
        @NotBlank @Size(max = 60) String gym,
        @Nullable @Size(max = 8) String routine,
        @Min(1) @Max(600) int minutes,
        @Min(0) @Max(10) int effort,
        @NotNull @Size(max = 60) List<@Valid @NotNull RecordSetRequest> sets,
        @Nullable @Size(max = 64) String idempotencyKey) {}
