package com.lcs.daruma.character.model;

import java.time.LocalDate;

/** A streak milestone: {@code goodWeeks} good weeks in a row, reached by the week that started on {@code weekStart}. */
public record Milestone(Habit habit, int goodWeeks, LocalDate weekStart) {}
