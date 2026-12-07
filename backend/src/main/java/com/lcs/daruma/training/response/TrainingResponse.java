package com.lcs.daruma.training.response;

import java.util.List;

/** Treino: the gyms with their base weights, the routines, the last 20 sessions (newest first) and the progression. */
public record TrainingResponse(
        int rulesVersion,
        List<GymResponse> gyms,
        List<RoutineResponse> routines,
        List<TrainingSessionResponse> sessions,
        List<ProgressionResponse> progression) {}
