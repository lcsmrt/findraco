package com.lcs.daruma.character.model;

import java.time.LocalDate;

/** An effective check-in: how Lucas says he is, each rating 1 (muito bem) to 7 (péssimo) as stored, the
 * Hooper scale; the told sleep quality runs the other way ({@code SleepQualityScale}). */
public record CheckinInput(LocalDate day, int sleepQuality, int stress, int fatigue, int soreness) {}
