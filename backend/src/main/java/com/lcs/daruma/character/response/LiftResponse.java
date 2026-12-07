package com.lcs.daruma.character.response;

import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** One ruler lift: its e1RM after detraining and, with a profile, the ratio and tier against the standard. */
public record LiftResponse(
        Exercise exercise,
        String name,
        double e1rm,
        LocalDate lastSetOn,
        @Nullable Double ratio,
        @Nullable String tier,
        @Nullable String nextTier,
        @Nullable Double progressPercent) {}
