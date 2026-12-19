package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/**
 * What the engine derives from the facts: the status, conditions, attributes, weeks, mood, suggestions and the
 * rendimento of each session (by session key), and the Evolução of each training line with the newest records. The week and condition engines stay available for the questions a
 * screen asks of one day or one week.
 */
public record CharacterState(
        int rulesVersion,
        Map<LocalDate, NightScore> nights,
        Map<LocalDate, OptionalInt> wakeDriftMinutes,
        List<LegacyNightInput> legacyNights,
        Status status,
        ConditionEngine conditionEngine,
        List<Condition> conditions,
        List<StillQuestion> stillQuestions,
        Vigor vigor,
        Forca forca,
        Resistencia resistencia,
        Sabedoria sabedoria,
        List<PersonalRecord> records,
        MonthlySeries series,
        List<ExerciseProgression> progression,
        List<ExerciseEvolution> evolution,
        List<RecentRecord> recentRecords,
        WeekEngine weeks,
        Map<String, Double> rendimentoBySession,
        List<Achievement> achievements,
        Mood mood,
        List<String> suggestions,
        List<HabitMaturity> maturity,
        List<Habit> foci,
        boolean canAddFocus,
        List<DailyQuestion> questions) {}
