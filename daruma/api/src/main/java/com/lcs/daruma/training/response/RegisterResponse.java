package com.lcs.daruma.training.response;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Everything the register screen opens with: the game day, the chosen gym ({@code null} when the player has none),
 * every gym with its machines, the routines and, per catalog exercise, the machines of the chosen gym with their
 * prefill.
 */
public record RegisterResponse(
        LocalDate gameDay,
        @Nullable String gym,
        List<GymResponse> gyms,
        List<RoutineResponse> routines,
        List<ExercisePlanResponse> exercises) {}
