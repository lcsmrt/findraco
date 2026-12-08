package com.lcs.daruma.character.model;

import java.time.LocalDate;

/** Something to be proud of from the last two days: a good week, a streak milestone or a personal record. */
public record Achievement(AchievementKind kind, String text, LocalDate date) {}
