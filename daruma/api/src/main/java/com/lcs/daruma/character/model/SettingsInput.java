package com.lcs.daruma.character.model;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

/** One row of the targets history: the weekly targets and wake times that apply from {@code effectiveFrom}. */
public record SettingsInput(
        LocalDate effectiveFrom,
        Instant recordedAt,
        int trainingPerWeek,
        int readingDaysPerWeek,
        Map<DayOfWeek, LocalTime> wake) {}
