package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * A best, with the day it happened. A heaviest-set record carries its exercise, gym, machine and side, like the
 * progression line it belongs to, with its total load in {@code value} and its {@code reps} (0 for the other kinds); a
 * bilateral ruler lift's has no gym nor machine, as it holds across gyms.
 */
public record PersonalRecord(
        RecordKind kind,
        @Nullable Exercise exercise,
        @Nullable String gym,
        @Nullable String machine,
        boolean unilateral,
        double value,
        int reps,
        LocalDate date) {}
