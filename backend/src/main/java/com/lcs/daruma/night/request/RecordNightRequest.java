package com.lcs.daruma.night.request;

import com.lcs.daruma.night.model.NightResult;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * Records a night. Without {@code night} it is the most recent night that already started; the same
 * {@code idempotencyKey} sent again stores nothing and answers with the stored fact.
 */
public record RecordNightRequest(
        @NotNull NightResult result,
        @Nullable LocalDate night,
        @Nullable @Size(max = 64) String idempotencyKey) {}
