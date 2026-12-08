package com.lcs.daruma.training.response;

import org.jspecify.annotations.Nullable;

/** One prefilled set row: the load added to the base ({@code null} when left empty), reps and side. */
public record PrefillSetResponse(@Nullable Double addedKg, int reps, boolean unilateral) {}
