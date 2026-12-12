package com.lcs.daruma.profile.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * New targets from this week's first day: only what is sent changes. A weekday in {@code wake} with a null time clears
 * that day's wake time.
 */
public record UpdateTargetsRequest(
        @Nullable @Min(1) @Max(7) Integer trainingPerWeek,
        @Nullable @Min(1) @Max(7) Integer readingDaysPerWeek,
        @Nullable @Size(max = 7) Map<DayOfWeek, @Nullable LocalTime> wake) {}
