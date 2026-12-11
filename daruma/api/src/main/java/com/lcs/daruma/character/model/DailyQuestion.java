package com.lcs.daruma.character.model;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * An open question about a habit on a day: {@code routine} is the planned routine code for training, {@code books} the
 * books in progress for reading, the most recently read first.
 */
public record DailyQuestion(
        Habit habit, LocalDate day, @Nullable String routine, List<BookInput> books) {}
