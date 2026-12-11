package com.lcs.daruma.character.model;

import java.time.LocalDate;

/** An effective negative answer: the player said he did not do {@code habit} on {@code day} (the night's date for sleep). */
public record DailyAnswerInput(Habit habit, LocalDate day) {}
