package com.lcs.daruma.checkin.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Records the morning check-in for the game day (or an earlier {@code day}): {@code sleepQuality} from 1 (péssima) to 7
 * (muito bem); {@code stress}, {@code fatigue} and {@code soreness} from 1 (nenhum) to 7 (máximo); and the answers to the "still?" questions. The same {@code idempotencyKey} sent again stores nothing.
 */
public record RecordCheckinRequest(
        @Nullable LocalDate day,

        @Schema(description = "Qualidade do sono: 1 péssima a 7 muito bem.") @Min(1) @Max(7)
        int sleepQuality,

        @Min(1) @Max(7) int stress,
        @Min(1) @Max(7) int fatigue,
        @Min(1) @Max(7) int soreness,
        @Nullable @Size(max = 10) List<@Valid CheckinAnswerRequest> answers,
        @Nullable @Size(max = 64) String idempotencyKey) {}
