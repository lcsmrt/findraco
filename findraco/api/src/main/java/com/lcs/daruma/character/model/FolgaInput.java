package com.lcs.daruma.character.model;

import java.time.LocalDate;

/** An effective folga: a day of {@code habit} the player chose to count toward that habit's weekly goal. */
public record FolgaInput(Habit habit, LocalDate day) {}
