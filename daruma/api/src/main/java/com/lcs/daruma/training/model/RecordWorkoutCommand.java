package com.lcs.daruma.training.model;

import com.lcs.daruma.night.model.NightSource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A workout as told. A known {@code sessionKey} corrects that session (the new version is the effective one); without
 * it the server names the session. The same {@code idempotencyKey} sent again stores nothing.
 */
public record RecordWorkoutCommand(
        @Nullable String sessionKey,
        @Nullable LocalDate day,
        String gym,
        @Nullable String routineCode,
        int minutes,
        int effort,
        List<WorkoutSetEntry> sets,
        @Nullable String idempotencyKey,
        @Nullable ZoneId zone,
        NightSource source) {}
