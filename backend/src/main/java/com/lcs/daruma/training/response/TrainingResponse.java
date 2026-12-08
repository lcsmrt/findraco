package com.lcs.daruma.training.response;

import java.util.List;

/**
 * Treino: the gyms with their machines, the routines, the last 20 sessions (newest first), the progression per machine
 * and side, and the stored equivalences between machines.
 */
public record TrainingResponse(
        int rulesVersion,
        List<GymResponse> gyms,
        List<RoutineResponse> routines,
        List<TrainingSessionResponse> sessions,
        List<ProgressionResponse> progression,
        List<EquivalenceResponse> equivalences) {}
