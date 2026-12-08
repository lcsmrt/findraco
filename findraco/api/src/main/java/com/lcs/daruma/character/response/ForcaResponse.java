package com.lcs.daruma.character.response;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** Força: the mean position over the ruler lifts that have a tier, and each lift. */
public record ForcaResponse(
        @Nullable Double overall,
        @Nullable String tier,
        @Nullable String nextTier,
        @Nullable Double progressPercent,
        @Nullable Double change30d,
        List<LiftResponse> lifts) {}
