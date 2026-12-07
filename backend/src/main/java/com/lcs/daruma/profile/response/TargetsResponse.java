package com.lcs.daruma.profile.response;

import com.lcs.daruma.character.model.SettingsInput;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

/** The targets row stored: from which day it applies, the weekly goals and the wake time per weekday. */
public record TargetsResponse(
        LocalDate effectiveFrom, int trainingPerWeek, int readingDaysPerWeek, Map<DayOfWeek, LocalTime> wake) {

    public static TargetsResponse of(SettingsInput row) {
        return new TargetsResponse(row.effectiveFrom(), row.trainingPerWeek(), row.readingDaysPerWeek(), row.wake());
    }
}
