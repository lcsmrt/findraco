package com.lcs.daruma.checkin.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Records the morning check-in: four ratings, each from 1 (muito bem) to 7 (péssimo), for the game day (or an earlier
 * {@code day}), and the answers to the "still?" questions. The same {@code idempotencyKey} sent again stores nothing.
 */
public record RecordCheckinRequest(
        @Nullable LocalDate day,
        @Min(1) @Max(7) int sleepQuality,
        @Min(1) @Max(7) int stress,
        @Min(1) @Max(7) int fatigue,
        @Min(1) @Max(7) int soreness,
        @Nullable @Size(max = 10) List<@Valid CheckinAnswerRequest> answers,
        @Nullable @Size(max = 64) String idempotencyKey) {}
