package com.lcs.daruma.profile.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * A change of targets: only what is named changes, the rest is copied from the row in force. A weekday present in
 * {@code wake} with a null time clears that day's wake time.
 */
public record TargetsCommand(
        @Nullable LocalDate effectiveFrom,
        @Nullable Integer trainingPerWeek,
        @Nullable Integer readingDaysPerWeek,
        Map<DayOfWeek, @Nullable LocalTime> wake) {}
