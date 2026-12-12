package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * Everything the engine reads, as effective facts only (a removal or a correction is already applied by the
 * repositories): {@code today} is the game day, {@code plans} the routines planned per day
 * (derived from {@code agenda}, for the days the readers look at), {@code localTime} the request instant on the player's clock and {@code dailyAnswers} the negative answers.
 */
public record CharacterInput(
        LocalDate today,
        ProfileInput profile,
        List<SettingsInput> settings,
        List<SleepNight> sleep,
        List<LegacyNightInput> legacyNights,
        List<CheckinInput> checkins,
        List<AnswerInput> answers,
        List<WorkoutInput> sessions,
        List<ReadingInput> readings,
        List<BookInput> books,
        List<WeightInput> weights,
        List<Vo2Input> vo2max,
        List<FolgaInput> folgas,
        Map<LocalDate, List<String>> plans,
        AgendaInput agenda,
        List<FocusInput> focus,
        LocalTime localTime,
        List<DailyAnswerInput> dailyAnswers) {}
