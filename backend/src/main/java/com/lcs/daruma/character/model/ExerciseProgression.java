package com.lcs.daruma.character.model;

import com.lcs.daruma.training.model.Exercise;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * The heaviest total load per session day of one exercise on one machine and side; {@code gym} and {@code machine} are null for a
 * bilateral ruler lift, which compares across gyms.
 */
public record ExerciseProgression(
        Exercise exercise,
        @Nullable String gym,
        @Nullable String machine,
        boolean unilateral,
        List<ProgressPoint> points) {}
